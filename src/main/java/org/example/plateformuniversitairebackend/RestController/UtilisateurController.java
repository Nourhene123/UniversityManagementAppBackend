package org.example.plateformuniversitairebackend.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.example.plateformuniversitairebackend.DTO.*;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Security.JwtResponse;
import org.example.plateformuniversitairebackend.Security.JwtUtil;
import org.example.plateformuniversitairebackend.Services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin("*")

@SecurityRequirement(name = "bearerAuth")
public class UtilisateurController {

    @Autowired
    private UtilisateurService utilisateurService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<?> createUtilisateur(@Valid @RequestBody RegisterDto registerDto) {
        try {
            if (!registerDto.getRole().trim().toUpperCase().equals("ETUDIANT")) {
                return ResponseEntity.badRequest().body("Only Etudiant role is allowed for public registration");
            }
            Utilisateur savedUtilisateur = utilisateurService.createUtilisateur(registerDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUtilisateur);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<?> createUtilisateurByAdmin(@Valid @RequestBody RegisterDto registerDto) {
        try {
            Utilisateur savedUtilisateur = utilisateurService.createUtilisateur(registerDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUtilisateur);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/enseignant/register")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<?> createEnseignant(@Valid @RequestBody RegisterDto registerDto, BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errors = result.getFieldErrors().stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
            return ResponseEntity.badRequest().body(errors);
        }
        try {
            Utilisateur utilisateur = utilisateurService.createUtilisateur(registerDto);
            return ResponseEntity.ok(new UtilisateurDto(
                    utilisateur.getId(),
                    utilisateur.getPrenom(),
                    utilisateur.getNom(),
                    utilisateur.getEmail(),
                    null, // Don't return password
                    utilisateur.getRole(),
                    utilisateur.getNom(),
                    null,
                    utilisateur instanceof Enseignant ? ((Enseignant) utilisateur).getDepartement() : null
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDto loginRequest) {
        System.out.println("Attempting login for email: " + loginRequest.getEmail());
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Fetch user details
            Utilisateur utilisateur = utilisateurService.findByEmail(loginRequest.getEmail());
            if (utilisateur == null) {
                return ResponseEntity.status(401).body("User not found");
            }

            // Generate JWT token
            String role = utilisateur.getRole().toString(); // e.g., "Administrateur"
            String token = jwtUtil.generateToken(
                    loginRequest.getEmail(),
                    authentication.getAuthorities(),
                    loginRequest.isStaySignedIn() ? 7 * 24 * 60 * 60 * 1000 : 24 * 60 * 60 * 1000 // 7 days or 1 day
            );

            // Create response
            UserResponse response = new UserResponse(
                    utilisateur.getId().toString(),
                    utilisateur.getEmail(),
                    role,
                    token
            );

            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            System.out.println("Authentication failed: " + e.getMessage());
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }


    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Utilisateur> updateRole(@PathVariable Long id, @RequestParam String newRole) {
        try {
            Role role = Role.valueOf(newRole);
            Utilisateur updated = utilisateurService.updateRole(id, role);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    @GetMapping("/count/by-role/{role}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Long> getCountByRole(@PathVariable String role) {
        try {
            Role userRole = Role.valueOf(role);
            Long count = utilisateurService.countByRole(userRole);
            return ResponseEntity.ok(count);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/convert-to-admin")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Utilisateur> promoteToAdmin(@PathVariable Long id) {
        try {
            Utilisateur updated = utilisateurService.updateRole(id, Role.Administrateur);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Utilisateur> getUtilisateurByEmail(@PathVariable String email) {
        Utilisateur utilisateur = utilisateurService.findByEmail(email);
        if (utilisateur == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(utilisateur);
    }
    @GetMapping(value = "/all", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('Administrateur')")

    public List<UtilisateurDto> getAllUtilisateurs() {
        return utilisateurService.getAllUtilisateurs();
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Utilisateur> updateUtilisateur(@PathVariable Long id, @Valid @RequestBody UtilisateurDto utilisateurDto) {
        Utilisateur updatedUtilisateur = utilisateurService.updateUtilisateur(id, utilisateurDto);
        return ResponseEntity.ok(updatedUtilisateur);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getConnectedUtilisateur() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Utilisateur utilisateur = utilisateurService.findByEmail(email);
        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        UserResponse userResponse = new UserResponse();
        userResponse.setId(utilisateur.getId().toString());
        userResponse.setEmail(utilisateur.getEmail());
        userResponse.setRole(utilisateur.getRole().toString());
        return ResponseEntity.ok(userResponse);
    }
    @GetMapping("/count/by-parcour")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<List<ParcourStatsDto>> getStudentCountByParcour() {
        List<ParcourStatsDto> stats = utilisateurService.getStudentCountByParcour();
        return ResponseEntity.ok(stats);
    }


}



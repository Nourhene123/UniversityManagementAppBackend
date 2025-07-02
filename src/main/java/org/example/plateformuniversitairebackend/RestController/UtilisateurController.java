package org.example.plateformuniversitairebackend.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.plateformuniversitairebackend.DTO.LoginDto;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Security.JwtResponse;
import org.example.plateformuniversitairebackend.Security.JwtUtil;
import org.example.plateformuniversitairebackend.Services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/utilisateurs")

@SecurityRequirement(name = "bearerAuth")
public class UtilisateurController {

    @Autowired
    private UtilisateurService utilisateurService;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<Utilisateur> createUtilisateur(@RequestBody Etudiant etudiant) {
        etudiant.setRole(Role.Etudiant);

        Utilisateur savedUtilisateur = utilisateurService.createUtilisateur(etudiant);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUtilisateur);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDto loginRequest) {
        System.out.println("Attempting login for email: " + loginRequest.getEmail());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            Utilisateur utilisateur = utilisateurService.findByEmail(loginRequest.getEmail());
            if (utilisateur == null) {
                System.out.println("User not found for email: " + loginRequest.getEmail());
                return ResponseEntity.status(401).body("Invalid credentials");
            }
            String token = jwtUtil.generateToken(loginRequest.getEmail());
            return ResponseEntity.ok(new JwtResponse(token));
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
            Utilisateur updated = utilisateurService.updateRole(id, role); // ✅ appel à la bonne méthode du service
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
            Utilisateur updated = utilisateurService.updateRole(id, Role.Administrateur); // ✅ code centralisé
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
    @GetMapping("/all")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Iterable<Utilisateur>> getAllUtilisateurs() {
        Iterable<Utilisateur> utilisateurs = utilisateurService.findAll();
        return ResponseEntity.ok(utilisateurs);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Utilisateur> getConnectedUtilisateur() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Utilisateur utilisateur = utilisateurService.findByEmail(email);
        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(utilisateur);
    }


}



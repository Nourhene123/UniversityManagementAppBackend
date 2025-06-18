package org.example.plateformuniversitairebackend.RestController;
import org.example.plateformuniversitairebackend.DTO.Login;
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
    public ResponseEntity<?> login(@RequestBody Login loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            Utilisateur utilisateur = utilisateurService.findByEmail(loginRequest.getEmail());
            if (utilisateur == null) {
                return ResponseEntity.status(401).body("Invalid credentials");
            }
            String token = jwtUtil.generateToken(loginRequest.getEmail());
            return ResponseEntity.ok(new JwtResponse(token));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Utilisateur> updateRole(@PathVariable Long id, @RequestParam String newRole) {
        try {
            Role role = Role.valueOf(newRole);
            Utilisateur utilisateur = utilisateurService.findById(id);
            if (utilisateur == null) {
                return ResponseEntity.notFound().build();
            }
            utilisateur.setRole(role);
            Utilisateur updated = utilisateurService.updateUtilisateur(utilisateur);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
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
        String email = auth.getName(); // Extracts email from JWT
        Utilisateur utilisateur = utilisateurService.findByEmail(email);
        if (utilisateur == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(utilisateur);
    }

}



package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.Login;
import org.example.plateformuniversitairebackend.DTO.RegisterRequest;
import org.example.plateformuniversitairebackend.Entity.Adminstrateur;
import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.example.plateformuniversitairebackend.Entity.Utilisateur;
import org.example.plateformuniversitairebackend.Security.JwtResponse;
import org.example.plateformuniversitairebackend.Security.JwtUtil;
import org.example.plateformuniversitairebackend.Services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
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
    public ResponseEntity<Utilisateur> createUtilisateur(@RequestBody RegisterRequest request) {
        Utilisateur utilisateur;

        if (request.getRole() == Role.Enseignant) {
            Enseignant enseignant = new Enseignant();
            enseignant.setNom(request.getNom());
            enseignant.setPrenom(request.getPrenom());
            enseignant.setEmail(request.getEmail());
            enseignant.setPassword(request.getPassword());
            enseignant.setRole(Role.Enseignant);
            enseignant.setDepartement(request.getDepartement());
            utilisateur = enseignant;
        } else if (request.getRole() == Role.Administrateur) {
            Adminstrateur admin = new Adminstrateur();
            admin.setNom(request.getNom());
            admin.setPrenom(request.getPrenom());
            admin.setEmail(request.getEmail());
            admin.setPassword(request.getPassword());
            admin.setRole(Role.Administrateur);
            utilisateur = admin;
        } else {
            return ResponseEntity.badRequest().build();
        }

        Utilisateur savedUtilisateur = utilisateurService.createUtilisateur(utilisateur);
        return ResponseEntity.ok(savedUtilisateur);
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


    @GetMapping("/email/{email}")
    public ResponseEntity<Utilisateur> getUtilisateurByEmail(@PathVariable String email) {
        Utilisateur utilisateur = utilisateurService.findByEmail(email);
        if (utilisateur == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(utilisateur);
    }


}



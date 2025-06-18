package org.example.plateformuniversitairebackend.DTO;

import org.example.plateformuniversitairebackend.Entity.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String nom;
    private String prenom;
    private String email;
    private String password;
    private Role role;
    private String departement;
}

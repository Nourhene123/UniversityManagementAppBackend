package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

@Data
public class RegisterDto {
    private String nom;
    private String prenom;
    private String email;
    private String password;
    private String departement;
}

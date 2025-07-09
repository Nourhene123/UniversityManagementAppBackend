package org.example.plateformuniversitairebackend.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UtilisateurDto {
    private Long id;
    private String prenom;
    private String nom;
    private String email;
    private String password;
    private Enum Role;
    private String username;
    private String numeroInscription;
    private String departement;
}

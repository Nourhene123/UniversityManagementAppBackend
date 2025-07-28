package org.example.plateformuniversitairebackend.DTO;

import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.plateformuniversitairebackend.Entity.Role;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EtudiantDto {
    private Long id;
    private String prenom;
    private String nom;
    private String email;
    private String password;
    private Role role; // Note: Type is Role
    private String username;
    private String numeroInscription;
    private String departement;
    private NoteDto note;
    @JsonBackReference
    private Long parcourId;
}
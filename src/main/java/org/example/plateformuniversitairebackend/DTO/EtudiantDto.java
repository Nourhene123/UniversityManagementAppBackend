package org.example.plateformuniversitairebackend.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.example.plateformuniversitairebackend.Entity.Role;

@Data
@AllArgsConstructor
public class EtudiantDto {
    private Long id;
    private String prenom;
    private String nom;
    private String email;
    private String password;
    private Role role;
    private String username;
    private String numeroInscription;
    private String departement;
    private NoteDto note;
    private Long parcourId;

    public EtudiantDto(Long id, String prenom, String nom, String email, String password, Role role, String numeroInscription, Object numeroInscription1, Long aLong) {
    }
}

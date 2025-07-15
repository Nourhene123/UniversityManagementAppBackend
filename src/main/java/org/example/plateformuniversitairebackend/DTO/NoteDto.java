package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;
import org.example.plateformuniversitairebackend.Entity.TypeNote;

@Data
public class NoteDto {
    private Long id;
    private int valeur;
    private TypeNote typeNote;
    private Long matiereId;
    private Long semestreId;
    private Long etudiantId;
}

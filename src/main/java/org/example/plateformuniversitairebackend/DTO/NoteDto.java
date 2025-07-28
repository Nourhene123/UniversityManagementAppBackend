package org.example.plateformuniversitairebackend.DTO;

import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.Data;
import org.example.plateformuniversitairebackend.Entity.TypeNote;

@Data
public class NoteDto {
    private Long id;
    private int valeur;
    private TypeNote typeNote;

    private Long matiereId;

    private Long etudiantId;
}

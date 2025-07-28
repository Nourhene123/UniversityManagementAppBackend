package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;
import org.example.plateformuniversitairebackend.Entity.TypeNote;

@Data
public class TypeNoteCoefficientDto {
    private Long id;
    private TypeNote typeNote;
    private double coefficient;
    private Long matiereId;
}

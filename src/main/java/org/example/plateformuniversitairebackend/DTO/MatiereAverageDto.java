package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

@Data
public class MatiereAverageDto {
    private Long matiereId;
    private Long etudiantId;
    private String matiereNom;
    private String etudiantNom;
    private double moyenne;
}
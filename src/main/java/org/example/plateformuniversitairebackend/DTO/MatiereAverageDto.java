package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

@Data
public class MatiereAverageDto {
    private Long matiereId;
    private String matiereNom;
    private Long etudiantId;
    private String etudiantNom;
    private double moyenne;
}
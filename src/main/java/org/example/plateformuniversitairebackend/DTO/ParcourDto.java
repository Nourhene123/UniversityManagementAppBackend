package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;
@Data
public class ParcourDto {
    private Long id;
    private String nom;
    private String annee;
    private String libelle;
    private Long etudiantId;
    private List<Long> panierIds;
}

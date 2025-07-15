package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;
@Data
public class ParcourDto {
    private Long id;
    private String nom;
    private String annee;
    private String libelle;
    private List<Long> etudiantIds;
    private List<Long> panierIds;
}

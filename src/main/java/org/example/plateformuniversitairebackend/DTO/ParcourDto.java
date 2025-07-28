package org.example.plateformuniversitairebackend.DTO;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.Data;

import java.util.List;
@Data
public class ParcourDto {
    private Long id;
    private String nom;
    private String annee;
    private String libelle;
    @JsonManagedReference
    private List<Long> etudiantIds;
    private List<Long> panierIds;
}

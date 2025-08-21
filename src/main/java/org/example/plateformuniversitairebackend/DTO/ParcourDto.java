package org.example.plateformuniversitairebackend.DTO;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ParcourDto {
    private Long id;
    @NotEmpty(message = "Nom is required")
    private String nom;
    @NotEmpty(message = "Annee is required")
    private String annee;
    @NotEmpty(message = "Libelle is required")
    private String libelle;
    private List<Long> panierIds;
}
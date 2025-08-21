package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;

@Data
public class ClasseWithMatieresDto {
    private Long id;
    private String nom;
    private String section;
    private Long parcourId;
    private List<Long> etudiantIds;
    private List<MatiereDto> matieres; // Matieres taught by the enseignant
}
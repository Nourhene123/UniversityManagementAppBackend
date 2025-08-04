package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;

@Data
public class ClasseDto {
    private Long id;
    private String nom;
    private String section;
    private Long parcourId;
    private List<Long> matiereIds;
    private List<Long> etudiantIds;
    private List<Long> enseignantIds;
}
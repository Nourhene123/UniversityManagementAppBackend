package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;

@Data
public class PanierDTO {
    private Long id;
    private String nom;
    private float coefficientTotal;
    private String semestre;
    private Long parcourId;
    private List<Long> matiereIds;


}

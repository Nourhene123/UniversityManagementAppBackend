package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;

@Data
public class PanierDto {
    private Long id;
    private String nom;
    private float coefficientTotal;
    private Long semestreId;
    private List<Long> matiereIds;
}
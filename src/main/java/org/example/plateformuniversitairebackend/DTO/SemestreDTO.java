package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;

@Data
public class SemestreDTO {
    private Long id;
    private String nom;
    private List<Long> panierIds;
}

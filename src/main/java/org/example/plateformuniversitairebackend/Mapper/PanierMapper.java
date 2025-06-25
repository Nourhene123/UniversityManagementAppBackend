package org.example.plateformuniversitairebackend.Mapper;
import org.example.plateformuniversitairebackend.DTO.PanierDTO;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PanierMapper {

    public PanierDTO toDTO(Panier panier) {
        PanierDTO dto = new PanierDTO();
        dto.setId(panier.getId());
        dto.setNom(panier.getNom());
        dto.setCoefficientTotal(panier.getCoefficientTotal());
        dto.setSemestre(panier.getSemestre());
        dto.setParcourId(panier.getParcour().getId());
        dto.setMatiereIds(panier.getMatieres().stream()
                .map(m -> m.getId())
                .collect(Collectors.toList()));
        return dto;
    }

    public Panier toEntity(PanierDTO dto) {
        Panier panier = new Panier();
        panier.setId(dto.getId());
        panier.setNom(dto.getNom());
        panier.setCoefficientTotal(dto.getCoefficientTotal());
        panier.setSemestre(dto.getSemestre());
        return panier;
    }
}

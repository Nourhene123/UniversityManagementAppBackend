package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.SemestreDTO;
import org.example.plateformuniversitairebackend.Entity.Semestre;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class SemestreMapper {

    public SemestreDTO toDTO(Semestre semestre) {
        SemestreDTO dto = new SemestreDTO();
        dto.setId(semestre.getId());
        dto.setNom(semestre.getNom());
        if (semestre.getPaniers() != null) {
            dto.setPanierIds(
                    semestre.getPaniers().stream()
                            .map(panier -> panier.getId())
                            .collect(Collectors.toList())
            );
        }
        return dto;
    }

    public Semestre toEntity(SemestreDTO dto) {
        Semestre semestre = new Semestre();
        semestre.setId(dto.getId());
        semestre.setNom(dto.getNom());
        // paniers handled in the service layer
        return semestre;
    }
}

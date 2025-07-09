package org.example.plateformuniversitairebackend.Mapper;
import org.example.plateformuniversitairebackend.DTO.PanierDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Semestre;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component

    public class PanierMapper {
        public PanierDto toDTO(Panier panier) {
            PanierDto dto = new PanierDto();
            dto.setId(panier.getId());
            dto.setNom(panier.getNom());
            dto.setCoefficientTotal(panier.getCoefficientTotal());
            dto.setSemestreId(panier.getSemestre() != null ? panier.getSemestre().getId() : null);
            dto.setParcourId(panier.getParcour() != null ? panier.getParcour().getId() : null);
            dto.setMatiereIds(panier.getMatieres() != null ?
                    panier.getMatieres().stream().map(Matiere::getId).collect(Collectors.toList()) : null);
            return dto;
        }

        public Panier toEntity(PanierDto dto) {
            Panier panier = new Panier();
            panier.setId(dto.getId());
            panier.setNom(dto.getNom());
            panier.setCoefficientTotal(dto.getCoefficientTotal());
            if (dto.getSemestreId() != null) {
                Semestre semestre = new Semestre();
                semestre.setId(dto.getSemestreId());
                panier.setSemestre(semestre);
            }
            return panier;
        }
    }
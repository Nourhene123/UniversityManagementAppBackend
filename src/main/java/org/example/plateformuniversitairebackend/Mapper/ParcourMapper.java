package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

    @Component
    public class ParcourMapper {

        public ParcourDto toDTO(Parcour parcour) {
            ParcourDto dto = new ParcourDto();
            dto.setId(parcour.getId());
            dto.setNom(parcour.getNom());
            dto.setAnnee(parcour.getAnnee());
            dto.setLibelle(parcour.getLibelle());

            if (parcour.getEtudiant() != null) {
                dto.setEtudiantId(parcour.getEtudiant().getId());
            }

            if (parcour.getPaniers() != null) {
                dto.setPanierIds(parcour.getPaniers().stream()
                        .map(p -> p.getId())
                        .collect(Collectors.toList()));
            }

            return dto;
        }

        public Parcour toEntity(ParcourDto dto) {
            Parcour parcour = new Parcour();
            parcour.setId(dto.getId());
            parcour.setNom(dto.getNom());
            parcour.setAnnee(dto.getAnnee());
            parcour.setLibelle(dto.getLibelle());
            // Etudiant et paniers gérés dans le service
            return parcour;
        }
    }


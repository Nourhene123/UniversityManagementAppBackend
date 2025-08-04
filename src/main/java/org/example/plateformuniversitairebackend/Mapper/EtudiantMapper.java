package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EtudiantMapper {

    private static final Logger logger = LoggerFactory.getLogger(EtudiantMapper.class);

    public EtudiantDto toDTO(Etudiant etudiant) {
        if (etudiant == null) {
            logger.warn("Null Etudiant entity detected.");
            return new EtudiantDto(
                    0L, "Unknown", "Unknown", "unknown@example.com", null, Role.Etudiant, null, "N/A", null, null, null
            );
        }

        logger.debug("Mapping Etudiant: id={}, prenom={}, nom={}", etudiant.getId(), etudiant.getPrenom(), etudiant.getNom());
        EtudiantDto dto = new EtudiantDto(
                etudiant.getId() != null ? etudiant.getId() : 0L,
                etudiant.getPrenom() != null ? etudiant.getPrenom() : "Unknown",
                etudiant.getNom() != null ? etudiant.getNom() : "Unknown",
                etudiant.getEmail() != null ? etudiant.getEmail() : "unknown@example.com",
                null, // Avoid sending password
                etudiant.getRole() != null ? etudiant.getRole() : Role.Etudiant,
                null, // username
                etudiant.getNumeroInscription() != null ? etudiant.getNumeroInscription() : "N/A",
                null, // departement
                null, // note
                etudiant.getParcour() != null ? etudiant.getParcour().getId() : null
        );
        logger.debug("Mapped EtudiantDto: id={}, prenom={}, nom={}", dto.getId(), dto.getPrenom(), dto.getNom());
        return dto;
    }

    public Etudiant toEntity(EtudiantDto dto) {
        if (dto == null) {
            logger.warn("Null EtudiantDto detected.");
            return new Etudiant();
        }

        Etudiant etudiant = new Etudiant();
        etudiant.setId(dto.getId());
        etudiant.setPrenom(dto.getPrenom());
        etudiant.setNom(dto.getNom());
        etudiant.setEmail(dto.getEmail());
        etudiant.setPassword(dto.getPassword());
        etudiant.setRole(dto.getRole());
        etudiant.setNumeroInscription(dto.getNumeroInscription());

        if (dto.getParcourId() != null) {
            Parcour parcour = new Parcour();
            parcour.setId(dto.getParcourId());
            etudiant.setParcour(parcour);
        }

        return etudiant;
    }
}
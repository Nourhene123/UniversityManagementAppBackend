package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.springframework.stereotype.Component;

@Component
public class EtudiantMapper {

    public EtudiantDto toDTO(Etudiant etudiant) {
        if (etudiant == null) {
            System.out.println("Warning: Null Etudiant entity detected.");
            return new EtudiantDto(
                    0L, "Unknown", "Unknown", "unknown@example.com", null, Role.Etudiant, null, "N/A", null, null, null
            );
        }

        System.out.println("Mapping Etudiant: id=" + etudiant.getId() + ", prenom=" + etudiant.getPrenom() + ", nom=" + etudiant.getNom());
        EtudiantDto dto = new EtudiantDto(
                etudiant.getId() != null ? etudiant.getId() : 0L,
                etudiant.getPrenom() != null ? etudiant.getPrenom() : "Unknown",
                etudiant.getNom() != null ? etudiant.getNom() : "Unknown",
                etudiant.getEmail() != null ? etudiant.getEmail() : "unknown@example.com",
                null, // Avoid sending password
                etudiant.getRole() != null ? Role.valueOf(String.valueOf(etudiant.getRole())) : Role.Etudiant, // Convert String to Role enum
                null, // username
                etudiant.getNumeroInscription() != null ? etudiant.getNumeroInscription() : "N/A",
                null, // departement
                null, // note
                etudiant.getParcour() != null ? etudiant.getParcour().getId() : null
        );
        System.out.println("Mapped EtudiantDto: id=" + dto.getId() + ", prenom=" + dto.getPrenom() + ", nom=" + dto.getNom());
        return dto;
    }

    public Etudiant toEntity(EtudiantDto dto) {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(dto.getId());
        etudiant.setPrenom(dto.getPrenom());
        etudiant.setNom(dto.getNom());
        etudiant.setEmail(dto.getEmail());
        etudiant.setPassword(dto.getPassword());
        etudiant.setRole(dto.getRole() != null ? Role.valueOf(dto.getRole().name()) : null); // Convert Role to String
        etudiant.setNumeroInscription(dto.getNumeroInscription());

        if (dto.getParcourId() != null) {
            Parcour parcour = new Parcour();
            parcour.setId(dto.getParcourId());
            etudiant.setParcour(parcour);
        }

        return etudiant;
    }
}
package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.springframework.stereotype.Component;

@Component
public class EtudiantMapper {

    public EtudiantDto toDTO(Etudiant etudiant) {
        EtudiantDto dto = new EtudiantDto(
                etudiant.getId(),
                etudiant.getPrenom(),
                etudiant.getNom(),
                etudiant.getEmail(),
                etudiant.getPassword(),
                etudiant.getRole(),
                etudiant.getNumeroInscription(),
                null, // Note non mappée ici, à faire séparément si besoin
                etudiant.getParcour() != null ? etudiant.getParcour().getId() : null
        );
        return dto;
    }

    public Etudiant toEntity(EtudiantDto dto) {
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

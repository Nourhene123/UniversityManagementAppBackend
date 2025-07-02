package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.springframework.stereotype.Component;
@Component
public class MatiereMapper {

    public MatiereDto toDTO(Matiere matiere) {
        MatiereDto dto = new MatiereDto();
        dto.setId(matiere.getId());
        dto.setNom(matiere.getNom());
        dto.setVolumeHoraire(matiere.getVolumeHoraire());
        dto.setCoefficient(matiere.getCoefficient());

        if (matiere.getPanier() != null) {
            dto.setPanierId(matiere.getPanier().getId());
        }

        if (matiere.getEnseignant() != null) {
            dto.setEnseignantId(matiere.getEnseignant().getId());
        }

        dto.setNotes(null);
        return dto;
    }

    public Matiere toEntity(MatiereDto dto) {
        Matiere matiere = new Matiere();
        matiere.setId(dto.getId());
        matiere.setNom(dto.getNom());
        matiere.setVolumeHoraire(dto.getVolumeHoraire());
        matiere.setCoefficient(dto.getCoefficient());
        return matiere;
    }
}

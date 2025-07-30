package org.example.plateformuniversitairebackend.Mapper;


import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.Entity.Classe;
import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Parcour;

import java.util.List;
import java.util.stream.Collectors;

public class ClasseMapper {

    public static ClasseDto toDto(Classe classe) {
        ClasseDto dto = new ClasseDto();
        dto.setId(classe.getId());
        dto.setNom(classe.getNom());
        dto.setSection(classe.getSection());
        dto.setParcourId(classe.getParcour() != null ? classe.getParcour().getId() : null);

        if (classe.getMatieres() != null) {
            dto.setMatiereIds(classe.getMatieres().stream()
                    .map(Matiere::getId)
                    .collect(Collectors.toList()));
        }

        if (classe.getEnseignants() != null) {
            dto.setEnseignantIds(classe.getEnseignants().stream()
                    .map(Enseignant::getId)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    public static Classe toEntity(ClasseDto dto, Parcour parcour,
                                  List<Matiere> matieres,
                                  List<Enseignant> enseignants) {
        Classe entity = new Classe();
        entity.setId(dto.getId());
        entity.setNom(dto.getNom());
        entity.setSection(dto.getSection());
        entity.setParcour(parcour);
        entity.setMatieres(matieres);
        entity.setEnseignants(enseignants);
        return entity;
    }
}
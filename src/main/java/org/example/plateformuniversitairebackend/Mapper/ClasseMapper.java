package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.Entity.Classe;
import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;@Component
public class ClasseMapper {
    private static final Logger logger = LoggerFactory.getLogger(ClasseMapper.class);

    public ClasseDto toDto(Classe classe) {
        if (classe == null) {
            logger.warn("Null Classe entity detected.");
            return new ClasseDto();
        }

        logger.debug("Mapping Classe: id={}, nom={}", classe.getId(), classe.getNom());
        ClasseDto dto = new ClasseDto();
        dto.setId(classe.getId());
        dto.setNom(classe.getNom());
        dto.setSection(classe.getSection());
        dto.setParcourId(classe.getParcour() != null ? classe.getParcour().getId() : null);
        dto.setMatiereIds(classe.getMatieres() != null ?
                classe.getMatieres().stream().map(Matiere::getId).collect(Collectors.toList()) : List.of());
        dto.setEnseignantIds(classe.getEnseignants() != null ?
                classe.getEnseignants().stream().map(Enseignant::getId).collect(Collectors.toList()) : List.of());
        dto.setEtudiantIds(classe.getEtudiants() != null ?
                classe.getEtudiants().stream().map(Etudiant::getId).collect(Collectors.toList()) : List.of());
        logger.debug("Mapped ClasseDto: id={}, nom={}", dto.getId(), dto.getNom());
        return dto;
    }

    public Classe toEntity(ClasseDto dto, Parcour parcour, List<Matiere> matieres, List<Enseignant> enseignants, List<Etudiant> etudiants) {
        if (dto == null) {
            logger.warn("Null ClasseDto detected.");
            return new Classe();
        }

        Classe classe = new Classe();
        classe.setId(dto.getId());
        classe.setNom(dto.getNom());
        classe.setSection(dto.getSection());
        classe.setParcour(parcour);
        classe.setMatieres(matieres);
        classe.setEnseignants(enseignants);
        classe.setEtudiants(etudiants);
        return classe;
    }
}
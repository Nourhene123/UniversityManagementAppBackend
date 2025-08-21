package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.Entity.Classe;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ClasseMapper {

    private final EtudiantRepository etudiantRepository;

    @Autowired
    public ClasseMapper(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    public ClasseDto toDto(Classe classe) {
        if (classe == null) return null;

        ClasseDto dto = new ClasseDto();
        dto.setId(classe.getId());
        dto.setNom(classe.getNom());
        dto.setSection(classe.getSection());
        dto.setParcourId(classe.getParcour() != null ? classe.getParcour().getId() : null);

        // Fetch students associated with the class
        List<Etudiant> etudiants = etudiantRepository.findByClasseId(classe.getId());
        dto.setEtudiantIds(etudiants.stream()
                .map(Etudiant::getId)
                .collect(Collectors.toList()));

        return dto;
    }

    public Classe toEntity(ClasseDto dto, Parcour parcour) {
        Classe classe = new Classe();
        classe.setId(dto.getId());
        classe.setNom(dto.getNom());
        classe.setSection(dto.getSection());
        classe.setParcour(parcour);
        return classe;
    }
}
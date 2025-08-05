package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.SemestreDto;
import org.example.plateformuniversitairebackend.Entity.Semestre;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class SemestreMapper {

    public SemestreDto toDTO(Semestre semestre) {
        SemestreDto dto = new SemestreDto();
        dto.setId(semestre.getId());
        dto.setNom(semestre.getNom());

        return dto;
    }

    public Semestre toEntity(SemestreDto dto) {
        Semestre semestre = new Semestre();
        semestre.setId(dto.getId());
        semestre.setNom(dto.getNom());
        return semestre;
    }
}

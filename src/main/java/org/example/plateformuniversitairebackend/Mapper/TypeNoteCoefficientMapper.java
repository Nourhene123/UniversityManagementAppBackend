package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.TypeNoteCoefficientDto;
import org.example.plateformuniversitairebackend.Entity.TypeNoteCoefficient;
import org.springframework.stereotype.Component;

@Component
public class TypeNoteCoefficientMapper {

    public TypeNoteCoefficientDto toDTO(TypeNoteCoefficient entity) {
        TypeNoteCoefficientDto dto = new TypeNoteCoefficientDto();
        dto.setId(entity.getId());
        dto.setTypeNote(entity.getTypeNote());
        dto.setCoefficient(entity.getCoefficient());
        if (entity.getMatiere() != null) {
            dto.setMatiereId(entity.getMatiere().getId());
        }
        return dto;
    }

    public TypeNoteCoefficient toEntity(TypeNoteCoefficientDto dto) {
        TypeNoteCoefficient entity = new TypeNoteCoefficient();
        entity.setId(dto.getId());
        entity.setTypeNote(dto.getTypeNote());
        entity.setCoefficient(dto.getCoefficient());
        return entity;
    }
}
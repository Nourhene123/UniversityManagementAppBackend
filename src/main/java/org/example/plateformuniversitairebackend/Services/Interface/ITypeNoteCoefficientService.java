package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.TypeNoteCoefficientDto;

import java.util.List;

public interface ITypeNoteCoefficientService {
    List<TypeNoteCoefficientDto> getCoefficientsByMatiere(Long matiereId);
    TypeNoteCoefficientDto saveCoefficient(TypeNoteCoefficientDto dto);
    TypeNoteCoefficientDto updateCoefficient(Long id, TypeNoteCoefficientDto dto);
    void deleteCoefficient(Long id);
}

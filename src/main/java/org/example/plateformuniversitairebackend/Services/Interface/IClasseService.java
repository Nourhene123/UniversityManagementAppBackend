package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;

import java.util.List;

public interface IClasseService {
    ClasseDto createClasse(ClasseDto dto);
    List<ClasseDto> getAllClasses();
    List<ClasseDto> getClassesByParcourId(Long parcourId);
    ClasseDto getClasseById(Long id);
    void deleteClasse(Long id);
    List<EtudiantDto> getEtudiantsByClasseId(Long classeId);
    List<ClasseDto> getClassesByEnseignantId(Long enseignantId);
}
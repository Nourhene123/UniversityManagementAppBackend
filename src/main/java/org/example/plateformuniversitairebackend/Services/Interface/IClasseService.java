package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.DTO.ClasseWithMatieresDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;

import java.util.List;

public interface IClasseService {
    ClasseDto createClasse(ClasseDto dto);
    ClasseDto updateClasse(Long id, ClasseDto dto);
    List<ClasseDto> getAllClasses();
    List<ClasseDto> getClassesByParcourId(Long parcourId);
    ClasseDto getClasseById(Long id);
    void deleteClasse(Long id);
    List<EtudiantDto> getEtudiantsByClasseId(Long classeId);
    List<ClasseWithMatieresDto> getClassesByEnseignantId(Long enseignantId);
    void assignStudentsToClasse(Long classeId, List<Long> etudiantIds);
}
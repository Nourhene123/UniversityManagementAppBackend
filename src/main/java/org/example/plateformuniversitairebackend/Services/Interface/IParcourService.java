package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.AssignationResultDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.DTO.ParcourWithStudentsDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;

import java.util.List;
import java.util.Map;

public interface IParcourService {
    List<ParcourDto> getAllParcours();
    ParcourDto getParcourById(Long id);
    ParcourDto saveParcour(ParcourDto dto);
    ParcourDto updateParcour(Long id, ParcourDto dto);
    void deleteParcour(Long id);
    Map<String, List<Etudiant>> assignManyEtudiantsToParcour(List<Long> etudiantIds, Long parcourId);

    List<ParcourWithStudentsDto> getStudentListByParcour();

    List<ParcourDto> getParcoursByEtudiantId(Long etudiantId);
    void removeEtudiantFromParcour(Long parcourId, Long etudiantId);
    /*List<Etudiant> assignManyEtudiantsToParcour(List<Long> etudiantIds, Long parcourId);*/
    List<ParcourDto> getParcoursByMatiereId(Long matiereId);
    List<EtudiantDto> getEtudiantsByParcourId(Long id);
}

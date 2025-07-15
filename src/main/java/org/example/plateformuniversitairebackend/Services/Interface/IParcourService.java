package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;

import java.util.List;

public interface IParcourService {
    List<ParcourDto> getAllParcours();
    ParcourDto getParcourById(Long id);
    ParcourDto saveParcour(ParcourDto dto);
    ParcourDto updateParcour(Long id, ParcourDto dto);
    void deleteParcour(Long id);
    List<Etudiant> assignManyEtudiantsToParcour(List<Long> etudiantIds, Long parcourId);
    List<ParcourDto> getParcoursByMatiereId(Long matiereId);
    List<EtudiantDto> getEtudiantsByParcourId(Long id);
}

package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.ParcourDto;

import java.util.List;

public interface IParcourService {
    List<ParcourDto> getAllParcours();
    ParcourDto getParcourById(Long id);
    ParcourDto saveParcour(ParcourDto dto);
    ParcourDto updateParcour(Long id, ParcourDto dto);
    void deleteParcour(Long id);
}

package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.ParcourDTO;

import java.util.List;

public interface IParcourService {
    List<ParcourDTO> getAllParcours();
    ParcourDTO getParcourById(Long id);
    ParcourDTO saveParcour(ParcourDTO dto);
    void deleteParcour(Long id);
}

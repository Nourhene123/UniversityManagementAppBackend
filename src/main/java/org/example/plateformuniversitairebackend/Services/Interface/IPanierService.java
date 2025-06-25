package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.PanierDTO;
import org.example.plateformuniversitairebackend.Entity.Panier;

import java.util.List;

public interface IPanierService {
    List<PanierDTO> getAllPaniers();
    PanierDTO getPanierById(Long id);
    PanierDTO savePanier(PanierDTO panierDTO);
    void deletePanier(Long id);
}

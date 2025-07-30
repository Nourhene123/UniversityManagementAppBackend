package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.PanierDto;
import org.example.plateformuniversitairebackend.Entity.Panier;

import java.util.List;

public interface IPanierService {
    List<PanierDto> getAllPaniers();
    PanierDto getPanierById(Long id);
    PanierDto savePanier(PanierDto panierDTO);
    void deletePanier(Long id);
    PanierDto updatePanier(Long id, PanierDto panierDTO);
    List<Panier> getPaniersBySemestre(Long semestreId);
    List<PanierDto> getPaniersByTeacher();
}

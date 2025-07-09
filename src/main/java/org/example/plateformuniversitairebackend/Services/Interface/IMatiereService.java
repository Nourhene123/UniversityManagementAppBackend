package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.DTO.PanierDto;

import java.util.List;


    public interface IMatiereService {
        List<MatiereDto> getAllMatieres();
        MatiereDto getMatiereById(Long id);
        MatiereDto saveMatiere(MatiereDto dto);
        void deleteMatiere(Long id);
        MatiereDto updateMatiere(Long id, MatiereDto Dto);
    }

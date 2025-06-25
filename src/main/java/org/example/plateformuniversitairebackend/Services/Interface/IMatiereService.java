package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.MatiereDTO;

import java.util.List;


    public interface IMatiereService {
        List<MatiereDTO> getAllMatieres();
        MatiereDTO getMatiereById(Long id);
        MatiereDTO saveMatiere(MatiereDTO dto);
        void deleteMatiere(Long id);
    }

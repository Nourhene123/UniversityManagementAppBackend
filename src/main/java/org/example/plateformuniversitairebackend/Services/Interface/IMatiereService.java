package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.MatiereAverageDto;
import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Parcour;

import java.util.List;


    public interface IMatiereService {
        List<MatiereDto> getAllMatieres();
        MatiereDto getMatiereById(Long id);
        MatiereDto saveMatiere(MatiereDto dto);
        MatiereDto createMatiere(MatiereDto dto);
        void deleteMatiere(Long id);
        MatiereDto updateMatiere(Long id, MatiereDto Dto);
        List<ParcourDto>getParcoursForEnseignant(String enseignantEmail);
        List<MatiereDto> getMatieresForEnseignant(String enseignantEmail);
        List<MatiereAverageDto> getMatiereAverages(Long matiereId);

    }

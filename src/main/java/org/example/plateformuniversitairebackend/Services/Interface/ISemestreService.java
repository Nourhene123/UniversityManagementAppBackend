package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.SemestreDTO;

import java.util.List;

public interface ISemestreService {
    List<SemestreDTO> getAllSemestres();
    SemestreDTO getSemestreById(Long id);
    SemestreDTO saveSemestre(SemestreDTO dto);
    void deleteSemestre(Long id);
}

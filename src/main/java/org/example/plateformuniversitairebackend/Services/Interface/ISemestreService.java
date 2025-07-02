package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.SemestreDto;

import java.util.List;

public interface ISemestreService {
    List<SemestreDto> getAllSemestres();
    SemestreDto getSemestreById(Long id);
    SemestreDto saveSemestre(SemestreDto dto);
    void deleteSemestre(Long id);
}

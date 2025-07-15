package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;

import java.util.List;

public interface IEtudiantService {
    List<Etudiant> getEtudiantsByParcourId(Long parcourId);

    Etudiant findByEmail(String email);
    Etudiant save(Etudiant etudiant);
}

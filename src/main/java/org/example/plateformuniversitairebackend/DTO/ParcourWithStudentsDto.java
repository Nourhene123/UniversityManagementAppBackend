package org.example.plateformuniversitairebackend.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
@Data
@AllArgsConstructor
public class ParcourWithStudentsDto {
    private String parcourNom;
    private int studentCount;
    private List<EtudiantDto> etudiants;

    public ParcourWithStudentsDto() {

    }
}

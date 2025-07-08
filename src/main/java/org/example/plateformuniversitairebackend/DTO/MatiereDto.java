package org.example.plateformuniversitairebackend.DTO;

import lombok.Data;

import java.util.List;

@Data
public class MatiereDto {
        private Long id;
        private String nom;
        private int volumeHoraire;
        private float coefficient;
        private Long panierId;
        private Long enseignantId;
        private List<NoteDto> notes;
}

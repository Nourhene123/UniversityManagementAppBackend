package org.example.plateformuniversitairebackend.DTO;

import com.fasterxml.jackson.annotation.JsonManagedReference;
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
        @JsonManagedReference
        private List<NoteDto> notes;


}

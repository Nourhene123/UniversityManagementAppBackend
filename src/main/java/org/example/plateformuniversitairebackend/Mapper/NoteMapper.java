package org.example.plateformuniversitairebackend.Mapper;

import org.example.plateformuniversitairebackend.DTO.NoteDto;
import org.example.plateformuniversitairebackend.Entity.Note;
import org.springframework.stereotype.Component;
@Component
public class NoteMapper {

    public NoteDto toDTO(Note note) {
        NoteDto dto = new NoteDto();
        dto.setId(note.getId());
        dto.setValeur(note.getValeur());
        dto.setTypeNote(note.getTypeNote());
        dto.setMatiereId(note.getMatiere() != null ? note.getMatiere().getId() : null);
        dto.setEtudiantId(note.getEtudiant() != null ? note.getEtudiant().getId() : null);
        return dto;
    }

    public Note toEntity(NoteDto dto) {
        Note note = new Note();
        note.setId(dto.getId());
        note.setValeur(dto.getValeur());
        note.setTypeNote(dto.getTypeNote());
        // Matiere, Etudiant, and Semestre are set in service layer
        return note;
    }
}
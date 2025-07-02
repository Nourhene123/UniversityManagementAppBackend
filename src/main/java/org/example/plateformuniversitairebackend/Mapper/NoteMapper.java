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

        if (note.getMatiere() != null) {
            dto.setMatiereId(note.getMatiere().getId());
        }

        return dto;
    }

    public Note toEntity(NoteDto dto) {
        Note note = new Note();
        note.setId(dto.getId());
        note.setValeur(dto.getValeur());
        note.setTypeNote(dto.getTypeNote());
        return note;
    }
}
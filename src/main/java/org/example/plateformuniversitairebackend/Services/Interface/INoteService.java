package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.NoteDto;

import java.util.List;

public interface INoteService {
    List<NoteDto> getAllNotes();
    NoteDto getNoteById(Long id);
    NoteDto saveNote(NoteDto dto);
    void deleteNote(Long id);
}
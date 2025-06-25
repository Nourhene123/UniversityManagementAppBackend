package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.NoteDTO;

import java.util.List;

public interface INoteService {
    List<NoteDTO> getAllNotes();
    NoteDTO getNoteById(Long id);
    NoteDTO saveNote(NoteDTO dto);
    void deleteNote(Long id);
}
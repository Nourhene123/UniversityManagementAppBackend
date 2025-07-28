package org.example.plateformuniversitairebackend.Services.Interface;

import org.example.plateformuniversitairebackend.DTO.MatiereAverageDto;
import org.example.plateformuniversitairebackend.DTO.NoteDto;
import org.example.plateformuniversitairebackend.Entity.TypeNote;

import java.util.List;

public interface INoteService {
    List<NoteDto> getAllNotes();
    NoteDto getNoteById(Long id);
    NoteDto saveNote(NoteDto dto);
    List<TypeNote> getAllNoteTypes();
    void deleteNote(Long id);
    List<NoteDto> getNotesByType(TypeNote typeNote);
    NoteDto updateNote(Long id, NoteDto dto);

    List<MatiereAverageDto> getMatiereAverages(Long matiereId, Long etudiantId);
}
package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.MatiereAverageDto;
import org.example.plateformuniversitairebackend.DTO.NoteDto;
import org.example.plateformuniversitairebackend.Entity.TypeNote;
import org.example.plateformuniversitairebackend.Services.Interface.INoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin("*")

    public class NoteController {

        private final INoteService noteService;

        public NoteController(INoteService noteService) {
            this.noteService = noteService;
        }

    @GetMapping("/types")
    public ResponseEntity<List<TypeNote>> getAllNoteTypes() {
        return ResponseEntity.ok(noteService.getAllNoteTypes());
    }

    @GetMapping
    public ResponseEntity<List<NoteDto>> getAllNotes() {
        return ResponseEntity.ok(noteService.getAllNotes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteDto> getNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.getNoteById(id));
    }

    @PostMapping
    public ResponseEntity<NoteDto> createNote(@RequestBody NoteDto dto) {
        NoteDto saved = noteService.saveNote(dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteDto> updateNote(@PathVariable Long id, @RequestBody NoteDto dto) {
        NoteDto updated = noteService.updateNote(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-type")
    public ResponseEntity<List<NoteDto>> getNotesByType(@RequestParam String typeNote) {
        return ResponseEntity.ok(noteService.getNotesByType(TypeNote.valueOf(typeNote)));
    }

}
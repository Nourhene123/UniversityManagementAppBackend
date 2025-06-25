package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.NoteDTO;
import org.example.plateformuniversitairebackend.Entity.Note;
import org.example.plateformuniversitairebackend.Services.Interface.INoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin("*")

    public class NoteController {

        private final INoteService noteService;

        public NoteController(INoteService noteService) {
            this.noteService = noteService;
        }

        @GetMapping
        public ResponseEntity<List<NoteDTO>> getAllNotes() {
            return ResponseEntity.ok(noteService.getAllNotes());
        }

        @GetMapping("/{id}")
        public ResponseEntity<NoteDTO> getNoteById(@PathVariable Long id) {
            return ResponseEntity.ok(noteService.getNoteById(id));
        }

        @PostMapping
        public ResponseEntity<NoteDTO> createNote(@RequestBody NoteDTO dto) {
            NoteDTO saved = noteService.saveNote(dto);
            return new ResponseEntity<>(saved, HttpStatus.CREATED);
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
            noteService.deleteNote(id);
            return ResponseEntity.noContent().build();
        }
    }
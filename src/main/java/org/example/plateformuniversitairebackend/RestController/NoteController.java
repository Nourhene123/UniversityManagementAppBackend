package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.NoteDto;
import org.example.plateformuniversitairebackend.Services.Interface.INoteService;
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

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
            noteService.deleteNote(id);
            return ResponseEntity.noContent().build();
        }
    }
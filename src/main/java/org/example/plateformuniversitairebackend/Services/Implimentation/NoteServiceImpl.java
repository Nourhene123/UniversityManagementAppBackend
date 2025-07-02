package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.NoteDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Note;
import org.example.plateformuniversitairebackend.Mapper.NoteMapper;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.NoteRepository;
import org.example.plateformuniversitairebackend.Services.Interface.INoteService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements INoteService {

        private final NoteRepository noteRepository;
        private final MatiereRepository matiereRepository;
        private final NoteMapper noteMapper;


        @Override
        public List<NoteDto> getAllNotes() {
            return noteRepository.findAll().stream()
                    .map(noteMapper::toDTO)
                    .collect(Collectors.toList());
        }

        @Override
        public NoteDto getNoteById(Long id) {
            Note note = noteRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Note not found with id: " + id));
            return noteMapper.toDTO(note);
        }

        @Override
        public NoteDto saveNote(NoteDto dto) {
            Note note = noteMapper.toEntity(dto);

            if (dto.getMatiereId() != null) {
                Matiere matiere = matiereRepository.findById(dto.getMatiereId())
                        .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + dto.getMatiereId()));
                note.setMatiere(matiere);
            }

            Note saved = noteRepository.save(note);
            return noteMapper.toDTO(saved);
        }

        @Override
        public void deleteNote(Long id) {
            if (!noteRepository.existsById(id)) {
                throw new RuntimeException("Note not found with id: " + id);
            }
            noteRepository.deleteById(id);
        }
    }
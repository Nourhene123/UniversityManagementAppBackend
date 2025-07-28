package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.MatiereAverageDto;
import org.example.plateformuniversitairebackend.DTO.NoteDto;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Mapper.MatiereMapper;
import org.example.plateformuniversitairebackend.Mapper.NoteMapper;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.NoteRepository;
import org.example.plateformuniversitairebackend.Repository.TypeNoteCoefficientRepository;
import org.example.plateformuniversitairebackend.Services.Interface.INoteService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements INoteService {

        private final NoteRepository noteRepository;
        private final MatiereRepository matiereRepository;
        private final NoteMapper noteMapper;

    private final TypeNoteCoefficientRepository coefficientRepository;

        private final EtudiantRepository etudiantRepository;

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

        if (dto.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(dto.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Etudiant not found with id: " + dto.getEtudiantId()));
            note.setEtudiant(etudiant);
        }

        Note saved = noteRepository.save(note);
        return noteMapper.toDTO(saved);
    }

    @Override
    public NoteDto updateNote(Long id, NoteDto dto) {
        Note existingNote = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found with id: " + id));
        Note note = noteMapper.toEntity(dto);
        note.setId(id);

        if (dto.getMatiereId() != null) {
            Matiere matiere = matiereRepository.findById(dto.getMatiereId())
                    .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + dto.getMatiereId()));
            note.setMatiere(matiere);
        }

        if (dto.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(dto.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Etudiant not found with id: " + dto.getEtudiantId()));
            note.setEtudiant(etudiant);
        }

        Note updated = noteRepository.save(note);
        return noteMapper.toDTO(updated);
    }

    @Override
    public List<TypeNote> getAllNoteTypes() {
        return List.of(TypeNote.values());
    }

    @Override
    public void deleteNote(Long id) {
        if (!noteRepository.existsById(id)) {
            throw new RuntimeException("Note not found with id: " + id);
        }
        noteRepository.deleteById(id);
    }

    @Override
    public List<NoteDto> getNotesByType(TypeNote typeNote) {
        return noteRepository.findByTypeNote(typeNote).stream()
                .map(noteMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Override
    public List<MatiereAverageDto> getMatiereAverages(Long matiereId, Long etudiantId) {
        List<Note> notes = (matiereId != null && etudiantId != null)
                ? noteRepository.findByMatiereIdAndEtudiantId(matiereId, etudiantId)
                : (matiereId != null ? noteRepository.findByMatiereId(matiereId)
                : noteRepository.findByEtudiantId(etudiantId));

        Set<Long> matiereIds = notes.stream()
                .map(note -> note.getMatiere().getId())
                .collect(Collectors.toSet());
        List<TypeNoteCoefficient> coefficients = coefficientRepository.findByMatiereIdIn(matiereIds);
        Map<Long, Map<TypeNote, Double>> coefficientMap = coefficients.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getMatiere().getId(),
                        Collectors.toMap(TypeNoteCoefficient::getTypeNote, TypeNoteCoefficient::getCoefficient)
                ));

        Map<Long, Map<Long, List<Note>>> groupedNotes = notes.stream()
                .collect(Collectors.groupingBy(
                        note -> note.getMatiere().getId(),
                        Collectors.groupingBy(note -> note.getEtudiant().getId())
                ));

        return groupedNotes.entrySet().stream()
                .flatMap(matiereEntry -> matiereEntry.getValue().entrySet().stream()
                        .map(etudiantEntry -> {
                            List<Note> studentNotes = etudiantEntry.getValue();
                            Map<TypeNote, Double> matiereCoefficients = coefficientMap.getOrDefault(matiereEntry.getKey(), Map.of());
                            double weightedSum = studentNotes.stream()
                                    .mapToDouble(note -> {
                                        Double coefficient = matiereCoefficients.getOrDefault(note.getTypeNote(), 0.0);
                                        return note.getValeur() * coefficient;
                                    })
                                    .sum();
                            double totalCoefficient = studentNotes.stream()
                                    .mapToDouble(note -> matiereCoefficients.getOrDefault(note.getTypeNote(), 0.0))
                                    .sum();
                            double moyenne = totalCoefficient > 0 ? weightedSum / totalCoefficient : 0.0;

                            MatiereAverageDto dto = new MatiereAverageDto();
                            dto.setMatiereId(matiereEntry.getKey());
                            dto.setEtudiantId(etudiantEntry.getKey());
                            dto.setMatiereNom(studentNotes.get(0).getMatiere().getNom());
                            dto.setEtudiantNom(studentNotes.get(0).getEtudiant().getPrenom() + " " + studentNotes.get(0).getEtudiant().getNom());
                            dto.setMoyenne(Math.round(moyenne * 100.0) / 100.0);
                            return dto;
                        }))
                .collect(Collectors.toList());
    }
}
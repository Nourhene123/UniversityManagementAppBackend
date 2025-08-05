package org.example.plateformuniversitairebackend.Services.Implimentation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.MatiereAverageDto;
import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Mapper.MatiereMapper;
import org.example.plateformuniversitairebackend.Repository.*;
import org.example.plateformuniversitairebackend.Services.Interface.IMatiereService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.hibernate.sql.ast.SqlTreeCreationLogger.LOGGER;

@Service
@RequiredArgsConstructor
public class MatiereServiceImpl implements IMatiereService {
    private final MatiereRepository matiereRepository;
    private final PanierRepository panierRepository;

    private final NoteRepository noteRepository;
    private final TypeNoteCoefficientRepository coefficientRepository;
    private final EnseignantRepository enseignantRepository;
    private final MatiereMapper matiereMapper;



    @Override
    public List<MatiereDto> getAllMatieres() {
        return matiereRepository.findAll().stream()
                .map(matiereMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MatiereDto getMatiereById(Long id) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + id));
        return matiereMapper.toDTO(matiere);
    }
    @Override
    public List<MatiereAverageDto> getMatiereAverages(Long matiereId) {
        // Verify matiere exists
        Matiere matiere = matiereRepository.findById(matiereId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matiere not found with id: " + matiereId));

        // Fetch notes for the matiere
        List<Note> notes = noteRepository.findByMatiereId(matiereId);
        if (notes.isEmpty()) {
            return List.of();
        }

        // Fetch coefficients for the matiere
        List<TypeNoteCoefficient> coefficients = coefficientRepository.findByMatiereId(matiereId);
        Map<TypeNote, Double> coefficientMap = coefficients.stream()
                .collect(Collectors.toMap(TypeNoteCoefficient::getTypeNote, TypeNoteCoefficient::getCoefficient, (v1, v2) -> v1));

        // Group notes by student
        Map<Long, List<Note>> groupedNotes = notes.stream()
                .collect(Collectors.groupingBy(note -> note.getEtudiant().getId()));

        // Calculate weighted averages for each student
        return groupedNotes.entrySet().stream()
                .map(entry -> {
                    Long etudiantId = entry.getKey();
                    List<Note> studentNotes = entry.getValue();
                    Etudiant etudiant = studentNotes.get(0).getEtudiant();

                    // Calculate weighted sum and sum of coefficients
                    double weightedSum = 0.0;
                    double coefficientSum = 0.0;

                    for (Note note : studentNotes) {
                        Double typeCoefficient = coefficientMap.getOrDefault(note.getTypeNote(), 1.0);
                        weightedSum += note.getValeur() * typeCoefficient;
                        coefficientSum += typeCoefficient;
                    }

                    // Calculate weighted average, handle division by zero
                    double moyenne = coefficientSum > 0 ? weightedSum / coefficientSum : 0.0;

                    // Cap the average at 20
                    moyenne = Math.min(moyenne, 20.0);

                    // Round to two decimal places
                    moyenne = Math.round(moyenne * 100.0) / 100.0;

                    MatiereAverageDto dto = new MatiereAverageDto();
                    dto.setMatiereId(matiereId);
                    dto.setMatiereNom(matiere.getNom());
                    dto.setEtudiantId(etudiantId);
                    dto.setEtudiantNom(etudiant.getPrenom() + " " + etudiant.getNom());
                    dto.setMoyenne(moyenne);
                    return dto;
                })
                .collect(Collectors.toList());
    }
    @Override
    public MatiereDto saveMatiere(MatiereDto dto) {
        Matiere matiere = matiereMapper.toEntity(dto);

        if (dto.getPanierId() != null) {
            Panier panier = panierRepository.findById(dto.getPanierId())
                    .orElseThrow(() -> new RuntimeException("Panier not found with id: " + dto.getPanierId()));
            matiere.setPanier(panier);
        }

        if (dto.getEnseignantId() != null) {
            Enseignant enseignant = enseignantRepository.findById(dto.getEnseignantId())
                    .orElseThrow(() -> new RuntimeException("Enseignant not found with id: " + dto.getEnseignantId()));
            matiere.setEnseignant(enseignant);
        }

        Matiere saved = matiereRepository.save(matiere);
        return matiereMapper.toDTO(saved);
    }

    @Override
    public void deleteMatiere(Long id) {
        if (!matiereRepository.existsById(id)) {
            throw new RuntimeException("Matiere not found with id: " + id);
        }
        matiereRepository.deleteById(id);
    }

    @Override
    @Transactional
    public MatiereDto updateMatiere(Long id, MatiereDto dto) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matiere not found with id: " + id));

        if (dto.getPanierId() == null || dto.getEnseignantId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "panierId and enseignantId cannot be null");
        }

        matiere.setNom(dto.getNom());
        matiere.setVolumeHoraire(dto.getVolumeHoraire());
        matiere.setCoefficient(dto.getCoefficient());


        Panier panier = panierRepository.findById(dto.getPanierId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Panier not found with id: " + dto.getPanierId()));
        matiere.setPanier(panier);

        Enseignant enseignant = enseignantRepository.findById(dto.getEnseignantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant not found with id: " + dto.getEnseignantId()));
        matiere.setEnseignant(enseignant);


        Matiere updated = matiereRepository.save(matiere);
        return matiereMapper.toDTO(updated);
    }
    @Override
    public List<MatiereDto> getMatieresForEnseignant(String enseignantEmail) {
        Enseignant enseignant = enseignantRepository.findByEmail(enseignantEmail);
        if (enseignant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant not found with email: " + enseignantEmail);
        }
        List<Matiere> matieres = matiereRepository.findByEnseignant(enseignant);
        return matieres.stream()
                .map(matiereMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<Parcour> getParcoursForEnseignant(String enseignantEmail) {
        Enseignant enseignant = enseignantRepository.findByEmail(enseignantEmail);
        if (enseignant == null) {
            throw new RuntimeException("Enseignant not found with email: " );
        }

        return matiereRepository.findByEnseignant(enseignant).stream()
                .map(m -> m.getPanier().getParcour())
                .distinct()
                .collect(Collectors.toList());
    }



}

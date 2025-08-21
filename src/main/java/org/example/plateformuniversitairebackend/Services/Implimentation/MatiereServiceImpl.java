package org.example.plateformuniversitairebackend.Services.Implimentation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.MatiereAverageDto;
import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Mapper.MatiereMapper;
import org.example.plateformuniversitairebackend.Mapper.ParcourMapper;
import org.example.plateformuniversitairebackend.Repository.*;
import org.example.plateformuniversitairebackend.Services.Interface.IMatiereService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatiereServiceImpl implements IMatiereService {
    private final MatiereRepository matiereRepository;
    private final PanierRepository panierRepository;
    private final NoteRepository noteRepository;
    private final TypeNoteCoefficientRepository coefficientRepository;
    private final EnseignantRepository enseignantRepository;
    private final MatiereMapper matiereMapper;
    private final ParcourRepository parcourRepository;
    private final ParcourMapper parcourMapper;

    @Override
    public List<MatiereDto> getAllMatieres() {
        return matiereRepository.findAll().stream()
                .map(matiereMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MatiereDto getMatiereById(Long id) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matiere not found with id: " + id));
        return matiereMapper.toDTO(matiere);
    }

    @Override
    @Transactional
    public MatiereDto createMatiere(MatiereDto dto) {
        if (dto.getId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID must be null for creating a new Matiere");
        }

        Matiere matiere = matiereMapper.toEntity(dto);

        if (dto.getEnseignantId() != null) {
            Enseignant enseignant = enseignantRepository.findById(dto.getEnseignantId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant not found with id: " + dto.getEnseignantId()));
            matiere.setEnseignant(enseignant);
        }

        Matiere saved = matiereRepository.save(matiere);
        return matiereMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public MatiereDto saveMatiere(MatiereDto dto) {
        if (dto.getId() == null) {
            return createMatiere(dto);
        } else {
            return updateMatiere(dto.getId(), dto);
        }
    }

    @Override
    @Transactional
    public MatiereDto updateMatiere(Long id, MatiereDto dto) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matiere not found with id: " + id));

        matiere.setNom(dto.getNom());
        matiere.setVolumeHoraire(dto.getVolumeHoraire());
        matiere.setCoefficient(dto.getCoefficient());

        if (dto.getEnseignantId() != null) {
            Enseignant enseignant = enseignantRepository.findById(dto.getEnseignantId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant not found with id: " + dto.getEnseignantId()));
            matiere.setEnseignant(enseignant);
        } else {
            matiere.setEnseignant(null);
        }

        Matiere updated = matiereRepository.save(matiere);
        return matiereMapper.toDTO(updated);
    }

    @Override
    @Transactional
    public void deleteMatiere(Long id) {
        if (!matiereRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Matiere not found with id: " + id);
        }
        matiereRepository.deleteById(id);
    }

    @Override
    public List<MatiereAverageDto> getMatiereAverages(Long matiereId) {
        Matiere matiere = matiereRepository.findById(matiereId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matiere not found with id: " + matiereId));

        List<Note> notes = noteRepository.findByMatiereId(matiereId);
        if (notes.isEmpty()) {
            return List.of();
        }

        List<TypeNoteCoefficient> coefficients = coefficientRepository.findByMatiereId(matiereId);
        Map<TypeNote, Double> coefficientMap = coefficients.stream()
                .collect(Collectors.toMap(TypeNoteCoefficient::getTypeNote, TypeNoteCoefficient::getCoefficient, (v1, v2) -> v1));

        Map<Long, List<Note>> groupedNotes = notes.stream()
                .collect(Collectors.groupingBy(note -> note.getEtudiant().getId()));

        return groupedNotes.entrySet().stream()
                .map(entry -> {
                    Long etudiantId = entry.getKey();
                    List<Note> studentNotes = entry.getValue();
                    Etudiant etudiant = studentNotes.get(0).getEtudiant();

                    double weightedSum = 0.0;
                    double coefficientSum = 0.0;

                    for (Note note : studentNotes) {
                        Double typeCoefficient = coefficientMap.getOrDefault(note.getTypeNote(), 1.0);
                        weightedSum += (double) note.getValeur() * typeCoefficient;
                        coefficientSum += typeCoefficient;
                    }

                    double moyenne = coefficientSum > 0 ? weightedSum / coefficientSum : 0.0;
                    moyenne = Math.min(moyenne, 20.0);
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
    public List<ParcourDto> getParcoursForEnseignant(String email) {
        List<Matiere> matieres = matiereRepository.findByEnseignantEmail(email);
        if (matieres.isEmpty()) {
            return List.of();
        }
        List<Panier> paniers = panierRepository.findByMatieresIn(matieres);
        List<Parcour> parcours = parcourRepository.findByPaniersIn(paniers);
        return parcours.stream()
                .map(parcourMapper::toDTO)
                .collect(Collectors.toList());
    }
}
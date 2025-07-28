package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.TypeNoteCoefficientDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.TypeNoteCoefficient;
import org.example.plateformuniversitairebackend.Mapper.TypeNoteCoefficientMapper;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.TypeNoteCoefficientRepository;
import org.example.plateformuniversitairebackend.Services.Interface.ITypeNoteCoefficientService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeNoteCoefficientServiceImpl implements ITypeNoteCoefficientService {

    private final TypeNoteCoefficientRepository coefficientRepository;
    private final MatiereRepository matiereRepository;
    private final TypeNoteCoefficientMapper coefficientMapper;

    @Override
    public List<TypeNoteCoefficientDto> getCoefficientsByMatiere(Long matiereId) {
        Matiere matiere = matiereRepository.findById(matiereId)
                .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + matiereId));
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!matiere.getEnseignant().getEmail().equals(userEmail)) {
            throw new SecurityException("You are not authorized to view coefficients for this matiere");
        }
        return coefficientRepository.findByMatiereId(matiereId).stream()
                .map(coefficientMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TypeNoteCoefficientDto saveCoefficient(TypeNoteCoefficientDto dto) {
        if (dto.getCoefficient() <= 0) {
            throw new IllegalArgumentException("Coefficient must be positive");
        }
        Matiere matiere = matiereRepository.findById(dto.getMatiereId())
                .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + dto.getMatiereId()));
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!matiere.getEnseignant().getEmail().equals(userEmail)) {
            throw new SecurityException("You are not authorized to set coefficients for this matiere");
        }
        TypeNoteCoefficient existing = coefficientRepository.findByMatiereIdAndTypeNote(dto.getMatiereId(), dto.getTypeNote())
                .orElse(null);
        if (existing != null) {
            throw new RuntimeException("Coefficient already exists for TypeNote: " + dto.getTypeNote() + " and Matiere: " + dto.getMatiereId());
        }
        TypeNoteCoefficient entity = coefficientMapper.toEntity(dto);
        entity.setMatiere(matiere);
        TypeNoteCoefficient saved = coefficientRepository.save(entity);
        return coefficientMapper.toDTO(saved);
    }

    @Override
    public TypeNoteCoefficientDto updateCoefficient(Long id, TypeNoteCoefficientDto dto) {
        if (dto.getCoefficient() <= 0) {
            throw new IllegalArgumentException("Coefficient must be positive");
        }
        TypeNoteCoefficient existing = coefficientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coefficient not found with id: " + id));
        Matiere matiere = matiereRepository.findById(dto.getMatiereId())
                .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + dto.getMatiereId()));
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!matiere.getEnseignant().getEmail().equals(userEmail)) {
            throw new SecurityException("You are not authorized to update coefficients for this matiere");
        }
        existing.setTypeNote(dto.getTypeNote());
        existing.setCoefficient(dto.getCoefficient());
        existing.setMatiere(matiere);
        TypeNoteCoefficient updated = coefficientRepository.save(existing);
        return coefficientMapper.toDTO(updated);
    }

    @Override
    public void deleteCoefficient(Long id) {
        TypeNoteCoefficient coefficient = coefficientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Coefficient not found with id: " + id));
        String userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!coefficient.getMatiere().getEnseignant().getEmail().equals(userEmail)) {
            throw new SecurityException("You are not authorized to delete coefficients for this matiere");
        }
        coefficientRepository.deleteById(id);
    }
}

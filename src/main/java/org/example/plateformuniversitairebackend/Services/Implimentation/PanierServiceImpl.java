package org.example.plateformuniversitairebackend.Services.Implimentation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.PanierDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Entity.Semestre;
import org.example.plateformuniversitairebackend.Mapper.PanierMapper;
import org.example.plateformuniversitairebackend.Mapper.SemestreMapper;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Repository.SemestreRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IPanierService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PanierServiceImpl implements IPanierService {

    private final PanierRepository panierRepository;
    private final MatiereRepository matiereRepository;
    private final ParcourRepository parcourRepository;
    private final PanierMapper panierMapper;
    private final SemestreRepository semestreRepository;



    @Override
    public List<PanierDto> getAllPaniers() {
        return panierRepository.findAll().stream()
                .map(panierMapper::toDTO)
                .collect(Collectors.toList());
    }
    private String getAuthenticatedTeacherEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
    @Override
    public List<PanierDto> getPaniersByTeacher() {
        String teacherEmail = getAuthenticatedTeacherEmail();
        List<Matiere> teacherMatieres = matiereRepository.findByEnseignantEmail(teacherEmail);
        if (teacherMatieres.isEmpty()) {
            return List.of();
        }
        List<Long> panierIds = teacherMatieres.stream()
                .map(Matiere::getPanierId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        return panierRepository.findAllById(panierIds).stream()
                .map(panierMapper::toDTO)
                .collect(Collectors.toList());
    }
    @Override
    public PanierDto getPanierById(Long id) {
        Panier panier = panierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Panier not found with id: " + id));
        return panierMapper.toDTO(panier);
    }

    @Override
    public PanierDto savePanier(PanierDto panierDTO) {
        Panier panier = panierMapper.toEntity(panierDTO);

        if (panierDTO.getParcourId() != null) {
            Parcour parcour = parcourRepository.findById(panierDTO.getParcourId())
                    .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + panierDTO.getParcourId()));
            panier.setParcour(parcour);
        }

        if (panierDTO.getMatiereIds() != null && !panierDTO.getMatiereIds().isEmpty()) {
            List<Matiere> matieres = panierDTO.getMatiereIds().stream()
                    .map(id -> matiereRepository.findById(id)
                            .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + id)))
                    .collect(Collectors.toList());
            panier.setMatieres(matieres);
        }

        Panier savedPanier = panierRepository.save(panier);
        return panierMapper.toDTO(savedPanier);
    }

    @Override
    public void deletePanier(Long id) {
        if (!panierRepository.existsById(id)) {
            throw new RuntimeException("Panier not found with id: " + id);
        }
        panierRepository.deleteById(id);
    }
    @Override
    @Transactional
    public PanierDto updatePanier(Long id, PanierDto panierDTO) {
        Panier panier = panierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Panier not found with id: " + id));

        panier.setNom(panierDTO.getNom());
        panier.setCoefficientTotal(panierDTO.getCoefficientTotal());

        if (panierDTO.getSemestreId() != null) {
            Semestre semestre = semestreRepository.findById(panierDTO.getSemestreId())
                    .orElseThrow(() -> new RuntimeException("Semestre not found with id: " + panierDTO.getSemestreId()));
            panier.setSemestre(semestre);
        } else {
            panier.setSemestre(null); // Réinitialise si aucun semestreId
        }

        if (panierDTO.getParcourId() != null) {
            Parcour parcour = parcourRepository.findById(panierDTO.getParcourId())
                    .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + panierDTO.getParcourId()));
            panier.setParcour(parcour);
        } else {
            panier.setParcour(null);
        }

        panier.getMatieres().clear();
        if (panierDTO.getMatiereIds() != null && !panierDTO.getMatiereIds().isEmpty()) {
            List<Matiere> matieres = panierDTO.getMatiereIds().stream()
                    .map(matiereId -> matiereRepository.findById(matiereId)
                            .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + matiereId)))
                    .collect(Collectors.toList());
            panier.getMatieres().addAll(matieres);
        }

        Panier updatedPanier = panierRepository.save(panier);
        return panierMapper.toDTO(updatedPanier);
    }

    @Override
    public List<Panier> getPaniersBySemestre(Long semestreId) {
        Semestre semestre = semestreRepository.findById(semestreId)
                .orElseThrow(() -> new RuntimeException("Semestre not found with id: " + semestreId));
        return panierRepository.findBySemestre(semestre);
    }
}

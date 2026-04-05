package org.example.plateformuniversitairebackend.Services.Implimentation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.DTO.ParcourWithStudentsDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Mapper.EtudiantMapper;
import org.example.plateformuniversitairebackend.Mapper.ParcourMapper;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IParcourService;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParcourServiceImpl implements IParcourService {
    private final ParcourRepository parcourRepository;
    private final PanierRepository panierRepository;
    private final EtudiantRepository etudiantRepository;
    private final MatiereRepository matiereRepository;
    private final ParcourMapper parcourMapper;
    private final EtudiantMapper etudiantMapper;
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<ParcourDto> getAllParcours() {
        return parcourRepository.findAll().stream()
                .map(parcourMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ParcourDto getParcourById(Long id) {
        Parcour parcour = parcourRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + id));
        return parcourMapper.toDTO(parcour);
    }

    @Override
    @Transactional
    public ParcourDto saveParcour(ParcourDto dto) {
        Parcour parcour = parcourMapper.toEntity(dto);
        parcour.setId(null);

        if (dto.getPanierIds() != null && !dto.getPanierIds().isEmpty()) {
            List<Panier> paniers = panierRepository.findAllById(dto.getPanierIds());
            if (paniers.size() != dto.getPanierIds().size()) {
                throw new RuntimeException("Un ou plusieurs paniers sont introuvables");
            }
            parcour.setPaniers(paniers);
        } else {
            parcour.setPaniers(new ArrayList<>());
        }

        Parcour savedParcour = parcourRepository.save(parcour);
        return parcourMapper.toDTO(savedParcour);
    }

    @Override
    public void deleteParcour(Long id) {
        if (!parcourRepository.existsById(id)) {
            throw new RuntimeException("Parcour not found with id: " + id);
        }
        parcourRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ParcourDto updateParcour(Long id, ParcourDto dto) {
        Parcour existingParcour = parcourRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + id));

        existingParcour.setNom(dto.getNom());
        existingParcour.setAnnee(dto.getAnnee());
        existingParcour.setLibelle(dto.getLibelle());

        if (dto.getPanierIds() != null && !dto.getPanierIds().isEmpty()) {
            List<Panier> newPaniers = panierRepository.findAllById(dto.getPanierIds());
            if (newPaniers.size() != dto.getPanierIds().size()) {
                throw new RuntimeException("One or more Paniers not found");
            }

            if (existingParcour.getPaniers() == null) {
                existingParcour.setPaniers(new ArrayList<>());
            } else {
                existingParcour.getPaniers().clear();
            }

            existingParcour.getPaniers().addAll(newPaniers);
        } else {
            if (existingParcour.getPaniers() != null) {
                existingParcour.getPaniers().clear();
            }
        }

        Parcour updated = parcourRepository.save(existingParcour);
        return parcourMapper.toDTO(updated);
    }

    @Override
    @Transactional
    public Map<String, List<Etudiant>> assignManyEtudiantsToParcour(List<Long> etudiantIds, Long parcourId) {
        Parcour parcour = parcourRepository.findById(parcourId)
                .orElseThrow(() -> new EntityNotFoundException("Parcour non trouvé"));

        List<Etudiant> success = new ArrayList<>();
        List<Etudiant> failed = new ArrayList<>();

        for (Long etudiantId : etudiantIds) {
            try {
                Etudiant etudiant = etudiantRepository.findById(etudiantId)
                        .orElseThrow(() -> new EntityNotFoundException("Etudiant non trouvé: " + etudiantId));
                etudiant.setParcour(parcour);
                etudiantRepository.save(etudiant);

                if (!parcour.getEtudiants().contains(etudiant)) {
                    parcour.getEtudiants().add(etudiant);
                }

                success.add(etudiant);
            } catch (Exception e) {
                failed.add(etudiantRepository.findById(etudiantId).orElse(null));
                System.err.println("Erreur assignation étudiant " + etudiantId + ": " + e.getMessage());
            }
        }

        parcourRepository.save(parcour);

        Map<String, List<Etudiant>> result = new HashMap<>();
        result.put("success", success);
        result.put("failed", failed);
        return result;
    }

    @Override
    public List<EtudiantDto> getEtudiantsByParcourId(Long id) {
        Parcour parcour = parcourRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + id));

        List<Etudiant> etudiants = etudiantRepository.findByParcour(parcour);

        return etudiants.stream()
                .map(etudiantMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ParcourDto> getParcoursByMatiereId(Long matiereId) {
        matiereRepository.findById(matiereId)
                .orElseThrow(() -> new RuntimeException("Matiere not found: " + matiereId));
        List<Panier> paniers = panierRepository.findByMatiereId(matiereId);
        return parcourRepository.findByPaniersIn(paniers).stream()
                .map(parcourMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ParcourWithStudentsDto> getStudentListByParcour() {
        List<Parcour> parcours = parcourRepository.findAll();
        if (parcours.isEmpty()) {
            System.out.println("No parcours found in the database.");
            return Collections.emptyList();
        }

        List<ParcourWithStudentsDto> result = new ArrayList<>();
        for (Parcour parcour : parcours) {
            Hibernate.initialize(parcour);
            List<Etudiant> etudiants = etudiantRepository.findByParcour(parcour);
            System.out.println("Fetching students for parcour: " + parcour.getNom() + ", count: " + etudiants.size());

            List<Etudiant> validEtudiants = etudiants.stream()
                    .filter(e -> e != null && e.getId() != null && e.getPrenom() != null && e.getNom() != null)
                    .peek(e -> System.out.println("Etudiant: id=" + e.getId() + ", prenom=" + e.getPrenom() + ", nom=" + e.getNom()))
                    .collect(Collectors.toList());

            ParcourWithStudentsDto dto = new ParcourWithStudentsDto();
            dto.setParcourNom(parcour.getNom() != null ? parcour.getNom() : "Unknown");
            dto.setStudentCount(validEtudiants.size());
            dto.setEtudiants(validEtudiants.stream()
                    .map(etudiantMapper::toDTO)
                    .peek(dtoEtudiant -> System.out.println("Mapped EtudiantDto: id=" + dtoEtudiant.getId() + ", prenom=" + dtoEtudiant.getPrenom() + ", nom=" + dtoEtudiant.getNom()))
                    .collect(Collectors.toList()));

            result.add(dto);
        }

        return result;
    }

    @Override
    @Transactional
    public List<ParcourDto> getParcoursByEtudiantId(Long etudiantId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EntityNotFoundException("Etudiant non trouvé: " + etudiantId));

        List<Parcour> parcours = parcourRepository.findByEtudiantsContaining(etudiant);
        return parcours.stream()
                .map(parcourMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void removeEtudiantFromParcour(Long parcourId, Long etudiantId) {
        Parcour parcour = parcourRepository.findById(parcourId)
                .orElseThrow(() -> new EntityNotFoundException("Parcour non trouvé: " + parcourId));

        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EntityNotFoundException("Etudiant non trouvé: " + etudiantId));

        if (!parcour.getEtudiants().contains(etudiant)) {
            throw new RuntimeException("L'étudiant n'est pas assigné à ce parcours");
        }

        etudiant.setParcour(null);
        parcour.getEtudiants().remove(etudiant);

        etudiantRepository.save(etudiant);
        parcourRepository.save(parcour);
    }
}
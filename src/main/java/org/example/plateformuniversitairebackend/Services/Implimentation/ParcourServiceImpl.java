package org.example.plateformuniversitairebackend.Services.Implimentation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.AssignationResultDto;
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

import java.util.*;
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
            paniers.forEach(panier -> panier.setParcour(parcour));
        } else {
            parcour.setPaniers(null);
        }


        Parcour savedParcour = parcourRepository.save(parcour);

        if (dto.getEtudiantIds() != null && !dto.getEtudiantIds().isEmpty()) {
            List<Etudiant> etudiants = etudiantRepository.findAllById(dto.getEtudiantIds());
            if (etudiants.size() != dto.getEtudiantIds().size()) {
                throw new RuntimeException("Un ou plusieurs étudiants sont introuvables");
            }
            for (Etudiant etu : etudiants) {
                etu.setParcour(savedParcour);
            }
            etudiantRepository.saveAll(etudiants);
        }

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

                existingParcour.getPaniers().removeIf(panier -> !dto.getPanierIds().contains(panier.getId()));
            }

            for (Panier newPanier : newPaniers) {
                if (!existingParcour.getPaniers().contains(newPanier)) {
                    existingParcour.getPaniers().add(newPanier);
                    newPanier.setParcour(existingParcour);
                }
            }
        } else {

            if (existingParcour.getPaniers() != null) {
                existingParcour.getPaniers().forEach(panier -> panier.setParcour(null));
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

                // Ajoute à la liste dans Parcour si pas déjà présent
                if (!parcour.getEtudiants().contains(etudiant)) {
                    parcour.getEtudiants().add(etudiant);
                }

                success.add(etudiant);
            } catch (Exception e) {
                failed.add(etudiantRepository.findById(etudiantId).orElse(null));
                System.err.println("Erreur assignation étudiant " + etudiantId + ": " + e.getMessage());
            }
        }

        // Pas obligatoire de save `parcour`, car cascade = ALL (mais peut aider si on veut forcer la synchro)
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
                .map(etudiant -> etudiantMapper.toDTO(etudiant))
                .collect(Collectors.toList());
    }

    @Override
    public List<ParcourDto> getParcoursByMatiereId(Long matiereId) {
        matiereRepository.findById(matiereId)
                .orElseThrow(() -> new RuntimeException("Matiere not found: " + matiereId));
        List<Panier> paniers = panierRepository.findByMatiereId(matiereId);
        return paniers.stream()
                .map(panier -> panier.getParcour())
                .filter(parcour -> parcour != null)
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


}

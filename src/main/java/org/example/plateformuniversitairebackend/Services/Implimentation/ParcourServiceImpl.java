package org.example.plateformuniversitairebackend.Services.Implimentation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Mapper.EtudiantMapper;
import org.example.plateformuniversitairebackend.Mapper.ParcourMapper;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IParcourService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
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
    public List<Etudiant> assignManyEtudiantsToParcour(List<Long> etudiantIds, Long parcourId) {
        Parcour parcour = parcourRepository.findById(parcourId)
                .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + parcourId));
        System.out.println("Found Parcour: " + parcour.getId() + ", " + parcour.getNom());

        List<Etudiant> etudiants = etudiantRepository.findAllById(etudiantIds);
        System.out.println("Found Etudiants: " + etudiants.size() + " students for IDs: " + etudiantIds);

        if (etudiants.isEmpty()) {
            throw new RuntimeException("No students found for the provided IDs: " + etudiantIds);
        }

        try {
            // Execute custom JPQL query to update parcour_id
            System.out.println("Executing JPQL query to assign Parcour ID: " + parcourId + " to Etudiant IDs: " + etudiantIds);
            etudiantRepository.assignParcourToEtudiants(etudiantIds, parcour);
            entityManager.flush();
            System.out.println("Successfully executed JPQL update for " + etudiantIds.size() + " etudiants for Parcour: " + parcourId);

            // Verify update
            List<Etudiant> updatedEtudiants = etudiantRepository.findAllById(etudiantIds);
            for (Etudiant updatedEtudiant : updatedEtudiants) {
                System.out.println("Verified Etudiant: " + updatedEtudiant.getId() + ", prenom: " + updatedEtudiant.getPrenom() + ", new parcour_id: " + (updatedEtudiant.getParcour() != null ? updatedEtudiant.getParcour().getId() : null));
            }
            return updatedEtudiants;
        } catch (Exception e) {
            System.err.println("Error updating etudiants: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to update etudiants: " + e.getMessage(), e);
        }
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

}

package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Mapper.ParcourMapper;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IParcourService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service

@RequiredArgsConstructor
public class ParcourServiceImpl implements IParcourService {
    private final ParcourRepository parcourRepository;
    private final PanierRepository panierRepository;
    private final EtudiantRepository etudiantRepository;
    private final ParcourMapper parcourMapper;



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
    public ParcourDto saveParcour(ParcourDto dto) {
        Parcour parcour = parcourMapper.toEntity(dto);
        // Ensure id is null for new entities to allow database generation
        parcour.setId(null);

        // Handle optional etudiantId
        if (dto.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(dto.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Etudiant not found with id: " + dto.getEtudiantId()));
            parcour.setEtudiant(etudiant);
        } else {
            parcour.setEtudiant(null); // Allow null Etudiant
        }

        // Handle paniers
        if (dto.getPanierIds() != null && !dto.getPanierIds().isEmpty()) {
            List<Panier> paniers = panierRepository.findAllById(dto.getPanierIds());
            if (paniers.size() != dto.getPanierIds().size()) {
                throw new RuntimeException("One or more Paniers not found");
            }
            parcour.setPaniers(paniers);
            paniers.forEach(panier -> panier.setParcour(parcour));
        } else {
            parcour.setPaniers(null);
        }

        Parcour saved = parcourRepository.save(parcour);
        return parcourMapper.toDTO(saved);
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

        // Update fields
        existingParcour.setNom(dto.getNom());
        existingParcour.setAnnee(dto.getAnnee());
        existingParcour.setLibelle(dto.getLibelle());

        // Update Etudiant (optional)
        if (dto.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(dto.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Etudiant not found with id: " + dto.getEtudiantId()));
            existingParcour.setEtudiant(etudiant);
        } else {
            existingParcour.setEtudiant(null);
        }

        // Update Paniers
        if (dto.getPanierIds() != null && !dto.getPanierIds().isEmpty()) {
            List<Panier> newPaniers = panierRepository.findAllById(dto.getPanierIds());
            if (newPaniers.size() != dto.getPanierIds().size()) {
                throw new RuntimeException("One or more Paniers not found");
            }
            // Clear existing Paniers to avoid orphaned relationships
            if (existingParcour.getPaniers() != null) {
                existingParcour.getPaniers().forEach(panier -> panier.setParcour(null));
                existingParcour.getPaniers().clear();
            }
            existingParcour.setPaniers(newPaniers);
            newPaniers.forEach(panier -> panier.setParcour(existingParcour));
        } else {
            // Clear Paniers if none provided
            if (existingParcour.getPaniers() != null) {
                existingParcour.getPaniers().forEach(panier -> panier.setParcour(null));
                existingParcour.getPaniers().clear();
            }
        }

        Parcour updated = parcourRepository.save(existingParcour);
        return parcourMapper.toDTO(updated);
    }
}

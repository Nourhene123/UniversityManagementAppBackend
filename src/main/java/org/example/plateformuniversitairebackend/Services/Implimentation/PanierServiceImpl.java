package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.PanierDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Mapper.PanierMapper;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IPanierService;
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



    @Override
    public List<PanierDto> getAllPaniers() {
        return panierRepository.findAll().stream()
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

        // Récupérer et assigner le Parcour
        if (panierDTO.getParcourId() != null) {
            Parcour parcour = parcourRepository.findById(panierDTO.getParcourId())
                    .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + panierDTO.getParcourId()));
            panier.setParcour(parcour);
        }

        // Récupérer et assigner les Matières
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
}

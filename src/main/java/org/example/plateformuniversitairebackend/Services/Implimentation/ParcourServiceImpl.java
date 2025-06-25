package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ParcourDTO;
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
    public List<ParcourDTO> getAllParcours() {
        return parcourRepository.findAll().stream()
                .map(parcourMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ParcourDTO getParcourById(Long id) {
        Parcour parcour = parcourRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parcour not found with id: " + id));
        return parcourMapper.toDTO(parcour);
    }

    @Override
    public ParcourDTO saveParcour(ParcourDTO dto) {
        Parcour parcour = parcourMapper.toEntity(dto);

        if (dto.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(dto.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Etudiant not found with id: " + dto.getEtudiantId()));
            parcour.setEtudiant(etudiant);
        }

        if (dto.getPanierIds() != null && !dto.getPanierIds().isEmpty()) {
            List<Panier> paniers = dto.getPanierIds().stream()
                    .map(id -> panierRepository.findById(id)
                            .orElseThrow(() -> new RuntimeException("Panier not found with id: " + id)))
                    .collect(Collectors.toList());
            parcour.setPaniers(paniers);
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
}

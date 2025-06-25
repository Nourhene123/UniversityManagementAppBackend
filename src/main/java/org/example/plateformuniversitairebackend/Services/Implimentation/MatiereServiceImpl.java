package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.MatiereDTO;
import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Mapper.MatiereMapper;
import org.example.plateformuniversitairebackend.Repository.EnseignantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IMatiereService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatiereServiceImpl implements IMatiereService {
    private final MatiereRepository matiereRepository;
    private final PanierRepository panierRepository;
    private final EnseignantRepository enseignantRepository;
    private final MatiereMapper matiereMapper;



    @Override
    public List<MatiereDTO> getAllMatieres() {
        return matiereRepository.findAll().stream()
                .map(matiereMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MatiereDTO getMatiereById(Long id) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + id));
        return matiereMapper.toDTO(matiere);
    }

    @Override
    public MatiereDTO saveMatiere(MatiereDTO dto) {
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
}

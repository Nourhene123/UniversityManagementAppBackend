package org.example.plateformuniversitairebackend.Services.Implimentation;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Mapper.MatiereMapper;
import org.example.plateformuniversitairebackend.Repository.EnseignantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IMatiereService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
    public List<MatiereDto> getAllMatieres() {
        return matiereRepository.findAll().stream()
                .map(matiereMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MatiereDto getMatiereById(Long id) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matiere not found with id: " + id));
        return matiereMapper.toDTO(matiere);
    }

    @Override
    public MatiereDto saveMatiere(MatiereDto dto) {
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

    @Override
    @Transactional
    public MatiereDto updateMatiere(Long id, MatiereDto dto) {
        Matiere matiere = matiereRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Matiere not found with id: " + id));

        if (dto.getPanierId() == null || dto.getEnseignantId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "panierId and enseignantId cannot be null");
        }

        matiere.setNom(dto.getNom());
        matiere.setVolumeHoraire(dto.getVolumeHoraire());
        matiere.setCoefficient(dto.getCoefficient());


        Panier panier = panierRepository.findById(dto.getPanierId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Panier not found with id: " + dto.getPanierId()));
        matiere.setPanier(panier);

        Enseignant enseignant = enseignantRepository.findById(dto.getEnseignantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant not found with id: " + dto.getEnseignantId()));
        matiere.setEnseignant(enseignant);


        Matiere updated = matiereRepository.save(matiere);
        return matiereMapper.toDTO(updated);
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
    public List<Parcour> getParcoursForEnseignant(String enseignantEmail) {
        Enseignant enseignant = enseignantRepository.findByEmail(enseignantEmail);
        if (enseignant == null) {
            throw new RuntimeException("Enseignant not found with email: " );
        }

        return matiereRepository.findByEnseignant(enseignant).stream()
                .map(m -> m.getPanier().getParcour())
                .distinct()
                .collect(Collectors.toList());
    }



}

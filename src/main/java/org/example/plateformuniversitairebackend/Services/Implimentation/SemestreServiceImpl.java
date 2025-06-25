package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.SemestreDTO;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Semestre;
import org.example.plateformuniversitairebackend.Mapper.SemestreMapper;
import org.example.plateformuniversitairebackend.Repository.PanierRepository;
import org.example.plateformuniversitairebackend.Repository.SemestreRepository;
import org.example.plateformuniversitairebackend.Services.Interface.ISemestreService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class SemestreServiceImpl implements ISemestreService {
    private final SemestreRepository semestreRepository;
    private final PanierRepository panierRepository;
    private final SemestreMapper semestreMapper;



    @Override
    public List<SemestreDTO> getAllSemestres() {
        return semestreRepository.findAll().stream()
                .map(semestreMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SemestreDTO getSemestreById(Long id) {
        Semestre semestre = semestreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Semestre not found with id: " + id));
        return semestreMapper.toDTO(semestre);
    }

    @Override
    public SemestreDTO saveSemestre(SemestreDTO dto) {
        Semestre semestre = semestreMapper.toEntity(dto);

        if (dto.getPanierIds() != null && !dto.getPanierIds().isEmpty()) {
            List<Panier> paniers = dto.getPanierIds().stream()
                    .map(id -> panierRepository.findById(id)
                            .orElseThrow(() -> new RuntimeException("Panier not found with id: " + id)))
                    .collect(Collectors.toList());
            semestre.setPaniers(paniers);
        }

        Semestre saved = semestreRepository.save(semestre);
        return semestreMapper.toDTO(saved);
    }

    @Override
    public void deleteSemestre(Long id) {
        if (!semestreRepository.existsById(id)) {
            throw new RuntimeException("Semestre not found with id: " + id);
        }
        semestreRepository.deleteById(id);
    }
}

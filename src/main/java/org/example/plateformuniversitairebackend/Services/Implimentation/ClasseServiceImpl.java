package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.Entity.Classe;
import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Mapper.ClasseMapper;
import org.example.plateformuniversitairebackend.Repository.ClasseRepository;
import org.example.plateformuniversitairebackend.Repository.EnseignantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IClasseService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClasseServiceImpl implements IClasseService{
    private final ClasseRepository classeRepository;
    private final ParcourRepository parcourRepository;
    private final MatiereRepository matiereRepository;
    private final EnseignantRepository enseignantRepository;

    @Override
    public ClasseDto createClasse(ClasseDto dto) {
        Parcour parcour = parcourRepository.findById(dto.getParcourId()).orElse(null);
        List<Matiere> matieres = matiereRepository.findAllById(dto.getMatiereIds());
        List<Enseignant> enseignants = enseignantRepository.findAllById(dto.getEnseignantIds());

        Classe classe = ClasseMapper.toEntity(dto, parcour, matieres, enseignants);
        return ClasseMapper.toDto(classeRepository.save(classe));
    }

    @Override
    public List<ClasseDto> getAllClasses() {
        return classeRepository.findAll()
                .stream()
                .map(ClasseMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClasseDto> getClassesByParcourId(Long parcourId) {
        return classeRepository.findByParcourId(parcourId)
                .stream()
                .map(ClasseMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public ClasseDto getClasseById(Long id) {
        return classeRepository.findById(id)
                .map(ClasseMapper::toDto)
                .orElse(null);
    }

    @Override
    public void deleteClasse(Long id) {
        classeRepository.deleteById(id);
    }
}


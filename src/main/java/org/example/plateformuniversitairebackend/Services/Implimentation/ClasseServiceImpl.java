package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Entity.Classe;
import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Mapper.ClasseMapper;
import org.example.plateformuniversitairebackend.Mapper.EtudiantMapper;
import org.example.plateformuniversitairebackend.Repository.ClasseRepository;
import org.example.plateformuniversitairebackend.Repository.EnseignantRepository;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IClasseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClasseServiceImpl implements IClasseService {
    private static final Logger logger = LoggerFactory.getLogger(ClasseServiceImpl.class);

    private final ClasseRepository classeRepository;
    private final ParcourRepository parcourRepository;
    private final MatiereRepository matiereRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final EtudiantMapper etudiantMapper;
    private final ClasseMapper classeMapper;

    @Override
    @Transactional
    public ClasseDto createClasse(ClasseDto dto) {
        logger.debug("Creating class with DTO: {}", dto);
        Parcour parcour = parcourRepository.findById(dto.getParcourId())
                .orElseThrow(() -> {
                    logger.error("Parcour not found with ID: {}", dto.getParcourId());
                    return new RuntimeException("Parcour not found with ID: " + dto.getParcourId());
                });

        List<Matiere> matieres = matiereRepository.findAllById(dto.getMatiereIds() != null ? dto.getMatiereIds() : List.of());

        List<Enseignant> enseignants = enseignantRepository.findAllById(dto.getEnseignantIds() != null ? dto.getEnseignantIds() : List.of());

        List<Etudiant> etudiants = etudiantRepository.findAllById(dto.getEtudiantIds() != null ? dto.getEtudiantIds() : List.of());

        // Create the Classe entity
        Classe classe = classeMapper.toEntity(dto, parcour, matieres, enseignants, etudiants);

        // Set the classe field in each Etudiant entity
        for (Etudiant etudiant : etudiants) {
            etudiant.setClasse(classe);
            etudiantRepository.save(etudiant); // Ensure classe_id is updated
        }

        // Save the Classe entity
        Classe savedClasse = classeRepository.save(classe);
        logger.info("Class created successfully with ID: {}", savedClasse.getId());
        return classeMapper.toDto(savedClasse);
    }

    /*@Override
    @Transactional
    public ClasseDto updateClasse(Long id, ClasseDto dto) {
        logger.debug("Updating class with ID: {} and DTO: {}", id, dto);
        Classe existingClasse = classeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", id);
                    return new RuntimeException("Classe not found with ID: " + id);
                });

        Parcour parcour = parcourRepository.findById(dto.getParcourId())
                .orElseThrow(() -> {
                    logger.error("Parcour not found with ID: {}", dto.getParcourId());
                    return new RuntimeException("Parcour not found with ID: " + dto.getParcourId());
                });

        List<Matiere> matieres = matiereRepository.findAllById(dto.getMatiereIds() != null ? dto.getMatiereIds() : List.of());

        List<Enseignant> enseignants = enseignantRepository.findAllById(dto.getEnseignantIds() != null ? dto.getEnseignantIds() : List.of());

        List<Etudiant> newEtudiants = etudiantRepository.findAllById(dto.getEtudiantIds() != null ? dto.getEtudiantIds() : List.of());

        // Clear existing classe references for students no longer assigned
        List<Etudiant> currentEtudiants = existingClasse.getEtudiants();
        if (currentEtudiants != null) {
            for (Etudiant etudiant : currentEtudiants) {
                if (!newEtudiants.contains(etudiant)) {
                    etudiant.setClasse(null);
                    etudiantRepository.save(etudiant);
                }
            }
        }

        // Update the Classe entity
        existingClasse.setNom(dto.getNom());
        existingClasse.setSection(dto.getSection());
        existingClasse.setParcour(parcour);
        existingClasse.setMatieres(matieres);
        existingClasse.setEnseignants(enseignants);
        existingClasse.setEtudiants(newEtudiants);

        // Set the classe field in each new Etudiant entity
        for (Etudiant etudiant : newEtudiants) {
            etudiant.setClasse(existingClasse);
            etudiantRepository.save(etudiant);
        }

        // Save the updated Classe entity
        Classe updatedClasse = classeRepository.save(existingClasse);
        logger.info("Class updated successfully with ID: {}", updatedClasse.getId());
        return classeMapper.toDto(updatedClasse);
    }*/

    @Override
    public List<ClasseDto> getAllClasses() {
        logger.debug("Fetching all classes");
        List<ClasseDto> classes = classeRepository.findAll()
                .stream()
                .map(classeMapper::toDto)
                .collect(Collectors.toList());
        logger.info("Fetched {} classes", classes.size());
        return classes;
    }

    @Override
    public List<ClasseDto> getClassesByParcourId(Long parcourId) {
        logger.debug("Fetching classes for parcour ID: {}", parcourId);
        List<ClasseDto> classes = classeRepository.findByParcourId(parcourId)
                .stream()
                .map(classeMapper::toDto)
                .collect(Collectors.toList());
        logger.info("Fetched {} classes for parcour ID: {}", classes.size(), parcourId);
        return classes;
    }

    @Override
    public ClasseDto getClasseById(Long id) {
        logger.debug("Fetching class with ID: {}", id);
        ClasseDto classeDto = classeRepository.findById(id)
                .map(classeMapper::toDto)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", id);
                    return new RuntimeException("Classe not found with ID: " + id);
                });
        logger.info("Fetched class with ID: {}", id);
        return classeDto;
    }

    @Override
    public void deleteClasse(Long id) {
        logger.debug("Deleting class with ID: {}", id);
        Classe classe = classeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", id);
                    return new RuntimeException("Classe not found with ID: " + id);
                });

        // Clear classe references for all associated students
        List<Etudiant> etudiants = classe.getEtudiants();
        if (etudiants != null) {
            for (Etudiant etudiant : etudiants) {
                etudiant.setClasse(null);
                etudiantRepository.save(etudiant);
            }
        }

        classeRepository.deleteById(id);
        logger.info("Class deleted successfully with ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EtudiantDto> getEtudiantsByClasseId(Long classeId) {
        logger.debug("Fetching students for class ID: {}", classeId);
        Classe classe = classeRepository.findById(classeId)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", classeId);
                    return new RuntimeException("Classe not found with ID: " + classeId);
                });

        List<Etudiant> etudiants = classe.getEtudiants();
        if (etudiants == null || etudiants.isEmpty()) {
            logger.info("No students assigned to class ID: {}", classeId);
            return List.of();
        }

        List<EtudiantDto> etudiantDtos = etudiants.stream()
                .map(etudiantMapper::toDTO)
                .collect(Collectors.toList());
        logger.info("Fetched {} students for class ID: {}", etudiantDtos.size(), classeId);
        return etudiantDtos;
    }
    @Override
    @Transactional(readOnly = true)
    public List<ClasseDto> getClassesByEnseignantId(Long enseignantId) {
        logger.debug("Fetching classes for enseignant ID: {}", enseignantId);

        // Verify if the enseignant exists
        enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> {
                    logger.error("Enseignant not found with ID: {}", enseignantId);
                    return new RuntimeException("Enseignant not found with ID: " + enseignantId);
                });

        // Fetch classes where enseignantId is in the enseignants list
        List<Classe> classes = classeRepository.findByEnseignantsId(enseignantId);

        if (classes.isEmpty()) {
            logger.info("No classes found for enseignant ID: {}", enseignantId);
            return List.of();
        }

        // Convert to DTOs
        List<ClasseDto> classeDtos = classes.stream()
                .map(classeMapper::toDto)
                .collect(Collectors.toList());

        logger.info("Fetched {} classes for enseignant ID: {}", classeDtos.size(), enseignantId);
        return classeDtos;
    }
}
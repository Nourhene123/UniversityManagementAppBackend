package org.example.plateformuniversitairebackend.Services.Implimentation;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.DTO.ClasseWithMatieresDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Mapper.ClasseMapper;
import org.example.plateformuniversitairebackend.Mapper.EtudiantMapper;
import org.example.plateformuniversitairebackend.Mapper.MatiereMapper;
import org.example.plateformuniversitairebackend.Repository.ClasseRepository;
import org.example.plateformuniversitairebackend.Repository.EnseignantRepository;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.example.plateformuniversitairebackend.Repository.MatiereRepository;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.example.plateformuniversitairebackend.Services.Interface.IClasseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClasseServiceImpl implements IClasseService {
    private static final Logger logger = LoggerFactory.getLogger(ClasseServiceImpl.class);

    private final ClasseRepository classeRepository;
    private final ParcourRepository parcourRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final MatiereRepository matiereRepository;

    private final ClasseMapper classeMapper;
    private final EtudiantMapper etudiantMapper;
    private final MatiereMapper matiereMapper;

    @Override
    @Transactional
    public ClasseDto createClasse(ClasseDto dto) {
        logger.debug("Creating class with DTO: {}", dto);

        // Validate and fetch the Parcour entity by parcourId
        Parcour parcour = parcourRepository.findById(dto.getParcourId())
                .orElseThrow(() -> {
                    logger.error("Parcour not found with ID: {}", dto.getParcourId());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcour not found with ID: " + dto.getParcourId());
                });

        // Map the DTO to a Classe entity using the mapper
        Classe classe = classeMapper.toEntity(dto, parcour);

        // Save the Classe entity to the database
        Classe savedClasse = classeRepository.save(classe);
        logger.info("Class created successfully with ID: {}", savedClasse.getId());

        // Assign students to the class if etudiantIds are provided
        if (dto.getEtudiantIds() != null && !dto.getEtudiantIds().isEmpty()) {
            assignStudentsToClasse(savedClasse.getId(), dto.getEtudiantIds());
        }

        // Map the saved entity back to a DTO and return
        return classeMapper.toDto(savedClasse);
    }

    @Override
    @Transactional
    public ClasseDto updateClasse(Long id, ClasseDto dto) {
        // Log the update attempt
        logger.debug("Updating class with ID: {} and DTO: {}", id, dto);

        // Fetch the existing Classe entity
        Classe existingClasse = classeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", id);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Classe not found with ID: " + id);
                });

        // Validate and fetch the Parcour entity
        Parcour parcour = parcourRepository.findById(dto.getParcourId())
                .orElseThrow(() -> {
                    logger.error("Parcour not found with ID: {}", dto.getParcourId());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcour not found with ID: " + dto.getParcourId());
                });

        // Update the Classe entity fields
        existingClasse.setNom(dto.getNom());
        existingClasse.setSection(dto.getSection());
        existingClasse.setParcour(parcour);

        // Save the updated Classe entity
        Classe updatedClasse = classeRepository.save(existingClasse);
        logger.info("Class updated successfully with ID: {}", updatedClasse.getId());

        // Map the updated entity to DTO and return
        return classeMapper.toDto(updatedClasse);
    }

    @Override
    public List<ClasseDto> getAllClasses() {
        // Log the start of fetching all classes
        logger.debug("Fetching all classes");

        // Retrieve all Classe entities and map to DTOs
        List<ClasseDto> classes = classeRepository.findAll()
                .stream()
                .map(classeMapper::toDto)
                .collect(Collectors.toList());

        // Log the number of classes fetched
        logger.info("Fetched {} classes", classes.size());
        return classes;
    }

    @Override
    public List<ClasseDto> getClassesByParcourId(Long parcourId) {
        // Log the start of fetching classes for the given parcourId
        logger.debug("Fetching classes for parcour ID: {}", parcourId);

        // Validate that the Parcour exists
        Parcour parcour = parcourRepository.findById(parcourId)
                .orElseThrow(() -> {
                    logger.error("Parcour not found with ID: {}", parcourId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcour not found with ID: " + parcourId);
                });

        // Fetch all Classe entities associated with the given parcourId
        List<Classe> classes = classeRepository.findByParcourId(parcourId);

        // If no classes are found, log and return an empty list
        if (classes.isEmpty()) {
            logger.info("No classes found for parcour ID: {}", parcourId);
            return List.of();
        }

        // Map the Classe entities to ClasseDto objects
        List<ClasseDto> classeDtos = classes.stream()
                .map(classeMapper::toDto)
                .collect(Collectors.toList());

        // Log the number of classes fetched
        logger.info("Fetched {} classes for parcour ID: {}", classeDtos.size(), parcourId);
        return classeDtos;
    }

    @Override
    public ClasseDto getClasseById(Long id) {
        // Log the start of fetching a class by ID
        logger.debug("Fetching class with ID: {}", id);

        // Fetch the Classe entity by ID and map to DTO
        ClasseDto classeDto = classeRepository.findById(id)
                .map(classeMapper::toDto)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", id);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Classe not found with ID: " + id);
                });

        // Log the successful fetch
        logger.info("Fetched class with ID: {}", id);
        return classeDto;
    }

    @Override
    public void deleteClasse(Long id) {
        // Log the start of deleting a class
        logger.debug("Deleting class with ID: {}", id);

        // Verify the Classe exists
        Classe classe = classeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", id);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Classe not found with ID: " + id);
                });

        // Delete the Classe entity
        classeRepository.deleteById(id);
        logger.info("Class deleted successfully with ID: {}", id);
    }
    @Override
    @Transactional(readOnly = true)
    public List<EtudiantDto> getEtudiantsByClasseId(Long classeId) {
        // Log the start of fetching students for the given classeId
        logger.debug("Fetching students for class ID: {}", classeId);

        // Fetch the Classe entity by ID
        Classe classe = classeRepository.findById(classeId)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", classeId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Classe not found with ID: " + classeId);
                });

        // Fetch all Etudiant entities associated with the Classe
        // Uses the classe_id foreign key in the Etudiant entity
        List<Etudiant> etudiants = etudiantRepository.findByClasseId(classeId);

        // If no students are found, log and return an empty list
        if (etudiants.isEmpty()) {
            logger.info("No students assigned to class ID: {}", classeId);
            return List.of();
        }

        // Map the Etudiant entities to EtudiantDto objects for response
        List<EtudiantDto> etudiantDtos = etudiants.stream()
                .map(etudiantMapper::toDTO)
                .collect(Collectors.toList());

        // Log the number of students fetched
        logger.info("Fetched {} students for class ID: {}", etudiantDtos.size(), classeId);
        return etudiantDtos;
    }
    @Override
    @Transactional
    public void assignStudentsToClasse(Long classeId, List<Long> etudiantIds) {
        logger.debug("Assigning students with IDs {} to class ID: {}", etudiantIds, classeId);

        // Fetch the Classe entity
        Classe classe = classeRepository.findById(classeId)
                .orElseThrow(() -> {
                    logger.error("Classe not found with ID: {}", classeId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Classe not found with ID: " + classeId);
                });

        // Get the Parcour associated with the Classe
        Parcour classeParcour = classe.getParcour();
        if (classeParcour == null) {
            logger.error("Classe with ID: {} has no associated Parcour", classeId);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Classe has no associated Parcour");
        }

        // Fetch all students by their IDs
        List<Etudiant> etudiants = etudiantRepository.findAllById(etudiantIds);
        if (etudiants.size() != etudiantIds.size()) {
            logger.error("Some students not found for IDs: {}", etudiantIds);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more students not found");
        }

        // Validate that all students belong to the same Parcour as the Classe
        for (Etudiant etudiant : etudiants) {
            Parcour etudiantParcour = etudiant.getParcour();
            if (etudiantParcour == null || !etudiantParcour.getId().equals(classeParcour.getId())) {
                logger.error("Student with ID: {} does not belong to Parcour ID: {}", etudiant.getId(), classeParcour.getId());
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student with ID: " + etudiant.getId() + " does not belong to the same Parcour as the Classe");
            }
        }

        // Assign students to the Classe
        for (Etudiant etudiant : etudiants) {
            etudiant.setClasse(classe);
        }

        // Save the updated students
        etudiantRepository.saveAll(etudiants);
        logger.info("Successfully assigned {} students to class ID: {}", etudiants.size(), classeId);
    }

    @Override
    public List<ClasseWithMatieresDto> getClassesByEnseignantId(Long enseignantId) {
        logger.info("=== START getClassesByEnseignantId for enseignant ID: {} ===", enseignantId);

// Step 1: Validate input
if (enseignantId == null || enseignantId <= 0) {
    logger.error("Invalid enseignant ID: {}", enseignantId);
    throw new IllegalArgumentException("Enseignant ID must be a positive non-null value");
}

// Step 2: Fetch the Enseignant entity
Enseignant enseignant = enseignantRepository.findById(enseignantId)
        .orElseThrow(() -> {
            logger.error("Enseignant not found with ID: {}", enseignantId);
            return new ResponseStatusException(HttpStatus.NOT_FOUND, "Enseignant not found with ID: " + enseignantId);
        });
logger.info("Found enseignant: {} {}", enseignant.getNom(), enseignant.getPrenom());

// Step 3: Fetch all Matiere entities assigned to the enseignant
List<Matiere> matieres = matiereRepository.findByEnseignant(enseignant);
logger.info("Found {} matieres for enseignant ID: {}", matieres.size(), enseignantId);
if (matieres.isEmpty()) {
    logger.warn("No matieres found for enseignant ID: {} - returning empty list", enseignantId);
    return Collections.emptyList();
}
        
// Log each matiere
for (Matiere m : matieres) {
    logger.info("  Matiere: ID={}, Nom={}, EnseignantID={}", m.getId(), m.getNom(), 
        m.getEnseignant() != null ? m.getEnseignant().getId() : "null");
}

// Step 4: Find all Parcours that contain these matieres through their paniers
Set<Parcour> parcoursSet = new HashSet<>();
for (Matiere matiere : matieres) {
    List<Parcour> parcoursForMatiere = parcourRepository.findByPaniersMatieres(matiere);
    logger.info("For matiere ID={}, found {} parcours", matiere.getId(), parcoursForMatiere.size());
    for (Parcour p : parcoursForMatiere) {
        logger.info("  Parcour: ID={}, Nom={}", p.getId(), p.getNom());
    }
    parcoursSet.addAll(parcoursForMatiere);
}
        
logger.info("Total unique parcours found: {}", parcoursSet.size());
if (parcoursSet.isEmpty()) {
    logger.warn("No parcours found for enseignant's matieres with ID: {} - returning empty list", enseignantId);
    return Collections.emptyList();
}

// DEBUG: Log all classes in database to see what's available
List<Classe> allClasses = classeRepository.findAll();
logger.info("DEBUG: Total classes in database: {}", allClasses.size());
for (Classe c : allClasses) {
    logger.info("  Class ID={}, Nom={}, Section={}, ParcourID={}", 
        c.getId(), c.getNom(), c.getSection(), 
        c.getParcour() != null ? c.getParcour().getId() : "NULL");
}

// Step 5: Find all Classes associated with these Parcours
Set<Classe> classesSet = new HashSet<>();
for (Parcour parcour : parcoursSet) {
    logger.info("Searching classes for parcour ID={}, Nom={}", parcour.getId(), parcour.getNom());
    List<Classe> classesForParcour = classeRepository.findByParcourId(parcour.getId());
    logger.info("  Found {} classes for parcour ID={}", classesForParcour.size(), parcour.getId());
    for (Classe c : classesForParcour) {
        logger.info("    Class: ID={}, Nom={}, Section={}, ParcourID={}", 
            c.getId(), c.getNom(), c.getSection(), 
            c.getParcour() != null ? c.getParcour().getId() : "null");
    }
    classesSet.addAll(classesForParcour);
}
        
logger.info("Total unique classes found: {}", classesSet.size());
if (classesSet.isEmpty()) {
    logger.warn("No classes found for parcours associated with enseignant ID: {} - returning empty list", enseignantId);
    return Collections.emptyList();
}

// Step 6: Map to DTOs
logger.info("Mapping {} classes to DTOs", classesSet.size());
List<ClasseWithMatieresDto> classeDtos = classesSet.stream()
        .map(classe -> {
            ClasseWithMatieresDto dto = new ClasseWithMatieresDto();
            ClasseDto classeDto = classeMapper.toDto(classe);
            dto.setId(classeDto.getId());
            dto.setNom(classeDto.getNom());
            dto.setSection(classeDto.getSection());
            dto.setParcourId(classeDto.getParcourId());

            // Fetch students for this class
            List<Etudiant> etudiants = etudiantRepository.findByClasseId(classe.getId());
            dto.setEtudiantIds(etudiants.stream()
                    .map(Etudiant::getId)
                    .collect(Collectors.toList()));

            // Fetch matieres for this class's parcour taught by the enseignant
            List<Matiere> classMatieres = new ArrayList<>();
            if (classe.getParcour() != null && classe.getParcour().getPaniers() != null) {
                for (Panier panier : classe.getParcour().getPaniers()) {
                    if (panier.getMatieres() != null) {
                        for (Matiere matiere : panier.getMatieres()) {
                            if (matiere.getEnseignant() != null && 
                                matiere.getEnseignant().getId().equals(enseignantId)) {
                                classMatieres.add(matiere);
                            }
                        }
                    }
                }
            }

            dto.setMatieres(classMatieres.stream()
                    .distinct()
                    .map(matiereMapper::toDTO)
                    .collect(Collectors.toList()));

            return dto;
        })
        .collect(Collectors.toList());

logger.info("=== END getClassesByEnseignantId - Returning {} classes for enseignant ID: {} ===", 
    classeDtos.size(), enseignantId);
return classeDtos;
}}
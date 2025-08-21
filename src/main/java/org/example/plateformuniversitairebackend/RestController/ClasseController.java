package org.example.plateformuniversitairebackend.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.DTO.ClasseWithMatieresDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Services.Interface.IClasseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/classes")

@CrossOrigin("*")
@RequiredArgsConstructor
public class ClasseController {

    private final IClasseService classeService;
    private static final Logger logger = LoggerFactory.getLogger(ClasseController.class);

    @PostMapping
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<ClasseDto> createClasse(@Valid @RequestBody ClasseDto dto) {
        try {
            ClasseDto createdClasse = classeService.createClasse(dto);
            return ResponseEntity.ok(createdClasse);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }
    @GetMapping("/enseignant/{enseignantId}")
    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur')")
    public ResponseEntity<List<ClasseWithMatieresDto>> getClassesByEnseignantId(
            @PathVariable @Min(value = 1, message = "Enseignant ID must be a positive number") Long enseignantId) {
        logger.debug("Received request to fetch classes for enseignant ID: {}", enseignantId);

        try {
            List<ClasseWithMatieresDto> classes = classeService.getClassesByEnseignantId(enseignantId);
            if (classes.isEmpty()) {
                logger.info("No classes found for enseignant ID: {}", enseignantId);
                return ResponseEntity.ok().body(classes); // Return 200 OK with empty list
            }
            logger.info("Returning {} classes for enseignant ID: {}", classes.size(), enseignantId);
            return ResponseEntity.ok().body(classes);
        } catch (ResponseStatusException e) {
            logger.error("Error fetching classes for enseignant ID: {}", enseignantId, e);
            throw e; // Let Spring handle the ResponseStatusException (e.g., 404 for not found)
        } catch (Exception e) {
            logger.error("Unexpected error while fetching classes for enseignant ID: {}", enseignantId, e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", e);
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<ClasseDto> updateClasse(@PathVariable Long id, @Valid @RequestBody ClasseDto dto) {
        try {
            ClasseDto updatedClasse = classeService.updateClasse(id, dto);
            return ResponseEntity.ok(updatedClasse);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<List<ClasseDto>> getAll() {
        List<ClasseDto> classes = classeService.getAllClasses();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/parcour/{parcourId}")

    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur')")
    public ResponseEntity<List<ClasseDto>> getByParcour(@PathVariable Long parcourId) {
        try {
            List<ClasseDto> classes = classeService.getClassesByParcourId(parcourId);
            return ResponseEntity.ok(classes);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<ClasseDto> getById(@PathVariable Long id) {
        try {
            ClasseDto classe = classeService.getClasseById(id);
            return ResponseEntity.ok(classe);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            classeService.deleteClasse(id);
            return ResponseEntity.noContent().build();
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        }
    }

    @GetMapping("/{id}/etudiants")
    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur')")
    public ResponseEntity<List<EtudiantDto>> getEtudiantsByClasseId(@PathVariable Long id) {
        try {
            List<EtudiantDto> etudiants = classeService.getEtudiantsByClasseId(id);
            return ResponseEntity.ok(etudiants);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }
    @PostMapping("/{id}/etudiants")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Void> assignStudentsToClasse(@PathVariable Long id, @RequestBody List<Long> etudiantIds) {
        try {
            classeService.assignStudentsToClasse(id, etudiantIds);
            return ResponseEntity.ok().build();
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).build();
        }
    }
}
package org.example.plateformuniversitairebackend.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Services.Interface.IClasseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClasseController {

    private final IClasseService classeService;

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
    @PreAuthorize("hasRole('Administrateur')")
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
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<List<EtudiantDto>> getEtudiantsByClasseId(@PathVariable Long id) {
        try {
            List<EtudiantDto> etudiants = classeService.getEtudiantsByClasseId(id);
            return ResponseEntity.ok(etudiants);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(null);
        }
    }
}
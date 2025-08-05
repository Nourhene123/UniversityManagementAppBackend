package org.example.plateformuniversitairebackend.RestController;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Services.Interface.IClasseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClasseController {

    private final IClasseService classeService;

    @PostMapping
    public ResponseEntity<ClasseDto> createClasse(@RequestBody ClasseDto dto) {
        try {
            return ResponseEntity.ok(classeService.createClasse(dto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClasseDto> updateClasse(@PathVariable Long id, @RequestBody ClasseDto dto) {
        try {
            dto.setId(id);
            return ResponseEntity.ok(classeService.createClasse(dto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping
    public ResponseEntity<List<ClasseDto>> getAll() {
        return ResponseEntity.ok(classeService.getAllClasses());
    }

    @GetMapping("/parcour/{parcourId}")
    public ResponseEntity<List<ClasseDto>> getByParcour(@PathVariable Long parcourId) {
        return ResponseEntity.ok(classeService.getClassesByParcourId(parcourId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClasseDto> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(classeService.getClasseById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            classeService.deleteClasse(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/{id}/etudiants")
    public ResponseEntity<List<EtudiantDto>> getEtudiantsByClasseId(@PathVariable Long id) {
        return ResponseEntity.ok(classeService.getEtudiantsByClasseId(id));
    }

    @GetMapping("/enseignant/{enseignantId}")

    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur')")
    public ResponseEntity<List<ClasseDto>> getClassesByEnseignantId(@PathVariable Long enseignantId) {
        List<ClasseDto> classes = classeService.getClassesByEnseignantId(enseignantId);
        return ResponseEntity.ok(classes);
    }

}
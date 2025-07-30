package org.example.plateformuniversitairebackend.RestController;


import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.ClasseDto;
import org.example.plateformuniversitairebackend.Services.Interface.IClasseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClasseController {

    private final IClasseService classeService;

    @PostMapping
    public ResponseEntity<ClasseDto> createClasse(@RequestBody ClasseDto dto) {
        return ResponseEntity.ok(classeService.createClasse(dto));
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
        return ResponseEntity.ok(classeService.getClasseById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        classeService.deleteClasse(id);
        return ResponseEntity.noContent().build();
    }
}
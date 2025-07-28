package org.example.plateformuniversitairebackend.RestController;


import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.TypeNoteCoefficientDto;
import org.example.plateformuniversitairebackend.Services.Interface.ITypeNoteCoefficientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/type-note-coefficients")
@CrossOrigin("*")
@RequiredArgsConstructor
public class TypeNoteCoefficientController {
    private final ITypeNoteCoefficientService coefficientService;

    @GetMapping("/matiere/{matiereId}")
    public ResponseEntity<List<TypeNoteCoefficientDto>> getCoefficientsByMatiere(@PathVariable Long matiereId) {
        return ResponseEntity.ok(coefficientService.getCoefficientsByMatiere(matiereId));
    }

    @PostMapping
    public ResponseEntity<TypeNoteCoefficientDto> createCoefficient(@RequestBody TypeNoteCoefficientDto dto) {
        return ResponseEntity.status(201).body(coefficientService.saveCoefficient(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TypeNoteCoefficientDto> updateCoefficient(@PathVariable Long id, @RequestBody TypeNoteCoefficientDto dto) {
        return ResponseEntity.ok(coefficientService.updateCoefficient(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoefficient(@PathVariable Long id) {
        coefficientService.deleteCoefficient(id);
        return ResponseEntity.noContent().build();
    }
}

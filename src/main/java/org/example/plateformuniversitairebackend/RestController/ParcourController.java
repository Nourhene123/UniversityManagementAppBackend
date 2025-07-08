package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Services.Interface.IParcourService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parcours")
public class ParcourController {

    private final IParcourService parcourService;

    public ParcourController(IParcourService parcourService) {
        this.parcourService = parcourService;
    }

    @GetMapping
    public ResponseEntity<List<ParcourDto>> getAllParcours() {
        return ResponseEntity.ok(parcourService.getAllParcours());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParcourDto> getParcourById(@PathVariable Long id) {
        return ResponseEntity.ok(parcourService.getParcourById(id));
    }

    @PostMapping
    public ResponseEntity<ParcourDto> createParcour(@RequestBody ParcourDto dto) {
        ParcourDto saved = parcourService.saveParcour(dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParcour(@PathVariable Long id) {
        parcourService.deleteParcour(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<ParcourDto> updateParcour(@PathVariable Long id, @RequestBody ParcourDto dto) {
        ParcourDto updated = parcourService.updateParcour(id, dto);
        return ResponseEntity.ok(updated);
    }

}
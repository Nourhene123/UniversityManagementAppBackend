package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.ParcourDTO;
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
    public ResponseEntity<List<ParcourDTO>> getAllParcours() {
        return ResponseEntity.ok(parcourService.getAllParcours());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParcourDTO> getParcourById(@PathVariable Long id) {
        return ResponseEntity.ok(parcourService.getParcourById(id));
    }

    @PostMapping
    public ResponseEntity<ParcourDTO> createParcour(@RequestBody ParcourDTO dto) {
        ParcourDTO saved = parcourService.saveParcour(dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParcour(@PathVariable Long id) {
        parcourService.deleteParcour(id);
        return ResponseEntity.noContent().build();
    }
}
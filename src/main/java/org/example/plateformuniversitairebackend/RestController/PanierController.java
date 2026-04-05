package org.example.plateformuniversitairebackend.RestController;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.PanierDto;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Repository.SemestreRepository;
import org.example.plateformuniversitairebackend.Services.Implimentation.PanierServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/paniers")
@CrossOrigin("*")

@RequiredArgsConstructor
public class PanierController {


    private  final PanierServiceImpl panierService;

    private final SemestreRepository semestreRepository;

    @GetMapping
    public ResponseEntity<List<PanierDto>> getAllPaniers() {
        List<PanierDto> paniers = panierService.getAllPaniers();
        return new ResponseEntity<>(paniers, HttpStatus.OK);
    }
    @GetMapping("/teacher")
    public ResponseEntity<List<PanierDto>> getPaniersByTeacher() {
        return ResponseEntity.ok(panierService.getPaniersByTeacher());
    }

    @GetMapping("/{id}")

    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur','Etudiant')")
    public ResponseEntity<PanierDto> getPanierById(@PathVariable Long id) {
        PanierDto panier = panierService.getPanierById(id);
        return new ResponseEntity<>(panier, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<PanierDto> createPanier(@RequestBody PanierDto panierDTO) {
        PanierDto savedPanier = panierService.savePanier(panierDTO);
        return new ResponseEntity<>(savedPanier, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePanier(@PathVariable Long id) {
        panierService.deletePanier(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<PanierDto> updatePanier(@PathVariable Long id, @RequestBody PanierDto panierDTO) {
        PanierDto updatedPanier = panierService.updatePanier(id, panierDTO);
        return ResponseEntity.ok(updatedPanier);
    }
    @GetMapping("/semestre")
    @PreAuthorize("hasRole('Administrateur') or hasRole('Enseignant')")
    public ResponseEntity<List<Panier>> getPaniersBySemestre(@RequestParam("semestreId") Long semestreId) {
        List<Panier> paniers = panierService.getPaniersBySemestre(semestreId);
        return ResponseEntity.ok(paniers);
    }
}

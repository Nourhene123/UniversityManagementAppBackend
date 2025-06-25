package org.example.plateformuniversitairebackend.RestController;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.PanierDTO;
import org.example.plateformuniversitairebackend.Services.Implimentation.PanierServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/paniers")
@CrossOrigin("*")

@RequiredArgsConstructor
public class PanierController {


    private  final PanierServiceImpl panierService;

    @GetMapping
    public ResponseEntity<List<PanierDTO>> getAllPaniers() {
        List<PanierDTO> paniers = panierService.getAllPaniers();
        return new ResponseEntity<>(paniers, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PanierDTO> getPanierById(@PathVariable Long id) {
        PanierDTO panier = panierService.getPanierById(id);
        return new ResponseEntity<>(panier, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<PanierDTO> createPanier(@RequestBody PanierDTO panierDTO) {
        PanierDTO savedPanier = panierService.savePanier(panierDTO);
        return new ResponseEntity<>(savedPanier, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePanier(@PathVariable Long id) {
        panierService.deletePanier(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

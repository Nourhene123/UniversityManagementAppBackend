package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.AssignationResultDto;
import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.DTO.ParcourWithStudentsDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Services.Interface.IParcourService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur','Etudiant')")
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
    @PostMapping("/{parcourId}/assign-etudiants")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Map<String, List<Etudiant>>> assignManyEtudiantsToParcour(
            @PathVariable Long parcourId,
            @RequestBody List<Long> etudiantIds) {

        Map<String, List<Etudiant>> result = parcourService.assignManyEtudiantsToParcour(etudiantIds, parcourId);
        return ResponseEntity.ok(result);
    }


    @GetMapping("/count/by-parcour")
    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur')")
    public ResponseEntity<List<ParcourWithStudentsDto>> getStudentListByParcour() {
        return ResponseEntity.ok(parcourService.getStudentListByParcour());
    }
    @GetMapping("/etudiant/{etudiantId}")
    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur', 'Etudiant')")
    public ResponseEntity<List<ParcourDto>> getParcoursByEtudiantId(@PathVariable Long etudiantId) {
        List<ParcourDto> parcours = parcourService.getParcoursByEtudiantId(etudiantId);
        return new ResponseEntity<>(parcours, HttpStatus.OK);
    }

    @DeleteMapping("/{parcourId}/etudiant/{etudiantId}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<Void> removeEtudiantFromParcour(@PathVariable Long parcourId, @PathVariable Long etudiantId) {
        parcourService.removeEtudiantFromParcour(parcourId, etudiantId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/etudiants")
    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur','Etudiant')")

    public ResponseEntity<List<EtudiantDto>> getEtudiantsByParcourId(@PathVariable Long id) {
        List<EtudiantDto> etudiants = parcourService.getEtudiantsByParcourId(id);
        return new ResponseEntity<>(etudiants, HttpStatus.OK);
    }


    @GetMapping("/matiere/{matiereId}")
    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur')")

    public ResponseEntity<List<ParcourDto>> getParcoursByMatiereId(@PathVariable Long matiereId) {
        List<ParcourDto> parcours = parcourService.getParcoursByMatiereId(matiereId);
        return new ResponseEntity<>(parcours, HttpStatus.OK);
    }




}
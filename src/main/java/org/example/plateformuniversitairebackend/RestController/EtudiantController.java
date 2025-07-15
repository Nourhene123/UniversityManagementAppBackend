package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.EtudiantDto;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Mapper.EtudiantMapper;
import org.example.plateformuniversitairebackend.Services.Implimentation.EtudiantServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/etudiants")
@CrossOrigin("*")
public class EtudiantController {

    @Autowired
    private EtudiantServiceImpl etudiantService;
    @Autowired
    private EtudiantMapper etudiantMapper;

    @GetMapping("/parcours/{id}")
    public ResponseEntity<List<EtudiantDto>> getEtudiantsByParcour(@PathVariable Long id) {
        List<Etudiant> etudiants = etudiantService.getEtudiantsByParcourId(id);
        return ResponseEntity.ok(
                etudiants.stream().map(etudiantMapper::toDTO).collect(Collectors.toList())
        );
    }



}

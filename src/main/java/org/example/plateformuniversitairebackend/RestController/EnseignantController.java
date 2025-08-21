package org.example.plateformuniversitairebackend.RestController;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.DTO.ParcourDto;
import org.example.plateformuniversitairebackend.Services.Interface.IMatiereService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/enseignants")
@CrossOrigin("*")
@RequiredArgsConstructor
public class EnseignantController {

    private final IMatiereService matiereService;

    @GetMapping("/enseignant/matieres")
    public ResponseEntity<List<MatiereDto>> getMatieresForCurrentEnseignant() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        List<MatiereDto> matieres = matiereService.getMatieresForEnseignant(email);
        return ResponseEntity.ok(matieres);
    }

    @GetMapping("/parcours")
    public ResponseEntity<List<ParcourDto>> getParcoursForCurrentEnseignant() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        List<ParcourDto> parcours = matiereService.getParcoursForEnseignant(email);
        return ResponseEntity.ok(parcours);
    }
}
package org.example.plateformuniversitairebackend.RestController;

import lombok.RequiredArgsConstructor;
import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Services.Interface.IMatiereService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/enseignants")
@CrossOrigin("*")
@RequiredArgsConstructor
public class EnseignantController {

    private final IMatiereService matiereService;

    @GetMapping("/matieres")
    public ResponseEntity<List<MatiereDto>> getMatieresForCurrentEnseignant() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        List<Matiere> matieres = matiereService.getMatieresForEnseignant(email);
        List<MatiereDto> result = matieres.stream().map(m -> {
            MatiereDto dto = new MatiereDto();
            dto.setId(m.getId());
            dto.setNom(m.getNom());
            dto.setCoefficient(m.getCoefficient());
            dto.setVolumeHoraire(m.getVolumeHoraire());
            dto.setPanierId(m.getPanier().getId());
            dto.setEnseignantId(m.getEnseignant().getId());
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/parcours")
    public ResponseEntity<List<Parcour>> getParcoursForCurrentEnseignant() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(matiereService.getParcoursForEnseignant(email));
    }
}

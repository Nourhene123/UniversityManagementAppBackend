package org.example.plateformuniversitairebackend.RestController;
import org.example.plateformuniversitairebackend.DTO.MatiereAverageDto;
import org.example.plateformuniversitairebackend.DTO.MatiereDto;
import org.example.plateformuniversitairebackend.Services.Interface.IMatiereService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/matieres")

@CrossOrigin("*")
public class MatiereController {

    private final IMatiereService matiereService;

    public MatiereController(IMatiereService matiereService) {
        this.matiereService = matiereService;
    }

    @GetMapping
    public ResponseEntity<List<MatiereDto>> getAllMatieres() {
        return ResponseEntity.ok(matiereService.getAllMatieres());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur','Etudiant')")
    public ResponseEntity<MatiereDto> getMatiereById(@PathVariable Long id) {
        return ResponseEntity.ok(matiereService.getMatiereById(id));
    }
    @GetMapping("/averages/{matiereId}")

    @PreAuthorize("hasAnyRole('Enseignant', 'Administrateur','Etudiant')")

    public ResponseEntity<List<MatiereAverageDto>> getMatiereAverages(@PathVariable Long matiereId) {
        List<MatiereAverageDto> averages = matiereService.getMatiereAverages(matiereId);
        return ResponseEntity.ok(averages);
    }


    @PostMapping
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<MatiereDto> createMatiere(@RequestBody MatiereDto dto) {
        MatiereDto saved = matiereService.saveMatiere(dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMatiere(@PathVariable Long id) {
        matiereService.deleteMatiere(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Administrateur')")
    public ResponseEntity<MatiereDto> updateMatiere(@PathVariable Long id, @RequestBody MatiereDto matiereDto) {
        MatiereDto updatedMatiere = matiereService.updateMatiere(id, matiereDto);
        return ResponseEntity.ok(updatedMatiere);
    }
    @GetMapping("/enseignant/matieres")

    public ResponseEntity<?> getMatieresForCurrentEnseignant() {
        String email = getAuthenticatedUsername();
        return ResponseEntity.ok(matiereService.getMatieresForEnseignant(email));
    }

    public String getAuthenticatedUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

}

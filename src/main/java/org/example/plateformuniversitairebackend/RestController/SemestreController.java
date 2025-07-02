package org.example.plateformuniversitairebackend.RestController;

import org.example.plateformuniversitairebackend.DTO.SemestreDto;
import org.example.plateformuniversitairebackend.Services.Interface.ISemestreService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/semestres")
@CrossOrigin("*")
public class SemestreController {

    private final ISemestreService semesterService;

    public SemestreController(ISemestreService semestreService) {
        this.semesterService = semestreService;
    }

    @GetMapping
    public ResponseEntity<List<SemestreDto>> getAllSemestres() {
        return ResponseEntity.ok(semesterService.getAllSemestres());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SemestreDto> getSemestreById(@PathVariable Long id) {
        return ResponseEntity.ok(semesterService.getSemestreById(id));
    }

    @PostMapping
    public ResponseEntity<SemestreDto> createSemestre(@RequestBody SemestreDto dto) {
        SemestreDto saved = semesterService.saveSemestre(dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSemestre(@PathVariable Long id) {
        semesterService.deleteSemestre(id);
        return ResponseEntity.noContent().build();
    }
}
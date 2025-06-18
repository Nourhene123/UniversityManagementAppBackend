package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String semestre;
    private float coefficient;
    private float examen;
    private float devoir;
    private float travauxPratiques;
    private float moyenne;

    @ManyToOne
    @JoinColumn(name = "matiere_id")
    private Matiere matiere;


}

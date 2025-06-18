package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;
import org.example.plateformuniversitairebackend.Entity.Note;
import org.example.plateformuniversitairebackend.Entity.Panier;

import java.util.List;

@Entity
@Data
public class Matiere {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String code;
    private int volumeHoraire;
    private float coefficient;
    private String semestre;

    @ManyToOne
    @JoinColumn(name = "panier_id")
    private Panier panier;

    @OneToMany(mappedBy = "matiere")
    private List<Note> notes;

    @ManyToOne
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

}
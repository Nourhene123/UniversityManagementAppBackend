package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Panier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private float coefficientTotal;
    private String semestre;

    @OneToMany(mappedBy = "panier")
    private List<Matiere> matieres;

    @ManyToOne
    @JoinColumn(name = "parcours_id")
    private Parcour parcours;


    @ManyToOne
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

}

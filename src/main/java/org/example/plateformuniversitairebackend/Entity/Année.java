package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;
@Data
@Entity
public class Année {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    @OneToMany(mappedBy = "annee")
    private List<Parcour> parcours;
}

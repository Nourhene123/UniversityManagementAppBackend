package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Parcour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @ManyToOne
    @JoinColumn(name = "annee_id")
    private Année annee;

    @OneToMany(mappedBy = "parcours")
    private List<Panier> paniers;
}

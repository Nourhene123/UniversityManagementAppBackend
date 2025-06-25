package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
public class Inscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long etudiantId;
    private Long parcourId;
    @ManyToMany
    @JoinTable(
            name = "inscriptions_parcours",
            joinColumns = @JoinColumn(name = "inscriptions_id"),
            inverseJoinColumns = @JoinColumn(name = "parcour_id")
    )
    private List<Parcour> parcours;

    @ManyToMany
    @JoinTable(
            name = "inscriptions_etudiants",
            joinColumns = @JoinColumn(name = "inscriptions_id"),
            inverseJoinColumns = @JoinColumn(name = "etudiant_id")
    )
    private List<Etudiant> etudiants;
}

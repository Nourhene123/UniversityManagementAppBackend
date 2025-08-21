package org.example.plateformuniversitairebackend.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Parcour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String annee;
    private String libelle;

    @OneToMany
    @JoinColumn(name = "parcour_id")
    @JsonManagedReference
    private List<Panier> paniers = new ArrayList<>();

    @OneToMany(mappedBy = "parcour")
    @JsonManagedReference
    private List<Etudiant> etudiants = new ArrayList<>();
}
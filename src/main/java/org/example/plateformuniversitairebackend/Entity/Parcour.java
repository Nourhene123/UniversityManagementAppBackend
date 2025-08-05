package org.example.plateformuniversitairebackend.Entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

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

    @OneToMany(mappedBy = "parcour", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    private List<Panier> paniers;

    @OneToMany(mappedBy = "parcour", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Etudiant> etudiants = new ArrayList<>();



    @Override
    public String toString() {
        return "Parcour{id=" + id + ", nom='" + nom + "'}";
    }


}

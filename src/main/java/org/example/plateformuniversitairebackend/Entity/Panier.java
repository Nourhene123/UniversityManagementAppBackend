package org.example.plateformuniversitairebackend.Entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Panier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private float coefficientTotal;

    @ManyToOne
    @JoinColumn(name = "semestre_id")
    private Semestre semestre;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "panier_id")
    @JsonManagedReference
    private List<Matiere> matieres = new ArrayList<>();

    @Override
    public String toString() {
        return "Panier{id=" + id + ", nom='" + nom + "'}";
    }


}
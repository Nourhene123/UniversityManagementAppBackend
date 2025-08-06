package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Classe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;       // Exemple : "3ème année"
    private String section;   // Exemple : "GLSI D"

    @ManyToOne
    @JoinColumn(name = "parcour_id")
    private Parcour parcour;

    @Override
    public String toString() {
        return "Classe{id=" + id + ", nom='" + nom + "', section='" + section + "', parcour=" + (parcour != null ? parcour.getId() : null) + "}";
    }
}
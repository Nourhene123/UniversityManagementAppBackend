package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Utilisateur;

import java.util.List;

@Entity
@Data

public class Enseignant extends Utilisateur {
    private String departement;

    @OneToMany(mappedBy = "enseignant")
    private List<Matiere> listeMatieres;
}
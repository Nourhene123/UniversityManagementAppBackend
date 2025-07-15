package org.example.plateformuniversitairebackend.Entity;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data

public class Enseignant extends Utilisateur {
    private String departement;


    @OneToMany(mappedBy = "enseignant")
    private List<Matiere> matieres;


}
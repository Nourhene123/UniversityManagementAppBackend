package org.example.plateformuniversitairebackend.Entity;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.util.List;

@Entity
@Data
@ToString(exclude = {"parcour"})
public class Etudiant extends Utilisateur {
    private String numeroInscription;

    @OneToMany(mappedBy = "etudiant")
    @JsonBackReference
    private List<Parcour> parcours;

}
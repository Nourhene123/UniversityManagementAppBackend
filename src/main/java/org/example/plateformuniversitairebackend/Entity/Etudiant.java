package org.example.plateformuniversitairebackend.Entity;
import com.fasterxml.jackson.annotation.JsonManagedReference;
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
    @JsonManagedReference("etudiant-parcours")
    private List<Parcour> parcours;

}
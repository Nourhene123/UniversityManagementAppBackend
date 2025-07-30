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
@ToString(exclude = {"parcour"})
public class Etudiant extends Utilisateur {
    private String numeroInscription;

    @ManyToOne
    @JoinColumn(name = "parcour_id",nullable = true)
    @JsonBackReference
    private Parcour parcour;

    @OneToMany(mappedBy = "etudiant")
    private List<Note> notes = new ArrayList<>();

    public void setParcour(Parcour parcour) {
        this.parcour = parcour;
    }

    @ManyToOne
    @JoinColumn(name = "classe_id")
    private Classe classe;



}
package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class Etudiant extends Utilisateur {
    private String numeroInscription;

    @OneToMany(mappedBy = "etudiant")
    private List<Panier> listePaniersInscrits;

}
package org.example.plateformuniversitairebackend.Entity;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
public class Matiere {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private int volumeHoraire;
    private float coefficient;

    @ManyToOne
    @JoinColumn(name = "panier_id")
    private Panier panier;

    @OneToMany(mappedBy = "matiere", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Note> notes;

    @ManyToOne
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

}
package org.example.plateformuniversitairebackend.Entity;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Note {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int Valeur;

    @Enumerated(EnumType.STRING)
    private TypeNote typeNote;

    @ManyToOne
    @JoinColumn(name = "matiere_id")
    private Matiere matiere;

    @ManyToOne
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;



}

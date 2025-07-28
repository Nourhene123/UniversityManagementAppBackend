package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "type_note_coefficient")
public class TypeNoteCoefficient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeNote typeNote;

    private double coefficient;

    @ManyToOne
    @JoinColumn(name = "matiere_id")
    private Matiere matiere;
}

package org.example.plateformuniversitairebackend.Entity;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
public class Parcour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String annee;
    private String libelle;

    @OneToMany(mappedBy = "parcour", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Panier> paniers;

    @ManyToOne
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;



}

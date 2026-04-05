package org.example.plateformuniversitairebackend.Repository;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParcourRepository extends JpaRepository<Parcour,Long> {
    @Query("SELECT p FROM Parcour p LEFT JOIN FETCH p.etudiants WHERE p.id = :id")
    Optional<Parcour> findByIdWithEtudiants(@Param("id") Long id);
    List<Parcour> findByPaniersIn(List<Panier> paniers);
    List<Parcour> findByEtudiantsContaining(Etudiant etudiant);
    @Query("SELECT p FROM Parcour p JOIN p.paniers pn JOIN pn.matieres m WHERE m = :matiere")
    List<Parcour> findByPaniersMatieres(@Param("matiere") Matiere matiere);
}

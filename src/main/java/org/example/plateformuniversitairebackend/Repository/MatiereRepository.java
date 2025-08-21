package org.example.plateformuniversitairebackend.Repository;

import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MatiereRepository extends JpaRepository<Matiere, Long> {
    List<Matiere> findByEnseignant(Enseignant enseignant);

    List<Matiere> findByEnseignantEmail(String email);
    @Query("SELECT p FROM Panier p JOIN p.matieres m WHERE m.enseignant.email = :email")
    List<Panier> findPaniersByEnseignantEmail(@Param("email") String email);


}

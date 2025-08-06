package org.example.plateformuniversitairebackend.Repository;

import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Semestre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PanierRepository extends JpaRepository<Panier,Long> {
    List<Panier> findBySemestre(Semestre semestre);
    @Query("SELECT p FROM Panier p JOIN p.matieres m WHERE m.id = :matiereId")
    List<Panier> findByMatiereId(@Param("matiereId") Long matiereId);
    List<Panier> findByMatieresIn(List<Matiere> matieres);}

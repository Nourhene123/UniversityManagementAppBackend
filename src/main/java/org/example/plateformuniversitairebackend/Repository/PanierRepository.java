package org.example.plateformuniversitairebackend.Repository;

import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Semestre;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PanierRepository extends JpaRepository<Panier,Long> {
    List<Panier> findBySemestre(Semestre semestre);
}

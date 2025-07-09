package org.example.plateformuniversitairebackend.Repository;

import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant,Long> {
    Optional<Etudiant> findByNumeroInscription(String numeroInscription);
    List<Etudiant> findByRole(String role);
   Etudiant findByEmail(String email);
    Long countByRole(Role role);
    Long countByParcoursContaining(Parcour parcour);

}

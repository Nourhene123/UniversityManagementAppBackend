package org.example.plateformuniversitairebackend.Repository;

import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnseignantRepository extends JpaRepository<Enseignant,Long> {
    List<Enseignant> findByDepartement(String departement);
    List<Enseignant> findByRole(String role);


    Enseignant findByEmail(String email);
    Long countByRole(Role role);
}

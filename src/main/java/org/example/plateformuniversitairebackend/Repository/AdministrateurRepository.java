package org.example.plateformuniversitairebackend.Repository;

import org.example.plateformuniversitairebackend.Entity.Adminstrateur;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministrateurRepository extends JpaRepository<Adminstrateur,Long> {
   Adminstrateur findByEmail(String email);

   long countByRole(Role role);
}

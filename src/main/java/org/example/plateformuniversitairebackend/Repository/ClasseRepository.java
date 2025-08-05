package org.example.plateformuniversitairebackend.Repository;


import org.example.plateformuniversitairebackend.Entity.Classe;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClasseRepository extends JpaRepository<Classe, Long> {
    List<Classe> findByParcourId(Long parcourId);
    List<Classe> findByEnseignantsId(Long enseignantId);
}

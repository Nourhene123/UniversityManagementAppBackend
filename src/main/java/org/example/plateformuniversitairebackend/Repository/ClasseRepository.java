package org.example.plateformuniversitairebackend.Repository;


import org.example.plateformuniversitairebackend.Entity.Classe;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClasseRepository extends JpaRepository<Classe, Long> {

    List<Classe> findByParcourId(Long parcourId);
    List<Classe> findByParcourPaniersIn(List<Panier> paniers);


}

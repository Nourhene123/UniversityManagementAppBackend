package org.example.plateformuniversitairebackend.Repository;


import org.example.plateformuniversitairebackend.Entity.Classe;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClasseRepository extends JpaRepository<Classe, Long> {

    List<Classe> findByParcourId(Long parcourId);

    @Query("SELECT DISTINCT c FROM Classe c JOIN c.parcour p JOIN p.paniers pan WHERE pan IN :paniers")
    List<Classe> findByParcourPaniersIn(@Param("paniers") List<Panier> paniers);

}

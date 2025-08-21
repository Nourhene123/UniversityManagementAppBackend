package org.example.plateformuniversitairebackend.Repository;

import jakarta.transaction.Transactional;
import org.example.plateformuniversitairebackend.Entity.Etudiant;
import org.example.plateformuniversitairebackend.Entity.Panier;
import org.example.plateformuniversitairebackend.Entity.Parcour;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<Etudiant,Long> {
    Optional<Etudiant> findByNumeroInscription(String numeroInscription);
    List<Etudiant> findByRole(String role);
    List<Etudiant> findByClasseId(Long classeId);
   Etudiant findByEmail(String email);
    Long countByRole(Role role);
    Long countByParcour(Parcour parcour);
    @Query("SELECT e FROM Etudiant e LEFT JOIN FETCH e.notes WHERE e.Id = :id")
    Optional<Etudiant> findById(Long id);

    @Query("UPDATE Etudiant e SET e.parcour = :parcour WHERE e.Id IN :etudiantIds")
    @Modifying(clearAutomatically = true)
    @Transactional
    void assignParcourToEtudiants(@Param("etudiantIds") List<Long> etudiantIds, @Param("parcour") Parcour parcour);    List<Etudiant> findByParcourId(Long parcourId);

    List<Etudiant> findByParcour(Parcour parcour);


}

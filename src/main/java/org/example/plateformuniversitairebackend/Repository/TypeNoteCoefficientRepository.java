package org.example.plateformuniversitairebackend.Repository;


import org.example.plateformuniversitairebackend.Entity.Matiere;
import org.example.plateformuniversitairebackend.Entity.TypeNote;
import org.example.plateformuniversitairebackend.Entity.TypeNoteCoefficient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TypeNoteCoefficientRepository extends JpaRepository<TypeNoteCoefficient, Long> {
    List<TypeNoteCoefficient> findByMatiereId(Long matiereId);
    Optional<TypeNoteCoefficient> findByMatiereIdAndTypeNote(Long matiereId, TypeNote typeNote);
    List<TypeNoteCoefficient> findByMatiereIdIn(Iterable<Long> matiereIds);
}
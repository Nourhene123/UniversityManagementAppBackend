package org.example.plateformuniversitairebackend.Repository;

import org.example.plateformuniversitairebackend.Entity.Note;
import org.example.plateformuniversitairebackend.Entity.TypeNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByTypeNote(TypeNote typeNote);
    List<Note> findByMatiereId(Long matiereId);
    List<Note> findByEtudiantId(Long etudiantId);

    List<Note> findByMatiereIdAndEtudiantId(Long matiereId, Long etudiantId);
}

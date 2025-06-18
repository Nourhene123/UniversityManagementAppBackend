package org.example.plateformuniversitairebackend.Services;
import org.example.plateformuniversitairebackend.Entity.*;
import org.example.plateformuniversitairebackend.Repository.AdministrateurRepository;
import org.example.plateformuniversitairebackend.Repository.EnseignantRepository;
import org.example.plateformuniversitairebackend.Repository.EtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
@Service
public class UtilisateurService {
    @Lazy
    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;

    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));

        if (utilisateur instanceof Adminstrateur) {
            return administrateurRepository.save((Adminstrateur) utilisateur);
        } else if (utilisateur instanceof Enseignant) {
            return enseignantRepository.save((Enseignant) utilisateur);
        } else if (utilisateur instanceof Etudiant) {
            return etudiantRepository.save((Etudiant) utilisateur);
        }

        throw new IllegalArgumentException("Unsupported role: " + utilisateur.getRole());
    }

    public Utilisateur findByEmail(String email) {

        Adminstrateur admin = administrateurRepository.findByEmail(email);
        if (admin != null) {
            return admin;
        }

        Enseignant enseignant = enseignantRepository.findByEmail(email);
        return enseignant;
    }
    public Utilisateur findById(Long id) {
        Utilisateur utilisateur = administrateurRepository.findById(id).orElse(null);
        if (utilisateur != null) return utilisateur;

        utilisateur = enseignantRepository.findById(id).orElse(null);
        if (utilisateur != null) return utilisateur;

        utilisateur = etudiantRepository.findById(id).orElse(null);
        return utilisateur;
    }


    public Utilisateur updateUtilisateur(Utilisateur utilisateur) {
        if (utilisateur.getPassword() != null && !utilisateur.getPassword().isEmpty()) {
            utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        }

        if (utilisateur instanceof Adminstrateur) {
            return administrateurRepository.save((Adminstrateur) utilisateur);
        } else if (utilisateur instanceof Enseignant) {
            return enseignantRepository.save((Enseignant) utilisateur);
        } else if (utilisateur instanceof Etudiant) {
            return etudiantRepository.save((Etudiant) utilisateur);
        }

        throw new IllegalArgumentException("Unsupported utilisateur type: " + utilisateur.getClass().getSimpleName());
    }
    public Iterable<Utilisateur> findAll() {
        List<Utilisateur> allUsers = new ArrayList<>();
        allUsers.addAll(administrateurRepository.findAll());
        allUsers.addAll(enseignantRepository.findAll());
        allUsers.addAll(etudiantRepository.findAll());
        return allUsers;
    }
}




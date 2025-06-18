package org.example.plateformuniversitairebackend.Services;


import org.example.plateformuniversitairebackend.Entity.Adminstrateur;
import org.example.plateformuniversitairebackend.Entity.Enseignant;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.example.plateformuniversitairebackend.Entity.Utilisateur;
import org.example.plateformuniversitairebackend.Repository.AdministrateurRepository;
import org.example.plateformuniversitairebackend.Repository.EnseignantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static org.example.plateformuniversitairebackend.Entity.Role.Administrateur;
@Service
public class UtilisateurService {
    @Lazy
    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));

        if (utilisateur.getRole() == Role.Administrateur) {
            Adminstrateur admin = new Adminstrateur();
            admin.setNom(utilisateur.getNom());
            admin.setPrenom(utilisateur.getPrenom());
            admin.setEmail(utilisateur.getEmail());
            admin.setPassword(utilisateur.getPassword());
            admin.setRole(Role.Administrateur);
            return administrateurRepository.save(admin);
        } else if (utilisateur.getRole() == Role.Enseignant) {
            Enseignant enseignant = new Enseignant();
            enseignant.setNom(utilisateur.getNom());
            enseignant.setPrenom(utilisateur.getPrenom());
            enseignant.setEmail(utilisateur.getEmail());
            enseignant.setPassword(utilisateur.getPassword());
            enseignant.setRole(Role.Enseignant);
            enseignant.setDepartement(((Enseignant) utilisateur).getDepartement());
            return enseignantRepository.save(enseignant);
        }
        throw new IllegalArgumentException("Unsupported role: " + utilisateur.getRole());
    }

    public Utilisateur findByEmail(String email) {

        Adminstrateur admin = administrateurRepository.findByEmail(email);
        if (admin != null) {
            return admin;
        }

        Enseignant enseignant = enseignantRepository.findByEmail(email);
        if (enseignant != null) {
            return enseignant;
        }
        return null;
    }
}
package org.example.plateformuniversitairebackend.Services;
import org.example.plateformuniversitairebackend.DTO.UtilisateurDto;
import org.springframework.transaction.annotation.Transactional;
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
        if (enseignant != null) {
            return enseignant;
        }

        Etudiant etudiant = etudiantRepository.findByEmail(email);
        return etudiant; //
    }

    public Utilisateur findById(Long id) {
        Utilisateur utilisateur = administrateurRepository.findById(id).orElse(null);
        if (utilisateur != null) return utilisateur;

        utilisateur = enseignantRepository.findById(id).orElse(null);
        if (utilisateur != null) return utilisateur;

        utilisateur = etudiantRepository.findById(id).orElse(null);
        return utilisateur;
    }


    @Transactional
    public Utilisateur updateRole(Long id, Role newRole) {
        Utilisateur existing = findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé");
        }

        if (existing.getRole().equals(newRole)) {
            return existing;
        }

        String nom = existing.getNom();
        String prenom = existing.getPrenom();
        String email = existing.getEmail();
        String password = existing.getPassword();

        // Etudiant-specific fields
        String numeroInscription = null;
        List<Parcour> parcoursList = null;

        if (existing instanceof Etudiant etu) {
            numeroInscription = etu.getNumeroInscription();
            parcoursList = etu.getParcours();
        }

        // ⚠ Delete old record from its table before recreating
        deleteExistingUtilisateur(existing);

        // Create and save new user
        return switch (newRole) {
            case Etudiant -> {
                Etudiant etu = new Etudiant();
                etu.setNom(nom);
                etu.setPrenom(prenom);
                etu.setEmail(email);
                etu.setPassword(password);
                etu.setRole(Role.Etudiant);
                etu.setNumeroInscription(numeroInscription);
                etu.setParcours(parcoursList);
                yield etudiantRepository.save(etu);
            }
            case Enseignant -> {
                Enseignant ens = new Enseignant();
                ens.setNom(nom);
                ens.setPrenom(prenom);
                ens.setEmail(email);
                ens.setPassword(password);
                ens.setRole(Role.Enseignant);
                yield enseignantRepository.save(ens);
            }
            case Administrateur -> {
                Adminstrateur admin = new Adminstrateur();
                admin.setNom(nom);
                admin.setPrenom(prenom);
                admin.setEmail(email);
                admin.setPassword(password);
                admin.setRole(Role.Administrateur);
                yield administrateurRepository.save(admin);
            }
        };
    }





    private void deleteExistingUtilisateur(Utilisateur existing) {
        if (existing instanceof Etudiant) {
            etudiantRepository.deleteById(existing.getId());
        } else if (existing instanceof Enseignant) {
            enseignantRepository.deleteById(existing.getId());
        } else if (existing instanceof Adminstrateur) {
            administrateurRepository.deleteById(existing.getId());
        }
    }

    public List<UtilisateurDto> getAllUtilisateurs() {
        List<UtilisateurDto> utilisateurs = new ArrayList<>();

        // Add Adminstrateurs
        List<Adminstrateur> admins = administrateurRepository.findAll();
        for (Adminstrateur admin : admins) {
            utilisateurs.add(new UtilisateurDto(
                    admin.getId(),
                    admin.getPrenom(),
                    admin.getNom(),
                    admin.getEmail(),
                    admin.getRole(),
                    admin.getNom(),
                    null, // numeroInscription not applicable
                    null  // departement not applicable
            ));
        }

        // Add Enseignants
        List<Enseignant> enseignants = enseignantRepository.findAll();
        for (Enseignant enseignant : enseignants) {
            utilisateurs.add(new UtilisateurDto(
                    enseignant.getId(),
                    enseignant.getPrenom(),
                    enseignant.getNom(),
                    enseignant.getEmail(),
                    enseignant.getRole(),
                    enseignant.getNom(),
                    null, // numeroInscription not applicable
                    enseignant.getDepartement() // Assuming departement is a String field
            ));
        }

        List<Etudiant> etudiants = etudiantRepository.findAll();
        for (Etudiant etudiant : etudiants) {
            utilisateurs.add(new UtilisateurDto(
                    etudiant.getId(),
                    etudiant.getPrenom(),
                    etudiant.getNom(),
                    etudiant.getEmail(),
                    etudiant.getRole(),
                    etudiant.getNom(),
                    etudiant.getNumeroInscription(),
                    null  // departement not applicable
            ));
        }

        return utilisateurs;
    }

    public void deleteUtilisateur(Long id) {
        etudiantRepository.deleteById(id);
    }
    public Long countByRole(Role role) {
        long count = 0;
        switch (role) {
            case Administrateur:
                count = administrateurRepository.countByRole(Role.Administrateur);
                break;
            case Enseignant:
                count = enseignantRepository.countByRole(Role.Enseignant);
                break;
            case Etudiant:
                count = etudiantRepository.countByRole(Role.Etudiant);
                break;
            default:
                throw new IllegalArgumentException("Unsupported role: " + role);
        }
        return count;
    }

}




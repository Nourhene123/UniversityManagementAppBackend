package org.example.plateformuniversitairebackend.Services;
import org.example.plateformuniversitairebackend.DTO.ParcourStatsDto;
import org.example.plateformuniversitairebackend.DTO.RegisterDto;
import org.example.plateformuniversitairebackend.DTO.UtilisateurDto;
import org.example.plateformuniversitairebackend.Repository.ParcourRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.util.stream.Collectors;

@Service
public class UtilisateurService {
    private static final Logger logger = LoggerFactory.getLogger(UtilisateurService.class);
    @Lazy
    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private ParcourRepository parcourRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;

    public Utilisateur createUtilisateur(RegisterDto registerDto) {
        logger.info("Creating utilisateur: {}", registerDto);
        if (findByEmail(registerDto.getEmail()) != null) {
            logger.warn("Email already exists: {}", registerDto.getEmail());
            throw new IllegalArgumentException("Email already exists: " + registerDto.getEmail());
        }

        String roleStr = registerDto.getRole().trim();
        Role role;
        try {
            role = Role.valueOf(roleStr); // Case-sensitive match
        } catch (IllegalArgumentException e) {
            logger.error("Invalid role: {}", roleStr, e);
            throw new IllegalArgumentException("Invalid role: " + roleStr);
        }

        Utilisateur utilisateur;
        switch (role) {
            case Enseignant:
                Enseignant enseignant = new Enseignant();
                enseignant.setNom(registerDto.getNom());
                enseignant.setPrenom(registerDto.getPrenom());
                enseignant.setEmail(registerDto.getEmail());
                enseignant.setPassword(passwordEncoder.encode(registerDto.getPassword()));
                enseignant.setDepartement(registerDto.getDepartement());
                enseignant.setRole(Role.Enseignant);
                logger.info("Saving enseignant: {}", enseignant);
                utilisateur = enseignantRepository.save(enseignant);
                break;
            case Administrateur:
                Adminstrateur admin = new Adminstrateur();
                admin.setNom(registerDto.getNom());
                admin.setPrenom(registerDto.getPrenom());
                admin.setEmail(registerDto.getEmail());
                admin.setPassword(passwordEncoder.encode(registerDto.getPassword()));
                admin.setRole(Role.Administrateur);
                logger.info("Saving admin: {}", admin);
                utilisateur = administrateurRepository.save(admin);
                break;
            case Etudiant:
                Etudiant etudiant = new Etudiant();
                etudiant.setNom(registerDto.getNom());
                etudiant.setPrenom(registerDto.getPrenom());
                etudiant.setEmail(registerDto.getEmail());
                etudiant.setPassword(passwordEncoder.encode(registerDto.getPassword()));
                etudiant.setNumeroInscription(registerDto.getNumeroInscription());
                etudiant.setRole(Role.Etudiant);
                logger.info("Saving etudiant: {}", etudiant);
                utilisateur = etudiantRepository.save(etudiant);
                break;
            default:
                logger.error("Unsupported role: {}", role);
                throw new IllegalArgumentException("Unsupported role: " + role);
        }
        logger.info("Utilisateur created: id={}, role={}", utilisateur.getId(), utilisateur.getRole());
        return utilisateur;
    }
    public Utilisateur findByEmail(String email) {
        System.out.println("Searching for user with email: " + email);
        Adminstrateur admin = administrateurRepository.findByEmail(email);
        if (admin != null) {
            System.out.println("Found Adminstrateur: id=" + admin.getId() + ", email=" + admin.getEmail() + ", role=" + admin.getRole());
            return admin;
        }
        Enseignant enseignant = enseignantRepository.findByEmail(email);
        if (enseignant != null) {
            System.out.println("Found Enseignant: id=" + enseignant.getId() + ", email=" + enseignant.getEmail() + ", role=" + enseignant.getRole());
            return enseignant;
        }
        Etudiant etudiant = etudiantRepository.findByEmail(email);
        if (etudiant != null) {
            System.out.println("Found Etudiant: id=" + etudiant.getId() + ", email=" + etudiant.getEmail() + ", role=" + etudiant.getRole());
            return etudiant;
        }
        System.out.println("No user found for email: " + email);
        return null;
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
        String numeroInscription = null;
        Parcour parcour = null;
        if (existing instanceof Etudiant etu) {
            numeroInscription = etu.getNumeroInscription();
            parcour = etu.getParcour();        }

        deleteExistingUtilisateur(existing);

        return switch (newRole) {
            case Etudiant -> {
                Etudiant etu = new Etudiant();
                etu.setNom(nom);
                etu.setPrenom(prenom);
                etu.setEmail(email);
                etu.setPassword(password);
                etu.setRole(Role.Etudiant);
                etu.setNumeroInscription(numeroInscription);
                etu.setParcour(parcour);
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

    @Transactional
    public Utilisateur updateUtilisateur(Long id, UtilisateurDto utilisateurDto) {
        Utilisateur existing = findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Utilisateur non trouvé");
        }

        existing.setNom(utilisateurDto.getNom());
        existing.setPrenom(utilisateurDto.getPrenom());
        existing.setEmail(utilisateurDto.getEmail());

        if (utilisateurDto.getPassword() != null && !utilisateurDto.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(utilisateurDto.getPassword()));
        }

        if (existing instanceof Etudiant etudiant && utilisateurDto.getNumeroInscription() != null) {
            etudiant.setNumeroInscription(utilisateurDto.getNumeroInscription());
            return etudiantRepository.save(etudiant);
        } else if (existing instanceof Enseignant enseignant && utilisateurDto.getDepartement() != null) {
            enseignant.setDepartement(utilisateurDto.getDepartement());
            return enseignantRepository.save(enseignant);
        } else if (existing instanceof Adminstrateur) {
            return administrateurRepository.save((Adminstrateur) existing);
        }

        throw new IllegalArgumentException("Unsupported role: " + existing.getRole());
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
                    admin.getPassword(),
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
                    enseignant.getPassword(),
                    enseignant.getRole(),
                    enseignant.getNom(),
                    null, // numeroInscription not applicable
                    enseignant.getDepartement()
            ));
        }

        List<Etudiant> etudiants = etudiantRepository.findAll();
        for (Etudiant etudiant : etudiants) {
            utilisateurs.add(new UtilisateurDto(
                    etudiant.getId(),
                    etudiant.getPrenom(),
                    etudiant.getNom(),
                    etudiant.getEmail(),
                    etudiant.getPassword(),
                    etudiant.getRole(),
                    etudiant.getNom(),
                    etudiant.getNumeroInscription(),
                    null  // departement not applicable
            ));
        }

        return utilisateurs;
    }


    public List<ParcourStatsDto> getStudentCountByParcour() {
        List<Parcour> parcours = parcourRepository.findAll();
        return parcours.stream().map(parcour -> {
            Long count = etudiantRepository.countByParcour(parcour);
            return new ParcourStatsDto(parcour.getId(), parcour.getNom(), count);
        }).collect(Collectors.toList());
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




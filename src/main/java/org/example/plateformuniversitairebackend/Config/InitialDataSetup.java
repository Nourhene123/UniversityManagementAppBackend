package org.example.plateformuniversitairebackend.Config;

import org.example.plateformuniversitairebackend.DTO.RegisterDto;
import org.example.plateformuniversitairebackend.Entity.Role;
import org.example.plateformuniversitairebackend.Services.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InitialDataSetup {

    @Autowired
    private UtilisateurService utilisateurService;

    @Value("${app.init-admin.email}")
    private String adminEmail;
    @Value("${app.init-admin.password}")
    private String adminPassword;
    @Value("${app.init-admin.nom}")
    private String adminNom;
    @Value("${app.init-admin.prenom}")
    private String adminPrenom;

    @Bean
    CommandLineRunner initAdmin() {
        return args -> {
            if (utilisateurService.countByRole(Role.Administrateur) == 0) {
                RegisterDto registerDto = new RegisterDto();
                registerDto.setNom(adminNom);
                registerDto.setPrenom(adminPrenom);
                registerDto.setEmail(adminEmail);
                registerDto.setPassword(adminPassword);
                registerDto.setRole("Administrateur");
                utilisateurService.createUtilisateur(registerDto);
                System.out.println("Initial administrator created: " + adminEmail);
            } else {
                System.out.println("Administrator already exists, skipping initialization.");
            }
        };
    }
}

package org.example.plateformuniversitairebackend.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@MappedSuperclass
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(name = "username")
    private String nom;
    private String prenom;
    private String email;
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

}

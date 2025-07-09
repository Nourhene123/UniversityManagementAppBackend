package org.example.plateformuniversitairebackend.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDto {
    @NotNull @Size(min = 2, max = 50, message = "Nom must be between 2 and 50 characters")
    private String nom;
    @NotNull @Size(min = 2, max = 50, message = "Prenom must be between 2 and 50 characters")
    private String prenom;
    @NotNull @Email(message = "Invalid email format")
    private String email;
    @NotNull @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
    private String departement;
    private String numeroInscription;
    @NotNull(message = "Role is required")
    private String role;
}
package org.example.plateformuniversitairebackend.DTO;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ClasseDto {
    private Long id;
    @NotEmpty(message = "Nom is required")
    private String nom;
    @NotEmpty(message = "Section is required")
    private String section;
    private Long parcourId;
    private List<Long> etudiantIds;
}
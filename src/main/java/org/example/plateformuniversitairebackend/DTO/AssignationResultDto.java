package org.example.plateformuniversitairebackend.DTO;


import org.example.plateformuniversitairebackend.Entity.Etudiant;

import java.util.List;

public class AssignationResultDto {
    private List<Etudiant> success;
    private List<Etudiant> failed;

    public AssignationResultDto(List<Etudiant> success, List<Etudiant> failed) {
        this.success = success;
        this.failed = failed;
    }

    public List<Etudiant> getSuccess() {
        return success;
    }

    public void setSuccess(List<Etudiant> success) {
        this.success = success;
    }

    public List<Etudiant> getFailed() {
        return failed;
    }

    public void setFailed(List<Etudiant> failed) {
        this.failed = failed;
    }
}
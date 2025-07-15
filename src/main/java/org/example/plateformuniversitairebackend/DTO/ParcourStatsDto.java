package org.example.plateformuniversitairebackend.DTO;

public class ParcourStatsDto {
    private String parcourNom;
    private Long studentCount;

    public ParcourStatsDto(Long id, String parcourNom, Long studentCount) {
        this.parcourNom = parcourNom;
        this.studentCount = studentCount;
    }

    public String getParcourNom() {
        return parcourNom;
    }

    public void setParcourNom(String parcourNom) {
        this.parcourNom = parcourNom;
    }

    public Long getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Long studentCount) {
        this.studentCount = studentCount;
    }
}
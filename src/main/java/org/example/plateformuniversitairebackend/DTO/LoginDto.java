package org.example.plateformuniversitairebackend.DTO;

public class LoginDto {

        private String email;
        private String password;

        private boolean staySignedIn;

        // Getters and setters
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public boolean isStaySignedIn() { return staySignedIn; }
        public void setStaySignedIn(boolean staySignedIn) { this.staySignedIn = staySignedIn; }
}

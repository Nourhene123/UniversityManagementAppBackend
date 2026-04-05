package org.example.plateformuniversitairebackend.Config;

import org.example.plateformuniversitairebackend.Security.JwtAuthenticationFilter;
import org.example.plateformuniversitairebackend.Services.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/utilisateurs/register",
                                "/api/utilisateurs/login",
                                "/api/utilisateurs/email",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/api-docs/**"
                        ).permitAll()

                                .requestMatchers(  "/enseignant/register").hasRole("Administrateur")
                        .requestMatchers(HttpMethod.GET, "/api/matieres/{id}").hasAnyRole("Administrateur", "Enseignant", "Etudiant")

                                .requestMatchers( "/api/matieres/**").hasAnyRole("Administrateur", "Enseignant")
                        .requestMatchers("/api/parcours/matiere/**").hasAnyRole("Enseignant", "Administrateur")
                        .requestMatchers(HttpMethod.GET, "/api/parcours").hasAnyRole("Administrateur", "Enseignant", "Etudiant")
                        .requestMatchers(HttpMethod.GET, "/api/parcours/etudiant/**").hasAnyRole("Administrateur", "Enseignant", "Etudiant")
                        .requestMatchers("/api/parcours/**").hasAnyRole("Enseignant", "Administrateur")
                        .requestMatchers(  "/{parcourId}/assign-etudiants").hasRole("Administrateur")
                        .requestMatchers(HttpMethod.GET, "/api/parcours/count/by-parcour").hasRole("Enseignant")
                        .requestMatchers("/api/etudiants/**").hasAnyRole("Administrateur", "Enseignant")
                        .requestMatchers("/api/semestres/**").hasAnyRole("Administrateur", "Enseignant")
                        .requestMatchers("/api/enseignants/**").hasAnyRole("Administrateur", "Enseignant")
                        .requestMatchers("/api/notes/by-semestre-and-type").hasRole("Enseignant")
                        .requestMatchers(HttpMethod.GET, "/api/paniers").hasAnyRole("Administrateur", "Enseignant", "Etudiant")
                        .requestMatchers("/api/paniers/**").hasAnyRole("Administrateur", "Enseignant")
                        .requestMatchers("/api/classes/**").hasAnyRole("Administrateur", "Enseignant")
                        .requestMatchers("/api/etudiants/notes").hasRole("Enseignant")
                        .requestMatchers("/api/type-note-coefficients/**").hasRole("Enseignant")
                        .requestMatchers("/api/notes").hasAnyRole("Etudiant", "Enseignant")
                        .requestMatchers("/api/utilisateurs/all","/api/utilisateurs/count/by-role/**").hasAnyRole("Administrateur", "Enseignant")
                        .requestMatchers("/api/notes/student/**").hasAnyRole("Etudiant", "Enseignant", "Administrateur")                .requestMatchers(HttpMethod.PUT, "/api/utilisateurs/{id}/convert-to-admin").hasRole("Administrateur")
                        .requestMatchers(HttpMethod.GET, "/api/utilisateurs/me").authenticated()
                        .anyRequest().authenticated()
                );
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }



    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "*"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

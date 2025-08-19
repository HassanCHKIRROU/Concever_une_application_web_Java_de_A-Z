package com.payMyBuddy.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;


/*
 * Classe de configuration de la sécurité Spring Security.
 * Cette classe permet de personnaliser le comportement de la sécurité :
 * - URL d'accès public ou sécurisé
 * - Page de connexion personnalisée
 * - Gestion du login/logout
 * - Codage des mots de passe
 * - Utilisation d'un service d’authentification personnalisé
 */

@Configuration
@EnableWebSecurity
public class SecuriteConfig {

    private final CustomUserDetailsService customUserDetailsService;

    
    //Constructeur injectant le service personnalisé de gestion des utilisateurs.
    public SecuriteConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    
    
    /*
     * Définition de la chaîne de filtres de sécurité HTTP.
     * Configure :
     * - les URL accessibles sans authentification
     * - la page de login personnalisée
     * - la page de logout
     * - l’authentification via {@link DaoAuthenticationProvider}
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            
            // Configuration des accès
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/connexion", "/inscription", "/css/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/inscription").permitAll()
                .anyRequest().authenticated()
            )
            
            //Configuration de la page de connexion
            .formLogin(form -> form
                .loginPage("/connexion")
                .loginProcessingUrl("/perform_login")
                .defaultSuccessUrl("/profil", true)
                .failureUrl("/connexion?error=true")
                .permitAll()
            )
            
         // Configuration de la déconnexion
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/deconnexion"))
                .logoutSuccessUrl("/connexion?logout=true")
                .permitAll()
            );
        
        // Ajout du provider d’authentification personnalisé
        http.authenticationProvider(authenticationProvider());

        return http.build();
    }
    
   
    
    /*
     * Fournisseur d'authentification utilisant le service :@link CustomUserDetailsService
     * et un encodeur de mot de passe BCrypt.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
    
    
    
    /*
     * Bean responsable de l’encodage des mots de passe.
     * Utilise l’algorithme BCrypt pour sécuriser les mots de passe.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    
    
    //  Permet à Spring d'utiliser CustomUserDetailsService pour authentifier les utilisateurs
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
    
   
}

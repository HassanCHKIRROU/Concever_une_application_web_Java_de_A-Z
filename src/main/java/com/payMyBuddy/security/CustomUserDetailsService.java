package com.payMyBuddy.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.UtilisateurRepository;


/*
 * Service de sécurité personnalisé chargé de charger les informations d’un utilisateur
 * à partir de l’adresse e-mail pour l’authentification.
 * Elle permet à Spring de récupérer un utilisateur et ses droits à partir de la base de données
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    //onstructeur 
    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    
    //Charge un utilisateur par son e-mail pour le processus d’authentification.
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new UsernameNotFoundException("Email ou mot de passe incorrect"));

        return new User(
            utilisateur.getEmail(),                    // login (correspond à <input name="username">)
            utilisateur.getMotDePasse(),                // encodé en BCrypt
            List.of(new SimpleGrantedAuthority("USER")) //role unique USER
        );
    }
}

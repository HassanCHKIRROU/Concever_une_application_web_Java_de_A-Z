package com.payMyBuddy.init;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 * Classe qui permet d'ajouter des utilisateurs à la base de données pour les tests
 */
@Configuration
public class TestUserInitializer {
	

    @Bean
    public CommandLineRunner initTestUsers(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!utilisateurRepository.existsByEmail("alice@email.com")) {
                Utilisateur alice = new Utilisateur();
                alice.setEmail("alice@email.com");
                alice.setUsername("Alice");
                alice.setMotDePasse(passwordEncoder.encode("alice123"));
                alice.setSolde(1000.0);
                utilisateurRepository.save(alice);
                System.out.println("Utilisateur 'alice@test.com' créé avec mot de passe : alice123");
            }

            
            if (!utilisateurRepository.existsByEmail("alex@email.com")) {
                Utilisateur alex = new Utilisateur();
                alex.setEmail("alex@email.com");
                alex.setUsername("Alex");
                alex.setMotDePasse(passwordEncoder.encode("alex123"));
                alex.setSolde(650.0);
                utilisateurRepository.save(alex);
                System.out.println("Utilisateur 'alex@email.com' créé avec mot de passe : alex123");
            }
            
            
        };
    }

}
 
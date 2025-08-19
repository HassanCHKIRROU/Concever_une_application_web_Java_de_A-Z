package com.payMyBuddy.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.UtilisateurRepository;

/*
 * Service qui gére les opérations liées aux utilisateurs :
 *   -Inscription d’un nouvel utilisateur avec encodage du mot de passe
 *   -Ajout d’un contact (relation entre utilisateurs)
 *   -Mise à jour du profil
 *   -Recherche d’un utilisateur par email
 */

@Service
public class UtilisateurService {
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    
    // Constructeur avec injection de dépendances.
    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

  
    
    //Inscrit un nouvel utilisateur dans la base de données.
    public void inscrire(Utilisateur utilisateur) {
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new RuntimeException("Email déjà utilisé");
        }

        //  Encodage du mot de passe
        String motDePasseEncode = passwordEncoder.encode(utilisateur.getMotDePasse());
        utilisateur.setMotDePasse(motDePasseEncode);

        utilisateurRepository.save(utilisateur);
    }
    
    
    
    
    //Ajoute un autre utilisateur comme contact dans la liste de l'utilisateur connecté
    public void ajouterContact(String userEmail, String friendEmail) {
        Utilisateur user = utilisateurRepository.findByEmailIgnoreCase(userEmail)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        Utilisateur friend = utilisateurRepository.findByEmailIgnoreCase(friendEmail)
            .orElseThrow(() -> new RuntimeException("Contact non trouvé"));
        
        if (user.getEmail().equalsIgnoreCase(friend.getEmail())) {
            throw new RuntimeException("Vous ne pouvez pas vous ajouter vous-meme comme contact");
        }
        
        if (user.getContacts().contains(friend)) {
            throw new RuntimeException("Ce contact est déjà dans votre liste");
        }

        // Ajout du contact et sauvegarde de l'utilisateur
        user.getContacts().add(friend);
        utilisateurRepository.save(user);
    }
    
    
    
    
    //Met à jour les informations d’un utilisateur dans la base de données
    public void mettreAJour(Utilisateur utilisateur) {
        utilisateurRepository.save(utilisateur);
    }
    
    
    
    
    //Recherche un utilisateur par son email
    public Utilisateur findByEmail(String email) {
        return utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    
    
    
    
    
}
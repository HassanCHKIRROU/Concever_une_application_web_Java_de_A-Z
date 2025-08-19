package com.payMyBuddy.controller;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.Model;

import java.security.Principal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


/*
 * Classe de test unitaire pour le contrôleur UtilisateurController
 */
class UtilisateurControllerTest {

	// Déclaration des dépendances à mocker
    private UtilisateurRepository utilisateurRepository;
    private PasswordEncoder passwordEncoder;
    private UtilisateurController utilisateurController;

    
    // Méthode exécutée avant chaque test pour initialiser les objets simulés
    @BeforeEach
    void setUp() {
        utilisateurRepository = mock(UtilisateurRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        utilisateurController = new UtilisateurController(utilisateurRepository, passwordEncoder);
    }

    
    // Test : Vérifie que la page profil s'affiche correctement
    @Test
    void testAfficherProfil_RetourneProfil() {
        
        String email = "test@email.com";
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);

        Principal principal = () -> email;
        Model model = mock(Model.class);

        when(utilisateurRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(utilisateur));

        String vue = utilisateurController.afficherProfil(model , principal, null);

       assertThat(vue).isEqualTo("profil");
        verify(model).addAttribute("utilisateur", utilisateur);
    }

    
    
    //Test : Vérifie que la mise à jour du profil modifie les données  correctement
    @Test
    void testModifierProfil_MetAJourEtRedirige() {
        // Arrange
        String ancienEmail = "ancien@email.com";
        String nouveauEmail = "nouveau@email.com";
        String nouveauUsername = "NouveauNom";
        String nouveauMotDePasse = "nouveauMotDePasse";

        Principal principal = () -> ancienEmail;

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(ancienEmail);
        utilisateur.setUsername("AncienNom");

        when(utilisateurRepository.findByEmailIgnoreCase(ancienEmail)).thenReturn(Optional.of(utilisateur));
        when(passwordEncoder.encode(nouveauMotDePasse)).thenReturn("motdepasse-encode");

        // Act
        String vue = utilisateurController.modifierProfil(nouveauUsername, nouveauEmail, nouveauMotDePasse, principal);

        // Assert
        assertThat(vue).isEqualTo("redirect:/profil?success");

        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(captor.capture());

        Utilisateur utilisateurSauvegarde = captor.getValue();
        assertThat(utilisateurSauvegarde.getEmail()).isEqualTo(nouveauEmail);
        assertThat(utilisateurSauvegarde.getUsername()).isEqualTo(nouveauUsername);
        assertThat(utilisateurSauvegarde.getMotDePasse()).isEqualTo("motdepasse-encode");
    }

    
    // Test : Vérifie que le mot de passe n’est pas modifié si aucun nouveau n’est fourni
    @Test
    void testModifierProfil_SansMotDePasse_NeChangePasMotDePasse() {
        // Arrange
        String ancienEmail = "ancien@email.com";
        String nouveauEmail = "nouveau@email.com";
        String nouveauUsername = "NouveauNom";
        String motDePasseInitial = "encodéInitial";

        Principal principal = () -> ancienEmail;

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(ancienEmail);
        utilisateur.setMotDePasse(motDePasseInitial);

        when(utilisateurRepository.findByEmailIgnoreCase(ancienEmail)).thenReturn(Optional.of(utilisateur));

        // Act
        String vue = utilisateurController.modifierProfil(nouveauUsername, nouveauEmail, "", principal);

        // Assert
        assertThat(vue).isEqualTo("redirect:/profil?success");

        ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).save(captor.capture());

        Utilisateur utilisateurSauvegarde = captor.getValue();
        assertThat(utilisateurSauvegarde.getEmail()).isEqualTo(nouveauEmail);
        assertThat(utilisateurSauvegarde.getUsername()).isEqualTo(nouveauUsername);
        assertThat(utilisateurSauvegarde.getMotDePasse()).isEqualTo(motDePasseInitial); // mot de passe non changé
    }
    
    
    
    
}

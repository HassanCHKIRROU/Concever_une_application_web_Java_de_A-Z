package com.payMyBuddy.controller;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.service.UtilisateurService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

/*
 * Classe de test unitaire pour le contrôleur InscriptionController.
 * Elle vérifie le bon déroulement du processus d’inscription d’un utilisateur.
 */

class InscriptionControllerTest {
	
    // Service simulé qui va traiter l’inscription
    private UtilisateurService utilisateurService;
    
 // Contrôleur à tester
    private InscriptionController inscriptionController;

    
    //Méthode exécutée avant chaque test pour initialiser les objets nécessaires.
    @BeforeEach
    void setUp() {
        utilisateurService = mock(UtilisateurService.class);
        inscriptionController = new InscriptionController(utilisateurService);
    }
    
    
    
    
    // Ce test vérifie que lorsqu’un utilisateur fournit des infos valides,
    //il est redirigé vers la page de connexion après inscription.
    @Test
    void testInscrireUtilisateurAvecParametres_RedirectionVersConnexion() {
        // Arrange
        String username = "Jean Dupont";
        String email = "test@email.com";
        String motDePasse = "motdepasse";

        // Act
        String vue = inscriptionController.inscrireUtilisateur(username, email, motDePasse);

        // Assert
        // On s’attend à ce que la méthode inscrire ait été appelée avec un utilisateur qui contient ces valeurs.
        verify(utilisateurService).inscrire(argThat(utilisateur ->
                utilisateur.getUsername().equals(username) &&
                utilisateur.getEmail().equals(email) &&
                utilisateur.getMotDePasse().equals(motDePasse)
        ));

        assertThat(vue).isEqualTo("redirect:/connexion?inscription=success");
    }
    
    
    
    
    
    // Ce test vérifie le cas d'erreur : si l'email est déjà utilisé, 
    //l'utilisateur est redirigé vers la page d’inscription avec un message d'erreur.
     
    @Test
    void testInscrireUtilisateur_EmailDejaUtilise_RedirectionVersInscriptionAvecErreur() {
        // Arrange
        String username = "Jean Dupont";
        String email = "existant@email.com";
        String motDePasse = "123456";

        // On force le service à lancer une exception (email déjà utilisé)
        doThrow(new RuntimeException("Email déjà utilisé"))
            .when(utilisateurService)
            .inscrire(any(Utilisateur.class));

        // Act
        String vue = inscriptionController.inscrireUtilisateur(username, email, motDePasse);

        // Assert
        verify(utilisateurService).inscrire(argThat(utilisateur ->
                utilisateur.getUsername().equals(username) &&
                utilisateur.getEmail().equals(email) &&
                utilisateur.getMotDePasse().equals(motDePasse)
        ));

        // Vérifie que l’on est redirigé vers la bonne URL d’erreur
        assertThat(vue).isEqualTo("redirect:/inscription?error=Email%20déjà%20utilisé");
    }


}

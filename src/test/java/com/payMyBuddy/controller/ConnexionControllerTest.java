package com.payMyBuddy.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.ui.Model;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * Classe de test unitaire pour le contrôleur ConnexionController.
 * Elle vérifie que la méthode afficherConnexion retourne bien la vue "connexion".
 */

class ConnexionControllerTest {

	
	// Injecte automatiquement le contrôleur à tester avec les mocks associés
    @InjectMocks
    private ConnexionController connexionController;

    
    // Mock de la requête HTTP simulée
    @Mock
    private HttpServletRequest request;

    
   // Mock du modèle Spring qui permet de passer des données à la vue
    @Mock
    private Model model;
    

    // Méthode exécutée avant chaque test pour initialiser les objets mockés
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); 
    }

    
    
    // Test de la méthode GET /connexion
    @Test
    void testAfficherConnexion() {
        // Act : on appelle la méthode du contrôleur
        String vue = connexionController.afficherConnexion(request, model);

        // Assert : on vérifie que la vue retournée est bien "connexion"
        assertThat(vue).isEqualTo("connexion");
    }
}

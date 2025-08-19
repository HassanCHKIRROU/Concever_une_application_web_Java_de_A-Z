package com.payMyBuddy.controller;

import com.payMyBuddy.service.UtilisateurService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/*
 * Classe de test unitaire pour le contrôleur RelationController.
 * Elle teste l’affichage du formulaire et l’ajout d’un contact (relation) entre utilisateurs.
 */

class RelationControllerTest {

	// Service simulé qui gère les utilisateurs et leurs relations
    @Mock
    private UtilisateurService utilisateurService;

    
    //Objet simulé pour récupérer l'identité de l'utilisateur connecté
    @Mock
    private Model model;

    
    // Le contrôleur à tester, avec injection automatique des mocks
    @Mock
    private Authentication authentication;

    
    //Initialisation des mocks avant chaque test
    @InjectMocks
    private RelationController relationController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    
    
    // Test : Affichage de la page ajouter-relation
    @Test
    void testAfficherFormulaireAjoutRelation() {
        
        String vue = relationController.afficherFormulaireAjoutRelation(model, null);
        assertThat(vue).isEqualTo("ajouter-relation");
    }

    
    
    // Test: Ajout de relation avec succès
    @Test
    void testAjouterRelation_Success() {
    
        when(authentication.getName()).thenReturn("utilisateur@email.com");

        String vue = relationController.ajouterRelation("ami@email.com", authentication, model);
        
        verify(utilisateurService).ajouterContact("utilisateur@email.com", "ami@email.com");
        assertThat(vue).isEqualTo("redirect:/ajouter-relation?success");
    }
    
    

    // Test: Ajout de relation échoue (email incorrect ou doublon)
    @Test
    void testAjouterRelation_Echec() {
       
        when(authentication.getName()).thenReturn("utilisateur@email.com");
        doThrow(new RuntimeException("Ce contact est déjà dans votre liste"))
                .when(utilisateurService).ajouterContact("utilisateur@email.com", "ami@email.com");

        String vue = relationController.ajouterRelation("ami@email.com", authentication, model);

        verify(model).addAttribute("erreur", "Ce contact est déjà dans votre liste");
        assertThat(vue).isEqualTo("ajouter-relation");
    }
}

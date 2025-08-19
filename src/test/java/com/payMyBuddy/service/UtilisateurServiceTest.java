package com.payMyBuddy.service;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
 * Tests unitaires de la classe UtilisateurService
 */
class UtilisateurServiceTest {

	
	//Déclaration des dépendances simulées
    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UtilisateurService utilisateurService;

    private Utilisateur utilisateur;

    
    
    //Initialisation avant chaque test
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Active les mocks

        utilisateur = new Utilisateur();
        utilisateur.setEmail("test@email.com");
        utilisateur.setUsername("TestUser");
        utilisateur.setMotDePasse("motdepasse");
    }

    
    
    //Test d'inscription valide
    @Test
    void testInscrire_QuandEmailNonUtilise_AlorsInscriptionReussie() {
        // Arrange
        when(utilisateurRepository.existsByEmail("test@email.com")).thenReturn(false);
        when(passwordEncoder.encode("motdepasse")).thenReturn("motdepasseEncode");

        // Act
        utilisateurService.inscrire(utilisateur);

        // Assert
        assertThat(utilisateur.getMotDePasse()).isEqualTo("motdepasseEncode");
        verify(utilisateurRepository).save(utilisateur);
    }

    
    
    //Test:  échec d'inscription (email déja existant)
    @Test
    void testInscrire_QuandEmailDejaExistant_AlorsException() {
        when(utilisateurRepository.existsByEmail("test@email.com")).thenReturn(true);

        assertThatThrownBy(() -> utilisateurService.inscrire(utilisateur))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Email déjà utilisé");

        verify(utilisateurRepository, never()).save(any());
    }

    
    //Test ajout d’un contact réussi
    @Test
    void testAjouterContact_QuandToutEstValide_AlorsContactAjoute() {
        Utilisateur ami = new Utilisateur();
        ami.setEmail("ami@email.com");

        utilisateur.setContacts(new HashSet<>());

        when(utilisateurRepository.findByEmailIgnoreCase("test@email.com")).thenReturn(Optional.of(utilisateur));
        when(utilisateurRepository.findByEmailIgnoreCase("ami@email.com")).thenReturn(Optional.of(ami));

        utilisateurService.ajouterContact("test@email.com", "ami@email.com");

        assertThat(utilisateur.getContacts()).contains(ami);
        verify(utilisateurRepository).save(utilisateur);
    }

    
    
    //Test cas d'un utilisateur veut ajouter lui meme
    @Test
    void testAjouterContact_QuandEmailIdentique_AlorsException() {
        // Arrange
        String userEmail = "alice@email.com";

        Utilisateur user = new Utilisateur();
        user.setEmail(userEmail);

        when(utilisateurRepository.findByEmailIgnoreCase(userEmail)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThatThrownBy(() -> utilisateurService.ajouterContact(userEmail, userEmail))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Vous ne pouvez pas vous ajouter vous-meme comme contact");
    }

   
    
    //Test : le cas d'ajouter un contact déja existant (echec)
    @Test
    void testAjouterContact_QuandContactDejaAjoute_AlorsException() {
        Utilisateur ami = new Utilisateur();
        ami.setEmail("ami@email.com");

        HashSet<Utilisateur> contacts = new HashSet<>();
        contacts.add(ami);
        utilisateur.setContacts(contacts);

        when(utilisateurRepository.findByEmailIgnoreCase("test@email.com")).thenReturn(Optional.of(utilisateur));
        when(utilisateurRepository.findByEmailIgnoreCase("ami@email.com")).thenReturn(Optional.of(ami));

        assertThatThrownBy(() -> utilisateurService.ajouterContact("test@email.com", "ami@email.com"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Ce contact est déjà dans votre liste");
    }

    
    //Test de mise à jour de profil
    @Test
    void testMettreAJour_QuandUtilisateurExistant_AlorsSaveAppelé() {
        utilisateurService.mettreAJour(utilisateur);
        verify(utilisateurRepository).save(utilisateur);
    }

    
    
    //Test de trouver un utilisateur par son email
    @Test
    void testFindByEmail_QuandUtilisateurExiste_AlorsRetourneUtilisateur() {
        when(utilisateurRepository.findByEmailIgnoreCase("test@email.com")).thenReturn(Optional.of(utilisateur));

        Utilisateur resultat = utilisateurService.findByEmail("test@email.com");

        assertThat(resultat).isEqualTo(utilisateur);
    }

    
    //Test de trouver un utilisateur inexistant (échec)
    @Test
    void testFindByEmail_QuandUtilisateurInexistant_AlorsException() {
        when(utilisateurRepository.findByEmailIgnoreCase("test@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> utilisateurService.findByEmail("test@email.com"))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Utilisateur non trouvé");
    }
}

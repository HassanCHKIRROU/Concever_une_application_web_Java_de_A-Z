package com.payMyBuddy.controller;

import com.payMyBuddy.model.Transaction;
import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.TransactionRepository;
import com.payMyBuddy.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ui.Model;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


/*
 * Classe de test pour le contrôleur TransfertController.
 * Elle teste l’affichage de la page de transfert et la logique de traitement d’un transfert d’argent.
 */

class TransfertControllerTest {
	
    // Mocks des dépendances du contrôleur
    private UtilisateurRepository utilisateurRepository;
    private TransactionRepository transactionRepository;
    private TransfertController transfertController;
    private Principal principal;
    private Model model;
    

    //Initialisation des mocks et du contrôleur avant chaque test
    @BeforeEach
    void setUp() {
        utilisateurRepository = mock(UtilisateurRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        transfertController = new TransfertController(utilisateurRepository, transactionRepository);
        principal = mock(Principal.class);
        model = mock(Model.class);
    }
    

    //Test : Affichage de la page de transfert
    @Test
    void testAfficherPageTransfert_RetourneVueTransfert() {
    
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail("test@email.com");
        utilisateur.setContacts(new HashSet<>());
        List<Transaction> transactions = new ArrayList<>();

        when(principal.getName()).thenReturn("test@email.com");
        when(utilisateurRepository.findByEmailIgnoreCase("test@email.com")).thenReturn(Optional.of(utilisateur));
        when(transactionRepository.findAllByEmetteurOrDestinataireOrderByDateDesc(utilisateur, utilisateur)).thenReturn(transactions);

        
        String vue = transfertController.afficherPageTransfert(model, principal, null);

      
        verify(model).addAttribute("contacts", utilisateur.getContacts());
        verify(model).addAttribute("transactions", transactions);
        verify(model).addAttribute("utilisateur", utilisateur);
        assertThat(vue).isEqualTo("transfert");
    }

    
    //Test vérifie que les soldes sont mis à jour et que la transaction est enregistrée
    @Test
    void testEffectuerTransfert_Succes_Redirection() {
        // Arrange
        Utilisateur emetteur = new Utilisateur();
        emetteur.setEmail("emetteur@email.com");
        emetteur.setSolde(100.0);

        Utilisateur destinataire = new Utilisateur();
        destinataire.setEmail("destinataire@email.com");
        destinataire.setSolde(50.0);

        when(principal.getName()).thenReturn("emetteur@email.com");
        when(utilisateurRepository.findByEmailIgnoreCase("emetteur@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("destinataire@email.com")).thenReturn(Optional.of(destinataire));

        // Act
        String vue = transfertController.effectuerTransfert("destinataire@email.com", "Test paiement", 20.0, principal);

        // Assert
        assertThat(emetteur.getSolde()).isEqualTo(80.0);
        assertThat(destinataire.getSolde()).isEqualTo(70.0);
        verify(utilisateurRepository).save(emetteur);
        verify(utilisateurRepository).save(destinataire);
        verify(transactionRepository).save(any(Transaction.class));
        assertThat(vue).isEqualTo("redirect:/transfert?success");
    }
    
    

    //Test : échec du transfert si le solde est insuffisant
    @Test
    void testEffectuerTransfert_EchecSoldeInsuffisant() {
       
        Utilisateur emetteur = new Utilisateur();
        emetteur.setEmail("emetteur@email.com");
        emetteur.setSolde(10.0);

        Utilisateur destinataire = new Utilisateur();
        destinataire.setEmail("destinataire@email.com");

        when(principal.getName()).thenReturn("emetteur@email.com");
        when(utilisateurRepository.findByEmailIgnoreCase("emetteur@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("destinataire@email.com")).thenReturn(Optional.of(destinataire));

       
        String vue = transfertController.effectuerTransfert("destinataire@email.com", "Test", 50.0, principal);

        
        assertThat(vue).isEqualTo("redirect:/transfert?error=solde");
        verify(utilisateurRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }
    
    
    
    //Test : échec si le destinataire n’existe pas
    @Test
    void testEffectuerTransfert_EchecDestinataireIntrouvable() {
        // Arrange
        Utilisateur emetteur = new Utilisateur();
        emetteur.setEmail("emetteur@email.com");
        emetteur.setSolde(100.0);

        when(principal.getName()).thenReturn("emetteur@email.com");
        when(utilisateurRepository.findByEmailIgnoreCase("emetteur@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("destinataire@email.com")).thenReturn(Optional.empty());

        // Act & Assert
        try {
            transfertController.effectuerTransfert("destinataire@email.com", "Test", 20.0, principal);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Destinataire non trouvé");
        }

        verify(utilisateurRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    
    //Test : Transfert autorisé même si la description est vide
    @Test
    void testEffectuerTransfert_DescriptionVide_Autorisé() {
        // Arrange
        Utilisateur emetteur = new Utilisateur();
        emetteur.setEmail("emetteur@email.com");
        emetteur.setSolde(100.0);

        Utilisateur destinataire = new Utilisateur();
        destinataire.setEmail("destinataire@email.com");
        destinataire.setSolde(50.0);

        when(principal.getName()).thenReturn("emetteur@email.com");
        when(utilisateurRepository.findByEmailIgnoreCase("emetteur@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("destinataire@email.com")).thenReturn(Optional.of(destinataire));

      
        String vue = transfertController.effectuerTransfert("destinataire@email.com", "", 30.0, principal);

        
        assertThat(vue).isEqualTo("redirect:/transfert?success");
        assertThat(emetteur.getSolde()).isEqualTo(70.0);
        assertThat(destinataire.getSolde()).isEqualTo(80.0);
        verify(transactionRepository).save(any());
    }
    
    
    //Test : échec si l’émetteur n’est pas trouvé dans la base
    @Test
    void testEffectuerTransfert_EchecEmetteurIntrouvable() {
     
        when(principal.getName()).thenReturn("inconnu@email.com");
        when(utilisateurRepository.findByEmailIgnoreCase("inconnu@email.com")).thenReturn(Optional.empty());

        
        try {
            transfertController.effectuerTransfert("ami@email.com", "Test", 10.0, principal);
        } catch (RuntimeException e) {
            assertThat(e.getMessage()).isEqualTo("Émetteur non trouvé");
        }

        verify(utilisateurRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }
    
    
   



}

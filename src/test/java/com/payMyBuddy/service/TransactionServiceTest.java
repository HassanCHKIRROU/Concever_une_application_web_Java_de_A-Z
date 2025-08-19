package com.payMyBuddy.service;

import com.payMyBuddy.model.Transaction;
import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.TransactionRepository;
import com.payMyBuddy.repository.UtilisateurRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*; 
import static org.mockito.Mockito.*;              


/*
 * Tests unitaires pour la classe TransactionService
 */
class TransactionServiceTest {

	
    // On simule les dépendances 
    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private TransactionRepository transactionRepository;

    
    
    // On injecte les mocks dans le service à tester
    @InjectMocks
    private TransactionService transactionService;

    
    
    // Deux utilisateurs de test : emetteur et destinataire
    private Utilisateur emetteur;
    private Utilisateur destinataire;

    
    
    @BeforeEach
    void setUp() {
        // Active les annotations @Mock et @InjectMocks
        MockitoAnnotations.openMocks(this);

        // Création d’un émetteur avec un solde initial
        emetteur = new Utilisateur();
        emetteur.setEmail("alice@email.com");
        emetteur.setSolde(1000.0);

        // Création d’un destinataire
        destinataire = new Utilisateur();
        destinataire.setEmail("bob@email.com");
        destinataire.setSolde(500.0);
    }
    
    

    //Test: cas de transfert reussi
    @Test
    void testEffectuerTransfert_QuandToutEstValide_AlorsMajDesSoldesEtTransactionEnregistree() {
        // Arrange
        when(utilisateurRepository.findByEmailIgnoreCase("alice@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("bob@email.com")).thenReturn(Optional.of(destinataire));

        // Act
        transactionService.effectuerTransfert("alice@email.com", "bob@email.com", 200.0, "test");

        // Assert
        assertThat(emetteur.getSolde()).isEqualTo(800.0);
        assertThat(destinataire.getSolde()).isEqualTo(700.0);
        verify(transactionRepository).save(any(Transaction.class)); // Vérifie que la transaction a été sauvegardée
    }

    
    
    //Test: cas d'échec de transfert (emetteur introuvable)
    @Test
    void testEffectuerTransfert_EmetteurIntrouvable_AlorsException() {
        when(utilisateurRepository.findByEmailIgnoreCase("alice@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> {
            transactionService.effectuerTransfert("alice@email.com", "bob@email.com", 100.0, "test");
        }).isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Emetteur non trouvé");
    }

    
    
    //Test: cas d'échec de transfert (destinataire introuvale)
    @Test
    void testEffectuerTransfert_DestinataireIntrouvable_AlorsException() {
        when(utilisateurRepository.findByEmailIgnoreCase("alice@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("bob@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> {
            transactionService.effectuerTransfert("alice@email.com", "bob@email.com", 100.0, "test");
        }).isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Destinataire non trouvé");
    }

    
    
    //Test: échec de transfert (solde insuffisant)
    @Test
    void testEffectuerTransfert_SoldeInsuffisant_AlorsException() {
        emetteur.setSolde(50.0); // Solde trop faible

        when(utilisateurRepository.findByEmailIgnoreCase("alice@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("bob@email.com")).thenReturn(Optional.of(destinataire));

        assertThatThrownBy(() -> {
            transactionService.effectuerTransfert("alice@email.com", "bob@email.com", 200.0, "test");
        }).isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Solde insuffisant");
    }

    
    
    //Test: echec de transfert (montant négatif)
    @Test
    void testEffectuerTransfert_MontantNegatif_AlorsException() {
        when(utilisateurRepository.findByEmailIgnoreCase("alice@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("bob@email.com")).thenReturn(Optional.of(destinataire));

        assertThatThrownBy(() -> {
            transactionService.effectuerTransfert("alice@email.com", "bob@email.com", -100.0, "test");
        }).isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Le montant doit etre superieur à 0");
    }
    
    @Test
    void testEffectuerTransfert_MontantEgalZero_AlorsException() {
        when(utilisateurRepository.findByEmailIgnoreCase("alice@email.com")).thenReturn(Optional.of(emetteur));
        when(utilisateurRepository.findByEmailIgnoreCase("bob@email.com")).thenReturn(Optional.of(destinataire));

        assertThatThrownBy(() -> {
            transactionService.effectuerTransfert("alice@email.com", "bob@email.com", 0.0, "test");
        }).isInstanceOf(RuntimeException.class)
          .hasMessageContaining("Le montant doit etre superieur à 0");
    }
}

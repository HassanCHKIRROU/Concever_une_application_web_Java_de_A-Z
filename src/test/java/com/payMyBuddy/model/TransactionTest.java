package com.payMyBuddy.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;


/*
 *  Classe de test unitaire pour l'entité Transaction
 */
class TransactionTest {

	
	//teste les getters et setters de la classe Transaction
    @Test
    void testSettersAndGetters() {
        // Arrange
        Transaction transaction = new Transaction();
        Utilisateur emetteur = new Utilisateur();
        emetteur.setEmail("emetteur@email.com");

        Utilisateur destinataire = new Utilisateur();
        destinataire.setEmail("destinataire@email.com");

        LocalDateTime now = LocalDateTime.now();

        // Act
        transaction.setId(1L);
        transaction.setMontant(50.0);
        transaction.setDescription("Paiement test");
        transaction.setDate(now);
        transaction.setEmetteur(emetteur);
        transaction.setDestinataire(destinataire);

        // Assert
        assertThat(transaction.getId()).isEqualTo(1L);
        assertThat(transaction.getMontant()).isEqualTo(50.0);
        assertThat(transaction.getDescription()).isEqualTo("Paiement test");
        assertThat(transaction.getDate()).isEqualTo(now);
        assertThat(transaction.getEmetteur()).isEqualTo(emetteur);
        assertThat(transaction.getDestinataire()).isEqualTo(destinataire);
    }
}

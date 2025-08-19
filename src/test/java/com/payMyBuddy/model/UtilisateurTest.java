package com.payMyBuddy.model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;


/*
 *  Classe de test unitaire pour la classe modèle Utilisateur
 */
class UtilisateurTest {

	
	//Test du constructeur avec paramètres
    @Test
    void testConstructeurAvecParametres() {
        Utilisateur user = new Utilisateur(1L, "test@email.com", "pass123", 100.0, "TestUser");

        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getEmail()).isEqualTo("test@email.com");
        assertThat(user.getMotDePasse()).isEqualTo("pass123");
        assertThat(user.getSolde()).isEqualTo(100.0);
        assertThat(user.getUsername()).isEqualTo("TestUser");
    }

    
    //test des getters et setters
    @Test
    void testSettersEtGetters() {
        Utilisateur user = new Utilisateur();

        user.setId(2L);
        user.setEmail("new@email.com");
        user.setMotDePasse("newpass");
        user.setSolde(200.0);
        user.setUsername("NewUser");

        assertThat(user.getId()).isEqualTo(2L);
        assertThat(user.getEmail()).isEqualTo("new@email.com");
        assertThat(user.getMotDePasse()).isEqualTo("newpass");
        assertThat(user.getSolde()).isEqualTo(200.0);
        assertThat(user.getUsername()).isEqualTo("NewUser");
    }

    
    //Test des contacts (relations d’amitié)
    @Test
    void testAjouterEtLireContacts() {
        Utilisateur user1 = new Utilisateur();
        user1.setEmail("user1@email.com");

        Utilisateur user2 = new Utilisateur();
        user2.setEmail("user2@email.com");

        Set<Utilisateur> contacts = new HashSet<>();
        contacts.add(user2);

        user1.setContacts(contacts);

        assertThat(user1.getContacts()).contains(user2);
    }

    
    //Test des transactions de l’utilisateur
    @Test
    void testSetTransactions() {
        Utilisateur user = new Utilisateur();
        Transaction transaction = new Transaction();
        user.setTransactions(List.of(transaction));

        assertThat(user.getTransactions()).hasSize(1);
        assertThat(user.getTransactions().get(0)).isEqualTo(transaction);
    }
}

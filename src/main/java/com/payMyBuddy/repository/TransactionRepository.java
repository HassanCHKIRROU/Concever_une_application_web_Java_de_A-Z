package com.payMyBuddy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payMyBuddy.model.Transaction;
import com.payMyBuddy.model.Utilisateur;

import java.util.List;


/*
 * Interface permettant d’accéder aux données des transactions dans la base de données.
 * Hérite de JpaRepository pour bénéficier des opérations CRUD de base (create, read, update, delete).
 */
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
	
	 /*
     * Recherche toutes les transactions où l'utilisateur est soit l'émetteur soit le destinataire.
     * Les transactions sont retournées triées par date de manière décroissante (les plus récentes d'abord).
     * Cette méthode est utilisée pour afficher l’historique des transferts d’un utilisateur.
     * 
     * @param emetteur     l'utilisateur qui a émis la transaction
     * @param destinataire l'utilisateur qui a reçu la transaction
     * @return une liste des transactions classées de la plus récente à la plus ancienne
     */
    List<Transaction> findAllByEmetteurOrDestinataireOrderByDateDesc(
    		Utilisateur emetteur, 
    		Utilisateur destinataire
    		);
}
package com.payMyBuddy.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.payMyBuddy.model.Transaction;
import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.TransactionRepository;
import com.payMyBuddy.repository.UtilisateurRepository;


/*
 *  Service chargé de la logique métier liée aux transferts d'argent entre utilisateurs.
 * Cette classe assure la validation, la mise à jour des soldes, et l'enregistrement de la transaction dans la base de données.
 */
@Service
public class TransactionService {
	
    private final TransactionRepository transactionRepository;
    private final UtilisateurRepository utilisateurRepository;

    
    //Constructeur avec injection des dépendances.
    public TransactionService(TransactionRepository transactionRepository, UtilisateurRepository utilisateurRepository) {
        this.transactionRepository = transactionRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    
    
    
    //Effectue un transfert d'argent entre deux utilisateurs.
    @Transactional
    public void effectuerTransfert(String emailEmetteur, String emailDestinataire, double montant, String description) {
    	
    	//Recherche de l'emetteur
        Utilisateur emetteur = utilisateurRepository.findByEmailIgnoreCase(emailEmetteur)
            .orElseThrow(() -> new RuntimeException("Emetteur non trouvé"));
        
        //Recherche de destinataire
        Utilisateur destinataire = utilisateurRepository.findByEmailIgnoreCase(emailDestinataire)
            .orElseThrow(() -> new RuntimeException("Destinataire non trouvé"));
        
        //Vérifie que le solde est suffisant
        if (emetteur.getSolde() < montant) {
            throw new RuntimeException("Solde insuffisant");
        }
        
        //Vérifie que le montant est positif
        if (montant < 0 || montant==0) {
        	throw new RuntimeException("Le montant doit etre superieur à 0");
        }
        
        
        //Mise à jour des soldes
        emetteur.setSolde(emetteur.getSolde() - montant);
        destinataire.setSolde(destinataire.getSolde() + montant);
        
        //Création et sauvgarde de la transaction
        Transaction transaction = new Transaction();
        transaction.setEmetteur(emetteur);
        transaction.setDestinataire(destinataire);
        transaction.setMontant(montant);
        transaction.setDescription(description);
        transaction.setDate(LocalDateTime.now());
        
        transactionRepository.save(transaction);
    }
}
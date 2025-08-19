package com.payMyBuddy.controller;

import com.payMyBuddy.model.Transaction;
import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.TransactionRepository;
import com.payMyBuddy.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;


/*
 * Ce contrôleur gère l’affichage et le traitement des transferts d’argent.
 */
@Controller
@RequestMapping("/transfert")

public class TransfertController {
	
	private final UtilisateurRepository utilisateurRepository;
    private final TransactionRepository transactionRepository;

    
    //Constructeur
    public TransfertController(UtilisateurRepository utilisateurRepository, TransactionRepository transactionRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.transactionRepository = transactionRepository;
    }

    
    //Methode qui prépare les données nécessaires à l’affichage (contacts, historique…)
    @GetMapping
    public String afficherPageTransfert(Model model, Principal principal, HttpServletRequest request) {
        Utilisateur emetteur = utilisateurRepository.findByEmailIgnoreCase(principal.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Set<Utilisateur> contacts = emetteur.getContacts();
        List<Transaction> transactions = transactionRepository
                .findAllByEmetteurOrDestinataireOrderByDateDesc(emetteur, emetteur);

        model.addAttribute("contacts", contacts);
        model.addAttribute("transactions", transactions);
        model.addAttribute("utilisateur", emetteur);
        
        return "transfert";
    }

    
    
    //Traitement du formulaire de transfert
    @PostMapping
    public String effectuerTransfert(@RequestParam String destinataireEmail,
                                     @RequestParam String description,
                                     @RequestParam double montant,
                                     Principal principal) {

        Utilisateur emetteur = utilisateurRepository.findByEmailIgnoreCase(principal.getName())
                .orElseThrow(() -> new RuntimeException("Émetteur non trouvé"));

        Utilisateur destinataire = utilisateurRepository.findByEmailIgnoreCase(destinataireEmail)
                .orElseThrow(() -> new RuntimeException("Destinataire non trouvé"));

        if (emetteur.getSolde() < montant) {
            return "redirect:/transfert?error=solde";
        }
        
        if (montant==0) {
            return "redirect:/transfert?error=montant";
        }
            
        

        emetteur.setSolde(emetteur.getSolde() - montant);
        destinataire.setSolde(destinataire.getSolde() + montant);

        Transaction transaction = new Transaction();
        transaction.setEmetteur(emetteur);
        transaction.setDestinataire(destinataire);
        transaction.setMontant(montant);
        transaction.setDescription(description);
        transaction.setDate(LocalDateTime.now());

        utilisateurRepository.save(emetteur);
        utilisateurRepository.save(destinataire);
        transactionRepository.save(transaction);

        return "redirect:/transfert?success";
    }

}

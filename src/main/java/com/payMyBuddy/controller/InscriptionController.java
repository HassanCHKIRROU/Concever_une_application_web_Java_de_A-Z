package com.payMyBuddy.controller;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.service.UtilisateurService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.web.csrf.CsrfToken;

/*
 * Contrôleur responsable de l'inscription des nouveaux utilisateurs.
 */
@Controller
public class InscriptionController {

    private final UtilisateurService utilisateurService;

    
    // Constructeur pour injecter le service d'inscription.
     
    public InscriptionController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

   
    //Affiche le formulaire d'inscription (GET).

    @GetMapping("/inscription")
    public String afficherFormulaireInscription(HttpServletRequest request, Model model) {
    	
    	// Si l'utilisateur est déjà connecté, on le redirige vers /profil
       
        	if (request.getUserPrincipal() != null) {
            return "redirect:/profil";
        }
        return "inscription"; // retourne la page inscription.html
    }
    
    

   
      //Traite les données du formulaire d'inscription (POST).
     @PostMapping("/inscription")
    public String inscrireUtilisateur(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password) {
        
        // Création d’un nouvel objet utilisateur à partir des champs du formulaire
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(username);
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(password); 
        utilisateur.setSolde(500.0);  // Donner un solde iniale à chaque nouveau utilisateur
       
        try {
            utilisateurService.inscrire(utilisateur);
        } catch (RuntimeException e) {
        	
        	e.printStackTrace();
        	
            return "redirect:/inscription?error=" + e.getMessage().replace(" ", "%20");
        }

        return "redirect:/connexion?inscription=success";
    }
    
}

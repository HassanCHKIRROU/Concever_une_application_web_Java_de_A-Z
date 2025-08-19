package com.payMyBuddy.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.payMyBuddy.service.UtilisateurService;

import jakarta.servlet.http.HttpServletRequest;


/*
 * gère les relations entre utilisateurs : affichage du formulaire d’ajout, et traitement du formulaire.
 */
@Controller
public class RelationController {
	
	private final UtilisateurService utilisateurService;
	
	 public RelationController(UtilisateurService utilisateurService) {
	        this.utilisateurService = utilisateurService;
	    }
	 
	 
	 // affichage de la page d'ajout
	  @GetMapping("/ajouter-relation")
	    public String afficherFormulaireAjoutRelation(Model model, HttpServletRequest request) {
	        
	        return "ajouter-relation"; 
	    }
	  
	  
	 
	 // traitement du formulaire d'ajout
     @PostMapping("/ajouter")
	 public String ajouterRelation(@RequestParam("friendEmail") String friendEmail, 
	                               Authentication authentication, 
	                               Model model) {
	     String email = authentication.getName();
	     try {
	         utilisateurService.ajouterContact(email, friendEmail);
	         return "redirect:/ajouter-relation?success";
	     } catch (Exception e) {
	         model.addAttribute("erreur", e.getMessage());
	         return "ajouter-relation";
	     }
	 }
    
}

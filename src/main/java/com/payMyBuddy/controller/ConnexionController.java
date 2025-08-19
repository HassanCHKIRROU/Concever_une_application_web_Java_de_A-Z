package com.payMyBuddy.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * Cette classe est un contrôleur qui gère l’interface de connexion
 */

@Controller
public class ConnexionController {

	
	//méthode répond à l’URL /connexion quand un utilisateur ouvre la page de connexion via une requête GET
	
    @GetMapping("/connexion")
    public String afficherConnexion(HttpServletRequest request, Model model) {
        
        return "connexion";
    }
}

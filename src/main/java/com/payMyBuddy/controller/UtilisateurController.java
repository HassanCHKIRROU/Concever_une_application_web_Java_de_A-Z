package com.payMyBuddy.controller;

import com.payMyBuddy.model.Utilisateur;
import com.payMyBuddy.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.web.csrf.CsrfToken;

import java.security.Principal;


/*
 * Le contrôleur gère les fonctions liées au profil utilisateur : affichage et mise à jour.
 */
@Controller
public class UtilisateurController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    
    //Constructeur utilisé pour l’injection automatique des dépendances grâce à @Autowired
    @Autowired
    public UtilisateurController(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    
    
    // Affiche la vue profil et injecte les données de l'utilisateur 
    @GetMapping("/profil")
    public String afficherProfil(Model model, Principal principal, HttpServletRequest request) {
        String email = principal.getName();
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        model.addAttribute("utilisateur", utilisateur);

        return "profil";
    }

   
    
    //Mise à jour du profil
    @PostMapping("/profil/update")
    public String modifierProfil(@RequestParam("username") String username,
                                  @RequestParam("email") String email,
                                  @RequestParam("newPassword") String newPassword,
                                  Principal principal) {

        String ancienEmail = principal.getName();
        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(ancienEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        utilisateur.setUsername(username);
        utilisateur.setEmail(email);

        // Si le champ mot de passe n’est pas vide, le mettre à jour
        if (newPassword != null && !newPassword.isBlank()) {
            utilisateur.setMotDePasse(passwordEncoder.encode(newPassword));
        }

        utilisateurRepository.save(utilisateur);
        return "redirect:/profil?success";
    }
}

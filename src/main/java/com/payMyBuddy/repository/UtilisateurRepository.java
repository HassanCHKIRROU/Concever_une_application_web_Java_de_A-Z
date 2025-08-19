package com.payMyBuddy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.payMyBuddy.model.Utilisateur;

import java.util.Optional;


/*
 * Interface de gestion des accès à la table des utilisateurs.
 * Hérite de JpaRepository pour bénéficier automatiquement des opérations CRUD
 * (Create, Read, Update, Delete) sur l'entité {@link Utilisateur}.
 * Cette interface définit également des méthodes de recherche personnalisées.
 */

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
	
	
	//Recherche un utilisateur par son email sans tenir compte de la casse.
	Optional<Utilisateur> findByEmailIgnoreCase(String email);
	
	
    // Vérifie si un utilisateur existe déjà dans la base de données avec l’e-mail spécifié
    boolean existsByEmail(String email);
    
    Optional<Utilisateur> findByEmail(String email);
}
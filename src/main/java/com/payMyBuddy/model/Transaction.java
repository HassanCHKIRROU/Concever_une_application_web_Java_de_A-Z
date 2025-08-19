package com.payMyBuddy.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
 * Cette classe est une entité JPA. Elle correspond à une table nommée transactions dans la base de données
 */
@Entity
@Table(name = "transactions")
public class Transaction {
	
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    
    //emetteur : utilisateur qui envoie l’argent.
    @ManyToOne
    @JoinColumn(name = "emetteur_id", nullable= false) 
    private Utilisateur emetteur;
    
    
    //destinataire : utilisateur qui reçoit l’argent.
    @ManyToOne
    @JoinColumn(name = "destinataire_id", nullable= false)
    private Utilisateur destinataire;
    
    
    private double montant;
    private String description;
    private LocalDateTime date = LocalDateTime.now();
    
    
    
    //Constructeur avec parametres
    public Transaction(Long id, Utilisateur emetteur, Utilisateur destinataire, double montant, String description,
			LocalDateTime date) {
		
		this.id = id;
		this.emetteur = emetteur;
		this.destinataire = destinataire;
		this.montant = montant;
		this.description = description;
		this.date = date;
	}
    
    
    //Consrtructeur sans parametre
    public Transaction() {
		
	}


	// Getters et Setters
    public Utilisateur getEmetteur() { 
    	return emetteur; 
    	}
    
	public void setEmetteur(Utilisateur emetteur) {
    	this.emetteur = emetteur;
    	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Utilisateur getDestinataire() {
		return destinataire;
	}
	public void setDestinataire(Utilisateur destinataire) {
		this.destinataire = destinataire;
	}
	public double getMontant() {
		return montant;
	}
	public void setMontant(double montant) {
		this.montant = montant;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public LocalDateTime getDate() {
		return date;
	}
	public void setDate(LocalDateTime date) {
		this.date = date;
	}
    
}
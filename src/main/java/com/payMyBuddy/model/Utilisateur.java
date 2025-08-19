package com.payMyBuddy.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


/*
 * Cette classe est une entité JPA. Elle correspond à une table nommée utilisateurs dans la base de données
 */
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

	
	//Identifiant unique de l'utilisateur.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Adresse email de l'utilisateur.
    @NotBlank
    @Email
    @Column(unique = true, nullable = false)
    private String email;

    
    @NotBlank
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;

    private double solde = 0.0;

    @NotBlank
    private String username;

    @OneToMany(mappedBy = "emetteur")
    private List<Transaction> transactions;

    
    // relation ManyToMany auto-référencée avec fetch LAZY et cascade PERSIST uniquement
    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinTable(
        name = "contacts_utilisateurs",
        joinColumns = @JoinColumn(name = "utilisateur_id"),
        inverseJoinColumns = @JoinColumn(name = "contact_id")
    )
    private Set<Utilisateur> contacts = new HashSet<>();

    
    // Constructeur sans parametres
    public Utilisateur() {
    }

    
    //Constructeur avec parametres
    public Utilisateur(Long id, String email, String motDePasse, double solde, String username) {
        this.id = id;
        this.email = email;
        this.motDePasse = motDePasse;
        this.solde = solde;
        this.username = username;
    }

    //Getters / Setters 
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public Set<Utilisateur> getContacts() {
        return contacts;
    }

    public void setContacts(Set<Utilisateur> contacts) {
        this.contacts = contacts;
    }
}

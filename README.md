## Modele Physique de Donnees (MPD)

Ce projet utilise une base de données relationnelle conçue à partir du modèle suivant :

# Description

- Le modèle comporte :**3 tables principales** 
  - `user` : stocke les informations personnelles des utilisateurs (nom, email, mot de passe, solde, etc.)
  - `transaction` : enregistre les transferts d’argent entre utilisateurs (émetteur, destinataire, montant, date, description)
  - `user_connection` : gère les relations entre utilisateurs (amis, contacts)

- Les **liens entre les tables** sont gérés par des clés étrangères :
  - `transaction.sender_id` et `transaction.receiver_id` sont des clés étrangères vers `user.id`
  - `user_connection.user_id` et `user_connection.friend_id` sont aussi des références vers `user.id`

# Schéma du MPD

Voici le schéma physique de la base de données (MPD) :

[MPD](images/MPD.PNG)   (images/MPD.PNG)








## Scripts SQL de base de données

Le fichier `data.sql` contient les instructions de création de la base de données :

- Création des tables `user`, `transaction`, `user_connection`.
- Définition des clés primaires et étrangères.
- Contraintes d’unicité sur l’email.

Le fichier est situé dans le répertoire racine du projet : `data.sql`.








##  Couche DAL (Data Access Layer) avec gestion des transactions

Le projet utilise Spring Data JPA pour l’accès aux données via :

- `UtilisateurRepository.java`
- `TransactionRepository.java`

La gestion des transactions est assurée avec l’annotation `@Transactional` dans les services.  
Cela permet :
  - Commit automatique si tout réussit
  - Rollback automatique si une erreur survient

Cela garantit l’intégrité des données lors des transferts d'argent.








##  Connexion sécurisée à la base de données

La configuration est définie dans `application.properties` :

Les mots de passe des utilisateurs sont **encodés avec BCrypt**.  
L’authentification est assurée par Spring Security.








## Interface Web (basée sur les maquettes)

L’interface utilisateur est basée sur les maquettes et comprend les pages :
- `connexion.html`
- `inscription.html`
- `profil.html`
- `ajouter-relation.html`
- `transfert.html`

Elles utilisent :
- **Thymeleaf** pour lier les données
- **CSS personnalisé** pour respecter les styles
- **HTML** pour créer les vues.

Toutes les pages interagissent avec les services via les contrôleurs, qui exploitent la couche DAL.








## Technologies utilisées

- Java 21
- Spring Boot 3
- Spring Data JPA
- Spring Security
- Thymeleaf
- MySQL
- HTML5 / CSS3


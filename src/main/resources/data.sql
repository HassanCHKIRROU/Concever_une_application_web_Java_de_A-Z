-- Table utilisateurs
CREATE TABLE `utilisateurs` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(100) NOT NULL,
  `mot_de_passe` VARCHAR(255) NOT NULL,
  `solde` DOUBLE NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `idx_email` (`email`)
) ENGINE=InnoDB;



-- Table transactions
CREATE TABLE `transactions` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `emetteur_id` BIGINT NOT NULL,
  `destinataire_id` BIGINT NOT NULL,
  `description` TEXT,
  `montant` DOUBLE NOT NULL,
  `date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_emetteur` (`emetteur_id`),
  INDEX `idx_destinataire` (`destinataire_id`),
  INDEX `idx_date` (`date`),
  CONSTRAINT `fk_emetteur` FOREIGN KEY (`emetteur_id`) REFERENCES `utilisateurs` (`id`),
  CONSTRAINT `fk_destinataire` FOREIGN KEY (`destinataire_id`) REFERENCES `utilisateurs` (`id`)
) ENGINE=InnoDB;



-- Table contacts
CREATE TABLE `contacts_utilisateurs` (
  `utilisateur_id` BIGINT NOT NULL,
  `contact_id` BIGINT NOT NULL,
  PRIMARY KEY (`utilisateur_id`, `contact_id`),
  INDEX `idx_utilisateur` (`utilisateur_id`),
  INDEX `idx_contact` (`contact_id`),
  CONSTRAINT `fk_utilisateur` FOREIGN KEY (`utilisateur_id`) REFERENCES `utilisateurs` (`id`),
  CONSTRAINT `fk_contact` FOREIGN KEY (`contact_id`) REFERENCES `utilisateurs` (`id`)
) ENGINE=InnoDB;



-- Trigger reste identique
DELIMITER //
CREATE TRIGGER `prevenir_auto_connexion`
BEFORE INSERT ON `contacts_utilisateurs`
FOR EACH ROW
BEGIN
    IF NEW.utilisateur_id = NEW.contact_id THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un utilisateur ne peut pas être son propre contact';
    END IF;
END//
DELIMITER ;
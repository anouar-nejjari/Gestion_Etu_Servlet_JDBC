CREATE DATABASE IF NOT EXISTS gestion_etudiants CHARACTER SET utf8mb4;
USE gestion_etudiants;

CREATE TABLE IF NOT EXISTS etudiant (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    email VARCHAR(100)
);

INSERT INTO etudiant (nom, prenom, email) VALUES
('Alami', 'Sara', 'sara@mail.com'),
('Bennani', 'Omar', 'omar@mail.com');

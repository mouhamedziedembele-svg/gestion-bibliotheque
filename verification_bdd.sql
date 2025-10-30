-- ================================================================
-- Script SQL de vérification de la base de données
-- Application : Bibliothèque
-- ================================================================

-- ----------------------------------------------------------------
-- 1. VÉRIFIER LA CONNEXION ET LA BASE DE DONNÉES
-- ----------------------------------------------------------------

-- Afficher toutes les bases de données
SHOW DATABASES;

-- Utiliser la base de données de l'application
USE bibliotheque_db;

-- Afficher le nom de la base de données actuelle
SELECT DATABASE();

-- ----------------------------------------------------------------
-- 2. VÉRIFIER LES TABLES
-- ----------------------------------------------------------------

-- Lister toutes les tables
SHOW TABLES;

-- Résultat attendu :
-- +---------------------------+
-- | Tables_in_bibliotheque_db |
-- +---------------------------+
-- | auteurs                   |
-- | emprunts                  |
-- | livres                    |
-- | utilisateurs              |
-- +---------------------------+

-- ----------------------------------------------------------------
-- 3. VÉRIFIER LA STRUCTURE DES TABLES
-- ----------------------------------------------------------------

-- Structure de la table utilisateurs
DESCRIBE utilisateurs;

-- Structure de la table auteurs
DESCRIBE auteurs;

-- Structure de la table livres
DESCRIBE livres;

-- Structure de la table emprunts
DESCRIBE emprunts;

-- ----------------------------------------------------------------
-- 4. COMPTER LES ENREGISTREMENTS
-- ----------------------------------------------------------------

SELECT 
    'UTILISATEURS' AS Table_Name,
    COUNT(*) AS Nombre_Enregistrements
FROM utilisateurs

UNION ALL

SELECT 
    'AUTEURS' AS Table_Name,
    COUNT(*) AS Nombre_Enregistrements
FROM auteurs

UNION ALL

SELECT 
    'LIVRES' AS Table_Name,
    COUNT(*) AS Nombre_Enregistrements
FROM livres

UNION ALL

SELECT 
    'EMPRUNTS' AS Table_Name,
    COUNT(*) AS Nombre_Enregistrements
FROM emprunts;

-- ----------------------------------------------------------------
-- 5. VÉRIFIER LES UTILISATEURS
-- ----------------------------------------------------------------

-- Afficher tous les utilisateurs
SELECT 
    id,
    nom,
    prenom,
    email,
    role,
    actif,
    DATE_FORMAT(date_creation, '%d/%m/%Y %H:%i') AS date_creation
FROM utilisateurs
ORDER BY date_creation DESC;

-- Compter les utilisateurs par rôle
SELECT 
    role,
    COUNT(*) AS nombre,
    SUM(CASE WHEN actif = 1 THEN 1 ELSE 0 END) AS actifs,
    SUM(CASE WHEN actif = 0 THEN 1 ELSE 0 END) AS inactifs
FROM utilisateurs
GROUP BY role;

-- ----------------------------------------------------------------
-- 6. VÉRIFIER LES AUTEURS
-- ----------------------------------------------------------------

-- Afficher tous les auteurs
SELECT 
    id,
    nom,
    prenom,
    nationalite,
    DATE_FORMAT(date_naissance, '%d/%m/%Y') AS date_naissance
FROM auteurs
ORDER BY nom, prenom;

-- Compter les livres par auteur
SELECT 
    a.id,
    CONCAT(a.prenom, ' ', a.nom) AS auteur,
    COUNT(l.id) AS nombre_livres
FROM auteurs a
LEFT JOIN livres l ON a.id = l.auteur_id
GROUP BY a.id, a.nom, a.prenom
ORDER BY nombre_livres DESC;

-- ----------------------------------------------------------------
-- 7. VÉRIFIER LES LIVRES
-- ----------------------------------------------------------------

-- Afficher tous les livres
SELECT 
    l.id,
    l.titre,
    l.isbn,
    CONCAT(a.prenom, ' ', a.nom) AS auteur,
    l.quantite_disponible,
    l.annee_publication
FROM livres l
JOIN auteurs a ON l.auteur_id = a.id
ORDER BY l.titre;

-- Livres disponibles
SELECT 
    l.id,
    l.titre,
    CONCAT(a.prenom, ' ', a.nom) AS auteur,
    l.quantite_disponible
FROM livres l
JOIN auteurs a ON l.auteur_id = a.id
WHERE l.quantite_disponible > 0
ORDER BY l.titre;

-- Livres non disponibles
SELECT 
    l.id,
    l.titre,
    CONCAT(a.prenom, ' ', a.nom) AS auteur,
    l.quantite_disponible
FROM livres l
JOIN auteurs a ON l.auteur_id = a.id
WHERE l.quantite_disponible = 0
ORDER BY l.titre;

-- ----------------------------------------------------------------
-- 8. VÉRIFIER LES EMPRUNTS
-- ----------------------------------------------------------------

-- Afficher tous les emprunts
SELECT 
    e.id,
    CONCAT(u.prenom, ' ', u.nom) AS utilisateur,
    l.titre AS livre,
    DATE_FORMAT(e.date_emprunt, '%d/%m/%Y') AS date_emprunt,
    DATE_FORMAT(e.date_retour_prevue, '%d/%m/%Y') AS date_retour_prevue,
    DATE_FORMAT(e.date_retour_effective, '%d/%m/%Y') AS date_retour_effective,
    e.statut,
    CASE 
        WHEN e.date_retour_effective IS NULL AND CURDATE() > e.date_retour_prevue THEN 'OUI'
        ELSE 'NON'
    END AS en_retard
FROM emprunts e
JOIN utilisateurs u ON e.utilisateur_id = u.id
JOIN livres l ON e.livre_id = l.id
ORDER BY e.date_emprunt DESC;

-- Emprunts en cours
SELECT 
    e.id,
    CONCAT(u.prenom, ' ', u.nom) AS utilisateur,
    l.titre AS livre,
    DATE_FORMAT(e.date_emprunt, '%d/%m/%Y') AS date_emprunt,
    DATE_FORMAT(e.date_retour_prevue, '%d/%m/%Y') AS date_retour_prevue,
    DATEDIFF(e.date_retour_prevue, CURDATE()) AS jours_restants
FROM emprunts e
JOIN utilisateurs u ON e.utilisateur_id = u.id
JOIN livres l ON e.livre_id = l.id
WHERE e.statut = 'EN_COURS'
ORDER BY e.date_retour_prevue;

-- Emprunts en retard
SELECT 
    e.id,
    CONCAT(u.prenom, ' ', u.nom) AS utilisateur,
    u.email,
    l.titre AS livre,
    DATE_FORMAT(e.date_emprunt, '%d/%m/%Y') AS date_emprunt,
    DATE_FORMAT(e.date_retour_prevue, '%d/%m/%Y') AS date_retour_prevue,
    DATEDIFF(CURDATE(), e.date_retour_prevue) AS jours_retard
FROM emprunts e
JOIN utilisateurs u ON e.utilisateur_id = u.id
JOIN livres l ON e.livre_id = l.id
WHERE e.date_retour_effective IS NULL 
  AND CURDATE() > e.date_retour_prevue
ORDER BY jours_retard DESC;

-- Statistiques des emprunts par statut
SELECT 
    statut,
    COUNT(*) AS nombre
FROM emprunts
GROUP BY statut;

-- ----------------------------------------------------------------
-- 9. STATISTIQUES GLOBALES
-- ----------------------------------------------------------------

-- Vue d'ensemble complète
SELECT 
    'Total Utilisateurs' AS Statistique,
    COUNT(*) AS Valeur
FROM utilisateurs

UNION ALL

SELECT 
    'Utilisateurs Actifs',
    COUNT(*)
FROM utilisateurs
WHERE actif = 1

UNION ALL

SELECT 
    'Total Auteurs',
    COUNT(*)
FROM auteurs

UNION ALL

SELECT 
    'Total Livres',
    COUNT(*)
FROM livres

UNION ALL

SELECT 
    'Livres Disponibles',
    SUM(quantite_disponible)
FROM livres

UNION ALL

SELECT 
    'Total Emprunts',
    COUNT(*)
FROM emprunts

UNION ALL

SELECT 
    'Emprunts En Cours',
    COUNT(*)
FROM emprunts
WHERE statut = 'EN_COURS'

UNION ALL

SELECT 
    'Emprunts En Retard',
    COUNT(*)
FROM emprunts
WHERE date_retour_effective IS NULL 
  AND CURDATE() > date_retour_prevue

UNION ALL

SELECT 
    'Emprunts Retournés',
    COUNT(*)
FROM emprunts
WHERE statut = 'RETOURNE';

-- ----------------------------------------------------------------
-- 10. VÉRIFIER LES CONTRAINTES ET RELATIONS
-- ----------------------------------------------------------------

-- Vérifier les clés étrangères
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'bibliotheque_db'
  AND REFERENCED_TABLE_NAME IS NOT NULL;

-- ----------------------------------------------------------------
-- 11. VÉRIFIER L'INTÉGRITÉ DES DONNÉES
-- ----------------------------------------------------------------

-- Livres sans auteur (ne devrait pas exister)
SELECT 
    l.id,
    l.titre,
    l.auteur_id
FROM livres l
LEFT JOIN auteurs a ON l.auteur_id = a.id
WHERE a.id IS NULL;

-- Emprunts sans utilisateur (ne devrait pas exister)
SELECT 
    e.id,
    e.utilisateur_id
FROM emprunts e
LEFT JOIN utilisateurs u ON e.utilisateur_id = u.id
WHERE u.id IS NULL;

-- Emprunts sans livre (ne devrait pas exister)
SELECT 
    e.id,
    e.livre_id
FROM emprunts e
LEFT JOIN livres l ON e.livre_id = l.id
WHERE l.id IS NULL;

-- ----------------------------------------------------------------
-- 12. REQUÊTES AVANCÉES
-- ----------------------------------------------------------------

-- Top 5 des utilisateurs avec le plus d'emprunts
SELECT 
    u.id,
    CONCAT(u.prenom, ' ', u.nom) AS utilisateur,
    u.email,
    COUNT(e.id) AS total_emprunts,
    SUM(CASE WHEN e.statut = 'EN_COURS' THEN 1 ELSE 0 END) AS emprunts_en_cours
FROM utilisateurs u
LEFT JOIN emprunts e ON u.id = e.utilisateur_id
GROUP BY u.id, u.nom, u.prenom, u.email
ORDER BY total_emprunts DESC
LIMIT 5;

-- Top 5 des livres les plus empruntés
SELECT 
    l.id,
    l.titre,
    CONCAT(a.prenom, ' ', a.nom) AS auteur,
    COUNT(e.id) AS nombre_emprunts
FROM livres l
JOIN auteurs a ON l.auteur_id = a.id
LEFT JOIN emprunts e ON l.id = e.livre_id
GROUP BY l.id, l.titre, a.nom, a.prenom
ORDER BY nombre_emprunts DESC
LIMIT 5;

-- Historique complet d'un utilisateur (remplacer 1 par l'ID)
SELECT 
    e.id,
    l.titre AS livre,
    DATE_FORMAT(e.date_emprunt, '%d/%m/%Y') AS date_emprunt,
    DATE_FORMAT(e.date_retour_prevue, '%d/%m/%Y') AS date_retour_prevue,
    DATE_FORMAT(e.date_retour_effective, '%d/%m/%Y') AS date_retour_effective,
    e.statut,
    CASE 
        WHEN e.date_retour_effective IS NOT NULL THEN 
            DATEDIFF(e.date_retour_effective, e.date_emprunt)
        ELSE 
            DATEDIFF(CURDATE(), e.date_emprunt)
    END AS duree_jours
FROM emprunts e
JOIN livres l ON e.livre_id = l.id
WHERE e.utilisateur_id = 1
ORDER BY e.date_emprunt DESC;

-- ----------------------------------------------------------------
-- 13. TESTS DE DIAGNOSTIC
-- ----------------------------------------------------------------

-- Test : Vérifier si les mots de passe sont hashés (BCrypt)
SELECT 
    id,
    email,
    LEFT(password, 7) AS password_prefix,
    LENGTH(password) AS password_length,
    CASE 
        WHEN password LIKE '$2a$%' OR password LIKE '$2b$%' THEN 'BCrypt ✓'
        ELSE 'Non hashé ✗'
    END AS hash_status
FROM utilisateurs;

-- Test : Vérifier les dates incohérentes dans les emprunts
SELECT 
    e.id,
    e.date_emprunt,
    e.date_retour_prevue,
    e.date_retour_effective,
    CASE 
        WHEN e.date_retour_prevue < e.date_emprunt THEN 'Date retour avant emprunt ✗'
        WHEN e.date_retour_effective IS NOT NULL AND e.date_retour_effective < e.date_emprunt THEN 'Date retour effective avant emprunt ✗'
        ELSE 'OK ✓'
    END AS coherence
FROM emprunts e
WHERE e.date_retour_prevue < e.date_emprunt
   OR (e.date_retour_effective IS NOT NULL AND e.date_retour_effective < e.date_emprunt);

-- Test : Vérifier les quantités négatives
SELECT 
    id,
    titre,
    quantite_disponible
FROM livres
WHERE quantite_disponible < 0;

-- ----------------------------------------------------------------
-- 14. COMMANDES UTILES POUR LE DÉBOGAGE
-- ----------------------------------------------------------------

-- Voir les derniers utilisateurs créés
SELECT 
    id,
    nom,
    prenom,
    email,
    role,
    DATE_FORMAT(date_creation, '%d/%m/%Y %H:%i:%s') AS date_creation
FROM utilisateurs
ORDER BY date_creation DESC
LIMIT 10;

-- Voir les derniers emprunts créés
SELECT 
    e.id,
    CONCAT(u.prenom, ' ', u.nom) AS utilisateur,
    l.titre AS livre,
    DATE_FORMAT(e.date_emprunt, '%d/%m/%Y') AS date_emprunt,
    e.statut
FROM emprunts e
JOIN utilisateurs u ON e.utilisateur_id = u.id
JOIN livres l ON e.livre_id = l.id
ORDER BY e.id DESC
LIMIT 10;

-- ================================================================
-- FIN DU SCRIPT
-- ================================================================

-- Pour exécuter ce script :
-- 1. Ouvrez MySQL en ligne de commande : mysql -u root -p
-- 2. Copiez-collez les requêtes une par une
-- 3. Ou exécutez le fichier : source C:/Users/mdembele/Desktop/bibliotheque/verification_bdd.sql

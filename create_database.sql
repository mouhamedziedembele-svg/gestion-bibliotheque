-- Script SQL pour créer la base de données PostgreSQL
-- À exécuter dans pgAdmin ou psql avant de lancer l'application

-- Créer la base de données si elle n'existe pas
CREATE DATABASE bibliotheque_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'French_France.1252'
    LC_CTYPE = 'French_France.1252'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Se connecter à la base de données
\c bibliotheque_db

-- Les tables seront créées automatiquement par Hibernate avec spring.jpa.hibernate.ddl-auto=update
-- Ce script sert uniquement à créer la base de données vide

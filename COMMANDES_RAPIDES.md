# 🚀 Commandes Rapides - PostgreSQL

## Configuration initiale (une seule fois)

### Option 1 : Script automatique (RECOMMANDÉ)
```powershell
# Exécuter le script de configuration
.\setup_postgresql.ps1
```

### Option 2 : Manuelle
```bash
# Créer la base de données
psql -U postgres
CREATE DATABASE bibliotheque_db;
\q
```

---

## Démarrage quotidien

### 1. Démarrer PostgreSQL (si nécessaire)
```powershell
# Vérifier le statut
Get-Service postgresql*

# Démarrer si arrêté
Start-Service postgresql-x64-16  # Adapter selon votre version
```

### 2. Lancer l'application
```bash
mvn spring-boot:run
```

### 3. Accéder à l'application
```
http://localhost:8080
```

**Comptes de test :**
- Admin : `admin@bibliotheque.com` / `admin123`
- User : `user@bibliotheque.com` / `user123`

---

## Commandes PostgreSQL utiles

### Connexion
```bash
# Se connecter à PostgreSQL
psql -U postgres

# Se connecter à la base bibliotheque_db
psql -U postgres -d bibliotheque_db
```

### Commandes dans psql
```sql
-- Lister les bases de données
\l

-- Se connecter à une base
\c bibliotheque_db

-- Lister les tables
\dt

-- Voir la structure d'une table
\d utilisateurs
\d auteurs
\d livres
\d emprunts

-- Quitter
\q
```

### Requêtes SQL courantes
```sql
-- Compter les enregistrements
SELECT 'Utilisateurs' as table_name, COUNT(*) FROM utilisateurs
UNION ALL
SELECT 'Auteurs', COUNT(*) FROM auteurs
UNION ALL
SELECT 'Livres', COUNT(*) FROM livres
UNION ALL
SELECT 'Emprunts', COUNT(*) FROM emprunts;

-- Voir tous les utilisateurs
SELECT id, nom, prenom, email, role, actif FROM utilisateurs;

-- Voir tous les livres avec leurs auteurs
SELECT l.id, l.titre, l.isbn, a.nom as auteur_nom, a.prenom as auteur_prenom
FROM livres l
JOIN auteurs a ON l.auteur_id = a.id;

-- Voir les emprunts en cours
SELECT e.id, u.nom as utilisateur, l.titre as livre, 
       e.date_emprunt, e.date_retour_prevue, e.statut
FROM emprunts e
JOIN utilisateurs u ON e.utilisateur_id = u.id
JOIN livres l ON e.livre_id = l.id
WHERE e.statut = 'EN_COURS';

-- Voir les emprunts en retard
SELECT e.id, u.nom as utilisateur, l.titre as livre, 
       e.date_retour_prevue, 
       CURRENT_DATE - e.date_retour_prevue as jours_retard
FROM emprunts e
JOIN utilisateurs u ON e.utilisateur_id = u.id
JOIN livres l ON e.livre_id = l.id
WHERE e.statut = 'EN_COURS' 
  AND e.date_retour_prevue < CURRENT_DATE;
```

---

## Commandes Maven

```bash
# Nettoyer le projet
mvn clean

# Compiler
mvn compile

# Compiler et packager
mvn package

# Nettoyer, compiler et installer
mvn clean install

# Lancer l'application
mvn spring-boot:run

# Lancer avec un profil spécifique
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Lancer les tests
mvn test

# Ignorer les tests
mvn clean install -DskipTests
```

---

## Gestion de PostgreSQL

### Windows (PowerShell)
```powershell
# Vérifier le statut du service
Get-Service postgresql*

# Démarrer le service
Start-Service postgresql-x64-16

# Arrêter le service
Stop-Service postgresql-x64-16

# Redémarrer le service
Restart-Service postgresql-x64-16

# Vérifier les processus PostgreSQL
Get-Process postgres*

# Vérifier le port 5432
netstat -ano | findstr :5432
```

### Sauvegardes
```bash
# Sauvegarder la base de données
pg_dump -U postgres -d bibliotheque_db -f backup_$(date +%Y%m%d).sql

# Restaurer depuis une sauvegarde
psql -U postgres -d bibliotheque_db -f backup_20251030.sql

# Sauvegarder avec compression
pg_dump -U postgres -d bibliotheque_db | gzip > backup_$(date +%Y%m%d).sql.gz

# Restaurer depuis une sauvegarde compressée
gunzip -c backup_20251030.sql.gz | psql -U postgres -d bibliotheque_db
```

---

## Dépannage rapide

### Problème : "Connection refused"
```powershell
# Solution : Démarrer PostgreSQL
Start-Service postgresql-x64-16
```

### Problème : "database does not exist"
```bash
# Solution : Créer la base
psql -U postgres -c "CREATE DATABASE bibliotheque_db;"
```

### Problème : "password authentication failed"
```bash
# Solution : Vérifier le mot de passe dans application.properties
# Ligne 4 : spring.datasource.password=VOTRE_MOT_DE_PASSE
```

### Problème : "Port 5432 already in use"
```powershell
# Solution 1 : Trouver le processus
netstat -ano | findstr :5432

# Solution 2 : Changer le port dans application.properties
# spring.datasource.url=jdbc:postgresql://localhost:NOUVEAU_PORT/bibliotheque_db
```

### Problème : Tables non créées
```bash
# Vérifier dans application.properties :
# spring.jpa.hibernate.ddl-auto=update

# Vérifier les logs au démarrage
# Chercher : "Hibernate: create table..."
```

### Réinitialiser complètement la base
```sql
-- Se connecter à postgres (pas à bibliotheque_db)
psql -U postgres

-- Supprimer la base
DROP DATABASE IF EXISTS bibliotheque_db;

-- Recréer la base
CREATE DATABASE bibliotheque_db;

-- Quitter
\q

-- Relancer l'application
mvn spring-boot:run
```

---

## Logs et monitoring

### Voir les logs de l'application
```bash
# Les logs s'affichent dans le terminal avec mvn spring-boot:run

# Pour rediriger dans un fichier
mvn spring-boot:run > logs/app.log 2>&1
```

### Voir les logs PostgreSQL
```bash
# Windows : Vérifier dans
C:\Program Files\PostgreSQL\16\data\log\

# Ou via pgAdmin : Tools → Server Logs
```

### Activer plus de logs
```properties
# Dans application.properties
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
logging.level.org.springframework.jdbc.core=DEBUG
```

---

## Accès rapides

### Application
- **Accueil** : http://localhost:8080
- **Login** : http://localhost:8080/login
- **Admin Dashboard** : http://localhost:8080/admin
- **Profil utilisateur** : http://localhost:8080/user/profil

### pgAdmin
- **URL** : http://localhost:5050 (si installé)
- **Ou** : Lancer pgAdmin depuis le menu Démarrer

---

## Commandes Git (optionnel)

```bash
# Voir les changements
git status

# Voir les différences
git diff

# Ajouter les changements
git add .

# Commiter
git commit -m "Migration vers PostgreSQL"

# Pousser vers le dépôt
git push origin main
```

---

## Checklist avant de commencer

- [ ] PostgreSQL installé
- [ ] Service PostgreSQL démarré
- [ ] Base de données `bibliotheque_db` créée
- [ ] Mot de passe configuré dans `application.properties`
- [ ] Projet compilé : `mvn clean install`
- [ ] Application lancée : `mvn spring-boot:run`
- [ ] Accès à http://localhost:8080 fonctionnel

---

## Aide-mémoire SQL

```sql
-- Créer un auteur
INSERT INTO auteurs (nom, prenom, nationalite) 
VALUES ('Camus', 'Albert', 'Française');

-- Créer un livre
INSERT INTO livres (titre, isbn, nombre_pages, quantite_disponible, auteur_id)
VALUES ('L''Étranger', '978-2-07-036002-4', 186, 5, 1);

-- Créer un utilisateur
INSERT INTO utilisateurs (nom, prenom, email, password, role, actif, date_creation)
VALUES ('Dupont', 'Jean', 'jean@test.com', '$2a$10$...', 'ROLE_USER', true, NOW());

-- Mettre à jour un livre
UPDATE livres SET quantite_disponible = 10 WHERE id = 1;

-- Supprimer un auteur (attention aux contraintes)
DELETE FROM auteurs WHERE id = 999;

-- Rechercher des livres
SELECT * FROM livres WHERE titre ILIKE '%étranger%';

-- Statistiques
SELECT COUNT(*) as total_livres, SUM(quantite_disponible) as total_exemplaires
FROM livres;
```

---

## 📞 Support

**Documentation complète :**
- `MIGRATION_POSTGRESQL.md` - Guide de migration détaillé
- `README_POSTGRESQL.md` - Guide de démarrage
- `CHANGELOG_MIGRATION.md` - Historique des changements

**Scripts utiles :**
- `setup_postgresql.ps1` - Configuration automatique
- `create_database.sql` - Création manuelle de la base

**Ressources externes :**
- [PostgreSQL Docs](https://www.postgresql.org/docs/)
- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/postgresql)

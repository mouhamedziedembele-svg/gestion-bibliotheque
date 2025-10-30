# Application Bibliothèque - Configuration PostgreSQL

## 🚀 Démarrage Rapide

### Prérequis
- Java 17+
- Maven 3.6+
- PostgreSQL 12+ installé et démarré

### Étapes de démarrage

#### 1. Démarrer PostgreSQL

**Windows - Via Services :**
```powershell
# Ouvrir les services Windows
services.msc

# Chercher "postgresql" et cliquer sur "Démarrer"
# Ou via PowerShell (en tant qu'administrateur) :
Start-Service postgresql-x64-16  # Adapter le nom selon votre version
```

**Vérifier que PostgreSQL est démarré :**
```powershell
# Tester la connexion
psql -U postgres -c "SELECT version();"
```

#### 2. Créer la base de données

**Option 1 - Via psql :**
```bash
psql -U postgres
CREATE DATABASE bibliotheque_db;
\q
```

**Option 2 - Via pgAdmin :**
1. Ouvrir pgAdmin
2. Se connecter au serveur
3. Clic droit sur "Databases" → "Create" → "Database"
4. Nom : `bibliotheque_db`
5. Save

**Option 3 - Script automatique :**
```bash
psql -U postgres -f create_database.sql
```

#### 3. Configurer le mot de passe (si différent de "postgres")

Éditer `src/main/resources/application.properties` :
```properties
spring.datasource.password=VOTRE_MOT_DE_PASSE
```

#### 4. Lancer l'application

```bash
# Compiler et lancer
mvn spring-boot:run

# Ou en deux étapes
mvn clean install
mvn spring-boot:run
```

#### 5. Accéder à l'application

- **URL** : http://localhost:8080
- **Admin** : admin@bibliotheque.com / admin123
- **User** : user@bibliotheque.com / user123

## 📊 Vérification de la migration

### Vérifier les tables créées

```sql
-- Se connecter à la base
psql -U postgres -d bibliotheque_db

-- Lister les tables
\dt

-- Voir la structure d'une table
\d utilisateurs
\d auteurs
\d livres
\d emprunts

-- Compter les enregistrements
SELECT 'Utilisateurs' as table_name, COUNT(*) as count FROM utilisateurs
UNION ALL
SELECT 'Auteurs', COUNT(*) FROM auteurs
UNION ALL
SELECT 'Livres', COUNT(*) FROM livres
UNION ALL
SELECT 'Emprunts', COUNT(*) FROM emprunts;
```

### Tester les opérations CRUD

#### Via l'interface web :

1. **Créer** : http://localhost:8080/admin/auteurs/nouveau
2. **Lire** : http://localhost:8080/admin/auteurs
3. **Modifier** : Cliquer sur "Modifier" sur un auteur
4. **Supprimer** : Cliquer sur "Supprimer" sur un auteur

Répéter pour les livres, utilisateurs et emprunts.

#### Via SQL direct :

```sql
-- Créer un auteur
INSERT INTO auteurs (nom, prenom, nationalite) 
VALUES ('Hugo', 'Victor', 'Française');

-- Lire les auteurs
SELECT * FROM auteurs;

-- Modifier un auteur
UPDATE auteurs SET biographie = 'Écrivain français du XIXe siècle' 
WHERE nom = 'Hugo';

-- Supprimer un auteur (attention aux contraintes de clés étrangères)
DELETE FROM auteurs WHERE id = 999;
```

## 🔧 Configuration actuelle

### Base de données
- **Type** : PostgreSQL
- **Host** : localhost
- **Port** : 5432
- **Database** : bibliotheque_db
- **Username** : postgres
- **Password** : postgres (à modifier si nécessaire)

### Hibernate
- **DDL Auto** : update (création automatique des tables)
- **Show SQL** : true (affiche les requêtes SQL dans les logs)
- **Format SQL** : true (formate les requêtes pour la lisibilité)

### Dépendances
- ✅ PostgreSQL Driver (org.postgresql:postgresql)
- ❌ MySQL Connector (supprimé)
- ❌ H2 Database (supprimé)

## 🐛 Dépannage

### Erreur : "Connection refused"
```bash
# Vérifier que PostgreSQL est démarré
Get-Service postgresql*

# Démarrer si nécessaire
Start-Service postgresql-x64-16
```

### Erreur : "database does not exist"
```bash
# Créer la base de données
psql -U postgres -c "CREATE DATABASE bibliotheque_db;"
```

### Erreur : "password authentication failed"
```bash
# Vérifier le mot de passe dans application.properties
# Ou réinitialiser le mot de passe PostgreSQL
```

### Erreur : "Port 5432 already in use"
```bash
# Vérifier quel processus utilise le port
netstat -ano | findstr :5432

# Modifier le port dans application.properties si nécessaire
spring.datasource.url=jdbc:postgresql://localhost:NOUVEAU_PORT/bibliotheque_db
```

### Les tables ne sont pas créées
```bash
# Vérifier les logs au démarrage
# Chercher : "Hibernate: create table..."

# Si absent, vérifier :
# 1. La connexion à la base de données
# 2. spring.jpa.hibernate.ddl-auto=update dans application.properties
# 3. Les droits de l'utilisateur PostgreSQL
```

## 📝 Logs utiles

Au démarrage, vous devriez voir :
```
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
Hibernate: create table auteurs (...)
Hibernate: create table livres (...)
Hibernate: create table utilisateurs (...)
Hibernate: create table emprunts (...)
Started BibliothequeApplication in X.XXX seconds
```

## 🔐 Sécurité

⚠️ **Important pour la production :**

1. **Changer le mot de passe PostgreSQL**
```sql
ALTER USER postgres WITH PASSWORD 'nouveau_mot_de_passe_fort';
```

2. **Utiliser des variables d'environnement**
```properties
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

3. **Changer le mode DDL**
```properties
# En production, utiliser :
spring.jpa.hibernate.ddl-auto=validate
# ou
spring.jpa.hibernate.ddl-auto=none
```

## 📚 Ressources

- [Documentation PostgreSQL](https://www.postgresql.org/docs/)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Hibernate avec PostgreSQL](https://hibernate.org/orm/documentation/)

## ✅ Checklist de migration

- [x] Dépendance PostgreSQL ajoutée dans pom.xml
- [x] Dépendances MySQL et H2 supprimées
- [x] application.properties configuré pour PostgreSQL
- [x] Base de données créée
- [x] Tables créées automatiquement par Hibernate
- [ ] Données de test vérifiées
- [ ] Opérations CRUD testées
- [ ] Application déployée en production

## 🎯 Prochaines étapes

1. Tester toutes les fonctionnalités de l'application
2. Vérifier les performances des requêtes
3. Configurer les sauvegardes PostgreSQL
4. Optimiser les index si nécessaire
5. Monitorer les logs et les performances

# Guide de Migration vers PostgreSQL

## Étapes de la migration

### 1. Installation de PostgreSQL

Si PostgreSQL n'est pas encore installé :
- Télécharger PostgreSQL depuis https://www.postgresql.org/download/windows/
- Installer avec les paramètres par défaut
- Mémoriser le mot de passe du superutilisateur `postgres`

### 2. Créer la base de données

**Option A : Via pgAdmin (interface graphique)**
1. Ouvrir pgAdmin
2. Se connecter au serveur PostgreSQL
3. Clic droit sur "Databases" → "Create" → "Database"
4. Nom : `bibliotheque_db`
5. Owner : `postgres`
6. Cliquer sur "Save"

**Option B : Via psql (ligne de commande)**
```bash
psql -U postgres
CREATE DATABASE bibliotheque_db;
\q
```

**Option C : Via le script SQL fourni**
```bash
psql -U postgres -f create_database.sql
```

### 3. Configurer les identifiants PostgreSQL

Modifier le fichier `src/main/resources/application.properties` si nécessaire :

```properties
# Si votre mot de passe PostgreSQL est différent
spring.datasource.password=VOTRE_MOT_DE_PASSE

# Si PostgreSQL écoute sur un port différent (par défaut 5432)
spring.datasource.url=jdbc:postgresql://localhost:VOTRE_PORT/bibliotheque_db
```

### 4. Compiler et lancer l'application

```bash
# Nettoyer et compiler le projet
mvn clean install

# Lancer l'application
mvn spring-boot:run
```

### 5. Vérifier la connexion

Au démarrage, vous devriez voir dans les logs :
```
Hibernate: create table auteurs (...)
Hibernate: create table livres (...)
Hibernate: create table utilisateurs (...)
Hibernate: create table emprunts (...)
```

Cela confirme que les tables sont créées automatiquement par Hibernate.

### 6. Accéder à l'application

- URL : http://localhost:8080
- Les données de test seront créées automatiquement par `DataInitializer`

## Changements effectués

### ✅ pom.xml
- ❌ Supprimé : `mysql-connector-j`
- ❌ Supprimé : `h2` (base de données en mémoire)
- ✅ Ajouté : `postgresql` (driver PostgreSQL)

### ✅ application.properties
- ✅ URL : `jdbc:postgresql://localhost:5432/bibliotheque_db`
- ✅ Driver : `org.postgresql.Driver`
- ✅ Dialect : `org.hibernate.dialect.PostgreSQLDialect`
- ✅ DDL : `spring.jpa.hibernate.ddl-auto=update` (création automatique des tables)

### ✅ Entités (Utilisateur, Auteur, Livre, Emprunt)
- ✅ Aucune modification nécessaire
- ✅ Compatible PostgreSQL nativement
- ✅ `GenerationType.IDENTITY` fonctionne avec les séquences PostgreSQL

## Vérification des opérations CRUD

### Tester via l'interface web

1. **Créer un auteur** : http://localhost:8080/admin/auteurs/nouveau
2. **Créer un livre** : http://localhost:8080/admin/livres/nouveau
3. **Créer un utilisateur** : http://localhost:8080/admin/utilisateurs/nouveau
4. **Créer un emprunt** : http://localhost:8080/admin/emprunts/nouveau
5. **Lister les données** : Vérifier que tout s'affiche correctement

### Tester via pgAdmin

```sql
-- Vérifier les tables créées
SELECT table_name FROM information_schema.tables 
WHERE table_schema = 'public';

-- Compter les enregistrements
SELECT 'auteurs' as table_name, COUNT(*) FROM auteurs
UNION ALL
SELECT 'livres', COUNT(*) FROM livres
UNION ALL
SELECT 'utilisateurs', COUNT(*) FROM utilisateurs
UNION ALL
SELECT 'emprunts', COUNT(*) FROM emprunts;
```

## Dépannage

### Erreur : "FATAL: password authentication failed"
→ Vérifier le mot de passe dans `application.properties`

### Erreur : "database 'bibliotheque_db' does not exist"
→ Créer la base de données (voir étape 2)

### Erreur : "Connection refused"
→ Vérifier que PostgreSQL est démarré :
```bash
# Windows (Services)
services.msc → PostgreSQL → Démarrer
```

### Erreur : "Port 5432 already in use"
→ Un autre service utilise le port. Modifier le port dans `application.properties`

## Migration des données depuis MySQL (optionnel)

Si vous aviez des données dans MySQL que vous souhaitez conserver :

1. Exporter depuis MySQL :
```bash
mysqldump -u root -p bibliotheque_db > backup.sql
```

2. Adapter le script SQL pour PostgreSQL (remplacer les types de données si nécessaire)

3. Importer dans PostgreSQL :
```bash
psql -U postgres -d bibliotheque_db -f backup_adapted.sql
```

## Avantages de PostgreSQL

✅ **Performance** : Meilleur pour les requêtes complexes
✅ **Conformité SQL** : Respect strict des standards SQL
✅ **Fonctionnalités avancées** : JSON, Full-text search, etc.
✅ **Fiabilité** : ACID complet, meilleure gestion des transactions
✅ **Open Source** : Gratuit et communauté active
✅ **Pas de dépendance XAMPP** : Service indépendant

## Support

En cas de problème, vérifier :
1. PostgreSQL est bien démarré
2. Le port 5432 est accessible
3. Les identifiants sont corrects
4. La base de données existe
5. Les logs de l'application Spring Boot

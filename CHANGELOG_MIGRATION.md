# Changelog - Migration MySQL vers PostgreSQL

## Date : 30 Octobre 2025

## 🎯 Objectif
Migration complète de l'application Spring Boot de MySQL (XAMPP) vers PostgreSQL.

---

## 📝 Modifications effectuées

### 1. Fichier `pom.xml`

#### ❌ Supprimé
```xml
<!-- MySQL pour la production -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.4.0</version>
    <scope>runtime</scope>
</dependency>

<!-- H2 pour le développement et les tests -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

#### ✅ Ajouté
```xml
<!-- PostgreSQL pour la production -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Raison** : Remplacement du driver MySQL par le driver PostgreSQL officiel.

---

### 2. Fichier `src/main/resources/application.properties`

#### ❌ Supprimé
```properties
# Configuration de la base de donnees
# OPTION 1 : H2 (base de données en mémoire - ACTIVE PAR DÉFAUT)
spring.datasource.url=jdbc:h2:mem:bibliotheque_db
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect

# OPTION 2 : MySQL (décommenter ces lignes et commenter H2 ci-dessus si MySQL est installé et démarré)
#spring.datasource.url=jdbc:mysql://localhost:3306/bibliotheque_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
#spring.datasource.username=root
#spring.datasource.password=
#spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
#spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Configuration JPA/Hibernate
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Console H2 (accessible sur http://localhost:8080/h2-console)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

#### ✅ Ajouté
```properties
# Configuration de la base de donnees PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/bibliotheque_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# Configuration JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

**Changements clés** :
- URL JDBC : `jdbc:postgresql://localhost:5432/bibliotheque_db`
- Driver : `org.postgresql.Driver`
- Dialect : `PostgreSQLDialect`
- DDL Auto : `update` (au lieu de `create-drop` pour conserver les données)
- Suppression de la console H2

---

### 3. Entités JPA (Aucune modification nécessaire)

Les entités suivantes sont **100% compatibles** avec PostgreSQL :
- ✅ `Utilisateur.java`
- ✅ `Auteur.java`
- ✅ `Livre.java`
- ✅ `Emprunt.java`

**Raison** : 
- Utilisation de `GenerationType.IDENTITY` compatible avec les séquences PostgreSQL
- Annotations JPA standards
- Types de données compatibles (String, Integer, LocalDate, LocalDateTime, Boolean)

---

### 4. Nouveaux fichiers créés

#### 📄 `create_database.sql`
Script SQL pour créer la base de données PostgreSQL manuellement.

#### 📄 `MIGRATION_POSTGRESQL.md`
Guide complet de migration avec :
- Instructions d'installation PostgreSQL
- Étapes de configuration
- Tests de vérification
- Dépannage

#### 📄 `README_POSTGRESQL.md`
Documentation de démarrage rapide avec :
- Commandes de démarrage
- Vérifications CRUD
- Configuration actuelle
- Dépannage

#### 📄 `setup_postgresql.ps1`
Script PowerShell automatisé pour :
- Vérifier l'installation PostgreSQL
- Démarrer le service
- Créer la base de données
- Tester la connexion

#### 📄 `CHANGELOG_MIGRATION.md`
Ce fichier - récapitulatif des changements.

---

## 🔄 Compatibilité des types de données

| Type Java | MySQL | PostgreSQL | Compatible |
|-----------|-------|------------|------------|
| Long (ID) | BIGINT AUTO_INCREMENT | BIGSERIAL | ✅ |
| String | VARCHAR | VARCHAR | ✅ |
| Integer | INT | INTEGER | ✅ |
| Boolean | TINYINT(1) | BOOLEAN | ✅ |
| LocalDate | DATE | DATE | ✅ |
| LocalDateTime | DATETIME | TIMESTAMP | ✅ |

**Résultat** : Aucune adaptation nécessaire.

---

## 🚀 Avantages de PostgreSQL

### Performance
- ✅ Meilleure gestion des requêtes complexes
- ✅ Optimiseur de requêtes plus avancé
- ✅ Support natif des index avancés (GiST, GIN, BRIN)

### Fonctionnalités
- ✅ Support JSON/JSONB natif
- ✅ Full-text search intégré
- ✅ Window functions
- ✅ Common Table Expressions (CTE) récursives
- ✅ Types de données personnalisés

### Conformité
- ✅ Respect strict des standards SQL
- ✅ Transactions ACID complètes
- ✅ Isolation des transactions configurable

### Fiabilité
- ✅ MVCC (Multi-Version Concurrency Control)
- ✅ Point-in-time recovery
- ✅ Réplication native (streaming, logique)
- ✅ Sauvegardes incrémentales

### Indépendance
- ✅ Pas de dépendance à XAMPP
- ✅ Service système natif Windows/Linux
- ✅ Gestion centralisée des bases de données

---

## 🧪 Tests à effectuer

### Tests fonctionnels
- [ ] Démarrage de l'application sans erreur
- [ ] Création automatique des tables
- [ ] Insertion des données de test (DataInitializer)
- [ ] Connexion avec admin@bibliotheque.com
- [ ] Connexion avec user@bibliotheque.com

### Tests CRUD - Auteurs
- [ ] Créer un nouvel auteur
- [ ] Lister tous les auteurs
- [ ] Modifier un auteur existant
- [ ] Supprimer un auteur (sans livres associés)
- [ ] Rechercher un auteur

### Tests CRUD - Livres
- [ ] Créer un nouveau livre
- [ ] Lister tous les livres
- [ ] Modifier un livre existant
- [ ] Supprimer un livre (sans emprunts actifs)
- [ ] Rechercher un livre
- [ ] Pagination des livres

### Tests CRUD - Utilisateurs
- [ ] Créer un nouvel utilisateur
- [ ] Lister tous les utilisateurs
- [ ] Modifier un utilisateur
- [ ] Activer/Désactiver un utilisateur
- [ ] Changer le rôle d'un utilisateur

### Tests CRUD - Emprunts
- [ ] Créer un nouvel emprunt
- [ ] Lister tous les emprunts
- [ ] Retourner un livre
- [ ] Vérifier les emprunts en retard
- [ ] Historique des emprunts d'un utilisateur

### Tests de performance
- [ ] Temps de chargement de la page d'accueil
- [ ] Temps de recherche avec pagination
- [ ] Temps de création d'un emprunt
- [ ] Temps de génération des statistiques

---

## 📊 Comparaison avant/après

| Critère | Avant (MySQL/XAMPP) | Après (PostgreSQL) |
|---------|---------------------|-------------------|
| **Dépendances** | MySQL + H2 | PostgreSQL uniquement |
| **Service** | XAMPP (Apache + MySQL) | PostgreSQL natif |
| **Port** | 3306 | 5432 |
| **Gestion** | phpMyAdmin | pgAdmin |
| **DDL Auto** | create-drop | update |
| **Console web** | H2 Console | pgAdmin |
| **Persistance** | Perdue au redémarrage (H2) | Permanente |

---

## 🔐 Sécurité

### Recommandations pour la production

1. **Changer le mot de passe par défaut**
```sql
ALTER USER postgres WITH PASSWORD 'mot_de_passe_fort_et_complexe';
```

2. **Utiliser des variables d'environnement**
```properties
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}
```

3. **Changer le mode DDL**
```properties
# En production, NE PAS utiliser update
spring.jpa.hibernate.ddl-auto=validate
```

4. **Activer SSL**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bibliotheque_db?ssl=true&sslmode=require
```

5. **Limiter les privilèges**
```sql
-- Créer un utilisateur dédié
CREATE USER bibliotheque_user WITH PASSWORD 'password';
GRANT CONNECT ON DATABASE bibliotheque_db TO bibliotheque_user;
GRANT USAGE ON SCHEMA public TO bibliotheque_user;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO bibliotheque_user;
```

---

## 📚 Ressources utiles

- [Documentation PostgreSQL](https://www.postgresql.org/docs/)
- [Spring Boot avec PostgreSQL](https://spring.io/guides/gs/accessing-data-jpa/)
- [Hibernate PostgreSQL Dialect](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#database-dialect)
- [pgAdmin Documentation](https://www.pgadmin.org/docs/)

---

## ✅ Checklist de migration

- [x] Dépendance PostgreSQL ajoutée
- [x] Dépendances MySQL et H2 supprimées
- [x] Configuration application.properties mise à jour
- [x] Compilation réussie (mvn clean compile)
- [x] Scripts de configuration créés
- [x] Documentation complète fournie
- [ ] Base de données PostgreSQL créée
- [ ] Application testée avec PostgreSQL
- [ ] Toutes les opérations CRUD vérifiées
- [ ] Données de test validées
- [ ] Performance vérifiée

---

## 🎉 Conclusion

La migration de MySQL vers PostgreSQL est **complète au niveau du code**. 

### Prochaines étapes pour l'utilisateur :

1. **Installer PostgreSQL** (si pas déjà fait)
2. **Exécuter le script** `setup_postgresql.ps1` (recommandé)
   - OU créer manuellement la base de données
3. **Lancer l'application** : `mvn spring-boot:run`
4. **Tester toutes les fonctionnalités**
5. **Valider les opérations CRUD**

### Support

En cas de problème :
1. Consulter `MIGRATION_POSTGRESQL.md` (dépannage détaillé)
2. Consulter `README_POSTGRESQL.md` (guide de démarrage)
3. Vérifier les logs de l'application
4. Vérifier les logs PostgreSQL

---

**Migration effectuée par** : Cascade AI  
**Date** : 30 Octobre 2025  
**Statut** : ✅ Complète (code) - ⏳ En attente de tests utilisateur

# 📚 Système de Gestion de Bibliothèque

Application web complète de gestion de bibliothèque développée avec Spring Boot, permettant la gestion des livres, auteurs, emprunts et utilisateurs.

---

## 🔥 IMPORTANT - Corrections de Persistance (29 Oct 2025)

**Problème de persistance des données résolu !** ✅

Si vous rencontrez des problèmes avec l'enregistrement des données en base MySQL, consultez la nouvelle documentation :

- 📖 **[INDEX_DOCUMENTATION.md](INDEX_DOCUMENTATION.md)** - Index complet de toute la documentation
- ⚡ **[RESUME_RAPIDE.md](RESUME_RAPIDE.md)** - Démarrage rapide (3 minutes)
- 📚 **[GUIDE_LANCEMENT_ET_TEST.md](GUIDE_LANCEMENT_ET_TEST.md)** - Guide complet pour débutants
- 🎯 **[CONFIGURATION_INTELLIJ.md](CONFIGURATION_INTELLIJ.md)** - Configuration IntelliJ IDEA
- 🔧 **[CORRECTIONS_PERSISTANCE.md](CORRECTIONS_PERSISTANCE.md)** - Documentation technique des corrections
- 🗄️ **[verification_bdd.sql](verification_bdd.sql)** - Script SQL de vérification

**Corrections apportées** :
- ✅ Bug de validation dans `Emprunt.java` corrigé (`@Future` → `@FutureOrPresent`)
- ✅ Logs détaillés ajoutés dans `UtilisateurService` et `EmpruntService`
- ✅ Documentation complète créée pour le démarrage et le test

👉 **Commencez par lire** : [`INDEX_DOCUMENTATION.md`](INDEX_DOCUMENTATION.md)

---

## 🎯 Fonctionnalités

### Pour les Administrateurs
- **Gestion des Livres** : CRUD complet avec validation
- **Gestion des Auteurs** : Ajout, modification, suppression
- **Gestion des Emprunts** : Suivi des emprunts en cours et en retard
- **Gestion des Utilisateurs** : Création, activation/désactivation de comptes
- **Tableau de bord** : Statistiques globales du système
- **Recherche avancée** : Recherche avec pagination sur toutes les entités
- **API REST complète** : Endpoints pour toutes les opérations

### Pour les Utilisateurs
- **Inscription et connexion** : Système d'authentification sécurisé
- **Consultation du catalogue** : Parcourir les livres disponibles
- **Emprunts** : Emprunter et retourner des livres
- **Historique** : Consulter l'historique de ses emprunts

## 🛠️ Technologies Utilisées

- **Backend** : Spring Boot 3.5.7
- **Base de données** : MySQL
- **ORM** : Spring Data JPA / Hibernate
- **Sécurité** : Spring Security avec authentification par formulaire et HTTP Basic
- **Validation** : Bean Validation (Jakarta Validation)
- **Frontend** : Thymeleaf (templates)
- **Build** : Maven
- **Java** : Version 17

## 📋 Prérequis

- Java 17 ou supérieur
- MySQL 8.0 ou supérieur
- Maven 3.6 ou supérieur

## 🚀 Installation et Démarrage

### 1. Cloner le projet
```bash
git clone <url-du-projet>
cd bibliotheque
```

### 2. Configurer la base de données

Créez une base de données MySQL :
```sql
CREATE DATABASE bibliotheque_db;
```

Modifiez le fichier `src/main/resources/application.properties` si nécessaire :
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bibliotheque_db
spring.datasource.username=root
spring.datasource.password=votre_mot_de_passe
```

### 3. Compiler et lancer l'application
```bash
mvn clean install
mvn spring-boot:run
```

L'application sera accessible sur : `http://localhost:8080`

## 👤 Comptes de Test

### Administrateur
- **Email** : `admin@bibliotheque.com`
- **Mot de passe** : `admin123`

### Utilisateurs
- **Email** : `jean.dupont@email.com` / **Mot de passe** : `user123`
- **Email** : `sophie.martin@email.com` / **Mot de passe** : `user123`
- **Email** : `pierre.bernard@email.com` / **Mot de passe** : `user123`

## 📡 API REST - Endpoints Principaux

### Auteurs
```
GET    /api/admin/auteurs                    - Liste tous les auteurs (pagination)
GET    /api/admin/auteurs/{id}               - Détails d'un auteur
GET    /api/admin/auteurs/recherche          - Recherche d'auteurs
POST   /api/admin/auteurs                    - Créer un auteur
PUT    /api/admin/auteurs/{id}               - Modifier un auteur
DELETE /api/admin/auteurs/{id}               - Supprimer un auteur
GET    /api/admin/auteurs/statistiques       - Statistiques des auteurs
```

### Livres
```
GET    /api/admin/livres                     - Liste tous les livres (pagination)
GET    /api/admin/livres/{id}                - Détails d'un livre
GET    /api/admin/livres/recherche           - Recherche de livres
GET    /api/admin/livres/disponibles         - Livres disponibles
GET    /api/admin/livres/auteur/{auteurId}   - Livres d'un auteur
POST   /api/admin/livres                     - Créer un livre
PUT    /api/admin/livres/{id}                - Modifier un livre
DELETE /api/admin/livres/{id}                - Supprimer un livre
GET    /api/admin/livres/statistiques        - Statistiques des livres
```

### Emprunts
```
GET    /api/admin/emprunts                   - Liste tous les emprunts (pagination)
GET    /api/admin/emprunts/{id}              - Détails d'un emprunt
GET    /api/admin/emprunts/en-cours          - Emprunts en cours
GET    /api/admin/emprunts/en-retard         - Emprunts en retard
POST   /api/admin/emprunts                   - Créer un emprunt
PUT    /api/admin/emprunts/{id}/retour       - Retourner un livre
DELETE /api/admin/emprunts/{id}              - Supprimer un emprunt
GET    /api/admin/emprunts/statistiques      - Statistiques des emprunts
```

### Utilisateurs
```
GET    /api/admin/utilisateurs               - Liste tous les utilisateurs (pagination)
GET    /api/admin/utilisateurs/{id}          - Détails d'un utilisateur
GET    /api/admin/utilisateurs/recherche     - Recherche d'utilisateurs
POST   /api/admin/utilisateurs               - Créer un utilisateur
PUT    /api/admin/utilisateurs/{id}          - Modifier un utilisateur
DELETE /api/admin/utilisateurs/{id}          - Supprimer un utilisateur
PUT    /api/admin/utilisateurs/{id}/statut   - Activer/désactiver un compte
PUT    /api/admin/utilisateurs/{id}/role     - Changer le rôle
GET    /api/admin/utilisateurs/statistiques  - Statistiques des utilisateurs
```

### Dashboard
```
GET    /api/admin/dashboard/statistiques     - Statistiques globales
GET    /api/admin/dashboard/resume           - Résumé du dashboard
```

## 🔐 Authentification API

Pour accéder aux endpoints API admin, utilisez l'authentification HTTP Basic :
```bash
curl -u admin@bibliotheque.com:admin123 http://localhost:8080/api/admin/livres
```

## 📊 Structure du Projet

```
src/main/java/com/bibliotheque/
├── config/              # Configuration (DataInitializer)
├── controller/          # Contrôleurs REST et Web
│   ├── admin/          # Contrôleurs admin (API REST)
│   ├── AuthController.java
│   └── HomeController.java
├── model/              # Entités JPA
│   ├── Auteur.java
│   ├── Livre.java
│   ├── Emprunt.java
│   └── Utilisateur.java
├── repository/         # Repositories Spring Data JPA
│   ├── AuteurRepository.java
│   ├── LivreRepository.java
│   ├── EmpruntRepository.java
│   └── UtilisateurRepository.java
├── security/           # Configuration Spring Security
│   └── SecurityConfig.java
└── service/            # Services métier
    ├── AuteurService.java
    ├── LivreService.java
    ├── EmpruntService.java
    ├── UtilisateurService.java
    └── CustomUserDetailsService.java
```

## 🎨 Fonctionnalités Avancées

### Validation des Données
- Validation complète avec annotations Jakarta Validation
- Messages d'erreur personnalisés en français
- Validation côté serveur pour toutes les opérations

### Pagination et Recherche
- Pagination sur toutes les listes
- Recherche multicritères
- Tri personnalisable

### Gestion des Emprunts
- Durée d'emprunt : 21 jours par défaut
- Limite de 5 emprunts simultanés par utilisateur
- Détection automatique des retards
- Gestion de la disponibilité des livres

### Sécurité
- Mots de passe hashés avec BCrypt
- Rôles utilisateur (USER, ADMIN)
- Protection CSRF (désactivée pour les API REST)
- Authentification par formulaire et HTTP Basic

## 📝 Règles Métier

1. **Emprunts**
   - Un utilisateur peut emprunter maximum 5 livres simultanément
   - Durée d'emprunt : 21 jours
   - Un livre ne peut être emprunté que s'il est disponible (quantité > 0)
   - Les comptes désactivés ne peuvent pas emprunter

2. **Livres**
   - L'ISBN doit être unique
   - La quantité disponible est automatiquement gérée lors des emprunts/retours

3. **Utilisateurs**
   - L'email doit être unique
   - Les mots de passe doivent contenir au moins 8 caractères
   - Rôle par défaut : ROLE_USER

## 🧪 Tests

Pour exécuter les tests :
```bash
mvn test
```

## 📦 Build de Production

Pour créer un JAR exécutable :
```bash
mvn clean package
java -jar target/bibliotheque-0.0.1-SNAPSHOT.jar
```

## 🤝 Contribution

Les contributions sont les bienvenues ! N'hésitez pas à ouvrir une issue ou une pull request.

## 📄 Licence

Ce projet est sous licence MIT.

## 👨‍💻 Auteur

Développé dans le cadre d'un projet de gestion de bibliothèque.

## 📞 Support

Pour toute question ou problème, veuillez ouvrir une issue sur le dépôt GitHub.

---

**Note** : Ce projet est à des fins éducatives et de démonstration. Pour une utilisation en production, des améliorations de sécurité supplémentaires sont recommandées (HTTPS, tokens JWT, etc.).

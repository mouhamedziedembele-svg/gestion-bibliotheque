# 📚 GUIDE COMPLET - APPLICATION DE GESTION DE BIBLIOTHÈQUE

## 🎯 Vue d'Ensemble

Application complète de gestion de bibliothèque développée avec **Spring Boot**, permettant :
- ✅ Inscription et connexion des utilisateurs (données réelles en base)
- ✅ Consultation du catalogue sans connexion
- ✅ Emprunt de livres pour les utilisateurs connectés
- ✅ Gestion complète pour les administrateurs
- ✅ Interface moderne et responsive

---

## 📁 Structure du Projet

```
bibliotheque/
├── src/main/java/com/bibliotheque/
│   ├── model/              # Entités JPA
│   │   ├── Utilisateur.java
│   │   ├── Livre.java
│   │   ├── Auteur.java
│   │   └── Emprunt.java
│   ├── repository/         # Repositories Spring Data
│   ├── service/            # Services métier
│   ├── controller/         # Contrôleurs
│   │   ├── UserWebController.java      # Pages utilisateur
│   │   ├── AdminWebController.java     # Pages admin
│   │   └── api/                        # API REST
│   ├── security/           # Configuration Spring Security
│   └── config/             # Configuration et initialisation
├── src/main/resources/
│   ├── templates/          # Vues Thymeleaf
│   │   ├── index.html              # Page d'accueil
│   │   ├── login.html              # Connexion
│   │   ├── register.html           # Inscription
│   │   ├── faire-emprunt.html      # Formulaire d'emprunt
│   │   ├── mes-emprunts.html       # Emprunts utilisateur
│   │   └── admin/                  # Pages admin
│   ├── application.properties      # Configuration principale
│   └── application-dev.properties  # Configuration développement (H2)
└── pom.xml                 # Dépendances Maven
```

---

## 🚀 Démarrage Rapide

### 1. Prérequis
- Java 17 ou supérieur
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

### 2. Lancer l'Application

**Avec H2 (Base de données en mémoire - Développement)**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
```

**Avec MySQL (Production)**
```bash
# 1. Créer la base de données
CREATE DATABASE bibliotheque_db;

# 2. Lancer l'application
mvn spring-boot:run
```

### 3. Accéder à l'Application

- **Application** : http://localhost:8080
- **Console H2** (mode dev) : http://localhost:8080/h2-console
  - JDBC URL : `jdbc:h2:mem:bibliotheque_db`
  - Username : `sa`
  - Password : (vide)

---

## 👥 Comptes de Test

### Administrateur
- **Email** : `admin@bibliotheque.com`
- **Mot de passe** : `admin123`
- **Rôle** : ADMIN

### Utilisateurs
- **Email** : `jean.dupont@email.com`
- **Mot de passe** : `user123`
- **Rôle** : USER

---

## 🎨 Fonctionnalités Détaillées

### 📖 Page d'Accueil (Accessible à tous)

**URL** : http://localhost:8080/

#### Pour les Visiteurs Non Connectés
- ✅ Affiche "Bienvenue à la Bibliothèque"
- ✅ Liste complète des livres disponibles
- ✅ Recherche par titre, auteur ou ISBN
- ✅ Bouton "Connexion pour Emprunter"
- ✅ Liens vers Connexion et Inscription

#### Pour les Utilisateurs Connectés
- ✅ Affiche "Bienvenue, [Prénom] !"
- ✅ Bouton "Faire un Emprunt" (unique, en haut)
- ✅ Bouton "Déconnexion"
- ✅ Lien vers "Mes Emprunts"

**Caractéristiques** :
- Un seul bouton "Faire un Emprunt" (pas sur chaque livre)
- Affichage du nombre d'exemplaires disponibles
- Design moderne avec gradient violet
- Responsive (mobile, tablette, desktop)

---

### 🔐 Inscription

**URL** : http://localhost:8080/register

#### Formulaire d'Inscription
```
- Nom* (obligatoire)
- Prénom
- Email* (obligatoire, unique)
- Mot de passe* (obligatoire, crypté avec BCrypt)
- Téléphone
- Adresse
```

#### Processus
1. L'utilisateur remplit le formulaire
2. Le mot de passe est automatiquement crypté
3. Rôle par défaut : **USER**
4. Compte actif par défaut
5. Redirection vers `/login` avec message de succès

#### Sécurité
- ✅ Email unique (vérification en base)
- ✅ Mot de passe crypté avec BCrypt
- ✅ Validation des champs obligatoires

---

### 🔑 Connexion

**URL** : http://localhost:8080/login

#### Formulaire de Connexion
```
- Email
- Mot de passe
```

#### Redirection Après Connexion
- **ADMIN** → `/admin/dashboard`
- **USER** → `/` (page d'accueil)

#### Messages
- ✅ Erreur si identifiants incorrects
- ✅ Message de succès après inscription
- ✅ Message de confirmation après déconnexion

---

### 📝 Faire un Emprunt

**URL** : http://localhost:8080/faire-emprunt
**Accès** : Utilisateurs connectés uniquement

#### Formulaire Dynamique

**1. Sélection du Livre**
- Liste déroulante avec tous les livres disponibles
- Format : `Titre - Auteur (X disponible(s))`
- Affichage automatique des infos du livre sélectionné :
  - Auteur
  - ISBN
  - Année de publication
  - Nombre d'exemplaires disponibles

**2. Date d'Emprunt**
- Automatique (date du jour)
- Champ en lecture seule

**3. Durée de l'Emprunt**
- 1 semaine (7 jours)
- 2 semaines (14 jours) - **Par défaut**
- 3 semaines (21 jours)
- 1 mois (30 jours)

**4. Date de Retour Prévue**
- Calculée automatiquement selon la durée
- Mise à jour en temps réel

#### Validation
- ✅ Vérification de la disponibilité du livre
- ✅ Limite de 5 emprunts simultanés par utilisateur
- ✅ Décrémentation automatique de la quantité disponible

#### Après Soumission
- Message de succès
- Redirection vers `/mes-emprunts`
- Emprunt visible immédiatement côté admin

---

### 📚 Mes Emprunts

**URL** : http://localhost:8080/mes-emprunts
**Accès** : Utilisateurs connectés uniquement

#### Statistiques Interactives
- **Total** : Tous les emprunts
- **En Cours** : Emprunts actifs
- **En Retard** : Dépassement de date
- **Retournés** : Historique

#### Filtrage
- Clic sur une statistique pour filtrer
- URL : `/mes-emprunts?filter=en-cours`

#### Affichage
- Titre et auteur du livre
- ISBN
- Dates d'emprunt et de retour prévue
- Statut avec badge coloré
- Date de retour effective (si retourné)

---

### 👨‍💼 Espace Administrateur

**URL** : http://localhost:8080/admin/dashboard
**Accès** : ADMIN uniquement

#### Dashboard
- Statistiques globales
- Nombre de livres, auteurs, utilisateurs, emprunts
- Emprunts en retard
- Graphiques et indicateurs

#### Gestion des Livres
**URL** : `/admin/livres`
- Liste complète avec pagination
- Recherche par titre, auteur, ISBN
- Ajouter/Modifier/Supprimer
- Gestion des quantités

#### Gestion des Auteurs
**URL** : `/admin/auteurs`
- Liste complète
- Ajouter/Modifier/Supprimer
- Biographie, nationalité, dates

#### Gestion des Emprunts
**URL** : `/admin/emprunts`
- Tous les emprunts de tous les utilisateurs
- Filtres par statut (EN_COURS, EN_RETARD, RETOURNE)
- Marquer comme retourné
- Voir les détails utilisateur

#### Gestion des Utilisateurs
**URL** : `/admin/utilisateurs`
- Liste de tous les utilisateurs inscrits
- Voir les emprunts par utilisateur
- Activer/Désactiver un compte
- Statistiques par utilisateur

---

## 🔒 Sécurité Spring Security

### Configuration

```java
// Pages publiques (sans connexion)
- / (page d'accueil)
- /login
- /register
- /recherche
- /css/**, /js/**, /images/**

// Pages utilisateur authentifié
- /faire-emprunt
- /mes-emprunts
- /api/user/**

// Pages admin
- /admin/**
- /api/admin/**
```

### Rôles
- **USER** : Accès catalogue + emprunts
- **ADMIN** : Accès complet

### Cryptage
- Mots de passe : **BCrypt**
- Force : 10 rounds (par défaut)

---

## 🗄️ Base de Données

### Entités

#### Utilisateur
```java
- id (Long)
- nom (String)
- prenom (String)
- email (String, unique)
- password (String, crypté)
- telephone (String)
- adresse (String)
- role (String) : "ROLE_USER" ou "ROLE_ADMIN"
- actif (Boolean)
- dateCreation (LocalDateTime)
- emprunts (List<Emprunt>)
```

#### Livre
```java
- id (Long)
- isbn (String, unique)
- titre (String)
- description (String)
- anneePublication (Integer)
- nombrePages (Integer)
- quantiteDisponible (Integer)
- auteur (Auteur)
- emprunts (List<Emprunt>)
```

#### Auteur
```java
- id (Long)
- nom (String)
- prenom (String)
- nationalite (String)
- dateNaissance (LocalDate)
- dateDeces (LocalDate)
- biographie (String)
- livres (List<Livre>)
```

#### Emprunt
```java
- id (Long)
- dateEmprunt (LocalDate)
- dateRetourPrevue (LocalDate)
- dateRetourEffective (LocalDate)
- statut (String) : "EN_COURS", "EN_RETARD", "RETOURNE"
- livre (Livre)
- utilisateur (Utilisateur)
```

### Relations
- Utilisateur ↔ Emprunt : OneToMany
- Livre ↔ Emprunt : OneToMany
- Auteur ↔ Livre : OneToMany
- Livre → Auteur : ManyToOne

---

## 🧪 Scénarios de Test

### Test 1 : Inscription et Premier Emprunt
1. Aller sur http://localhost:8080/register
2. Remplir le formulaire (ex: test@test.com / test123)
3. Cliquer sur "S'inscrire"
4. Se connecter avec les identifiants
5. Cliquer sur "Faire un Emprunt"
6. Sélectionner un livre
7. Choisir une durée
8. Confirmer
9. Vérifier dans "Mes Emprunts"

### Test 2 : Vérification Admin
1. Se connecter en tant qu'admin
2. Aller sur `/admin/emprunts`
3. Vérifier que l'emprunt du test 1 est visible
4. Voir les détails de l'utilisateur

### Test 3 : Limite d'Emprunts
1. Se connecter en tant qu'utilisateur
2. Faire 5 emprunts
3. Essayer un 6ème emprunt
4. Vérifier le message d'erreur

### Test 4 : Déconnexion
1. Être connecté
2. Cliquer sur "Déconnexion"
3. Vérifier la redirection vers `/login?logout`
4. Vérifier le message de confirmation

---

## 📊 API REST (Optionnel)

### API Utilisateur

**POST `/api/user/emprunts?livreId={id}`**
- Créer un emprunt
- Authentification requise

**GET `/api/user/emprunts`**
- Liste des emprunts de l'utilisateur
- Authentification requise

**GET `/api/user/emprunts/stats`**
- Statistiques personnelles
- Authentification requise

### API Admin

**GET `/api/admin/livres`**
- Liste paginée des livres
- Rôle ADMIN requis

**POST `/api/admin/livres`**
- Créer un livre
- Rôle ADMIN requis

*(Voir API_DOCUMENTATION.md pour la liste complète)*

---

## 🎨 Interface Utilisateur

### Design
- **Framework** : Bootstrap 5
- **Icônes** : Font Awesome 6
- **Couleurs** : Gradient violet (#667eea → #764ba2)
- **Style** : Moderne, épuré, professionnel

### Responsive
- ✅ Mobile (< 768px)
- ✅ Tablette (768px - 1024px)
- ✅ Desktop (> 1024px)

### Accessibilité
- Labels sur tous les champs
- Messages d'erreur clairs
- Navigation au clavier
- Contrastes respectés

---

## 🐛 Résolution de Problèmes

### Problème : Port 8080 déjà utilisé
```bash
# Windows
netstat -ano | findstr :8080
taskkill /F /PID [PID]

# Linux/Mac
lsof -i :8080
kill -9 [PID]
```

### Problème : Connexion échoue
1. Vérifier la console H2 : http://localhost:8080/h2-console
2. Exécuter : `SELECT * FROM utilisateurs WHERE email = 'votre@email.com'`
3. Vérifier que le mot de passe commence par `$2a$` (BCrypt)

### Problème : Emprunt ne s'enregistre pas
1. Vérifier les logs dans la console
2. Vérifier que le livre a une quantité > 0
3. Vérifier que l'utilisateur a < 5 emprunts en cours

---

## 📝 Points Importants

### ✅ Ce qui est Implémenté
- Inscription réelle (données en base)
- Connexion avec Spring Security
- Catalogue accessible sans connexion
- Formulaire d'emprunt dynamique
- Un seul bouton "Faire un Emprunt"
- Affichage du nom utilisateur connecté
- Bouton déconnexion fonctionnel
- Gestion admin complète
- Emprunts visibles immédiatement côté admin

### 🔄 Flux Complet
```
Visiteur → Catalogue (consultation)
         ↓
      S'inscrire → Données en base
         ↓
      Se connecter → Session Spring Security
         ↓
      "Bienvenue, [Nom]" affiché
         ↓
      Clic "Faire un Emprunt"
         ↓
      Formulaire avec liste déroulante dynamique
         ↓
      Validation et enregistrement
         ↓
      Visible dans "Mes Emprunts"
         ↓
      Visible côté Admin
```

---

## 🚀 Prochaines Étapes (Optionnel)

1. **Notifications Email**
   - Confirmation d'emprunt
   - Rappel avant date de retour
   - Alerte retard

2. **Prolongation d'Emprunt**
   - Bouton pour prolonger
   - Limite de prolongations

3. **Système de Réservation**
   - Réserver un livre indisponible
   - Notification quand disponible

4. **Évaluations et Commentaires**
   - Noter les livres
   - Laisser des avis

5. **Statistiques Avancées**
   - Livres les plus empruntés
   - Graphiques d'activité
   - Rapports mensuels

---

## 📞 Support

Pour toute question ou problème :
1. Consulter ce guide
2. Vérifier les logs de l'application
3. Consulter la console H2 en mode dev
4. Vérifier la configuration Spring Security

---

**🎉 Votre application est maintenant 100% fonctionnelle !**

**Pour démarrer** : `mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"`

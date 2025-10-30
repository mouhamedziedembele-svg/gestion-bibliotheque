# Guide d'utilisation des formulaires - Application Bibliothèque

## 📋 Vue d'ensemble

Ce guide explique comment utiliser les formulaires fonctionnels pour gérer les auteurs, livres et utilisateurs dans votre application Spring Boot de gestion de bibliothèque.

---

## 🎯 Fonctionnalités implémentées

### ✅ Formulaires d'enregistrement
- ✔️ Formulaire de création/modification d'**Auteur**
- ✔️ Formulaire de création/modification de **Livre**
- ✔️ Formulaire d'inscription **Utilisateur** (rôle USER par défaut)

### ✅ Gestion par l'admin
- ✔️ Création, modification et suppression de livres
- ✔️ Création, modification et suppression d'auteurs
- ✔️ Les livres ajoutés apparaissent automatiquement dans le catalogue utilisateur

### ✅ Affichage côté utilisateur
- ✔️ Catalogue avec tous les livres publiés
- ✔️ Pagination de **6 livres par page** (3 par ligne)
- ✔️ Affichage des informations : titre, auteur(s), disponibilité, année, description

---

## 📁 Structure des fichiers créés/modifiés

### 🆕 Nouveaux fichiers

```
src/main/resources/templates/admin/
├── auteur-form.html          # Formulaire création/modification auteur
└── livre-form.html           # Formulaire création/modification livre
```

### ✏️ Fichiers modifiés

```
src/main/java/com/bibliotheque/controller/
└── AdminWebController.java   # Ajout des routes pour les formulaires

src/main/java/com/bibliotheque/controller/
└── UserWebController.java    # Modification pagination (6 livres/page)

src/main/resources/templates/
├── index.html                # Grille 3 colonnes (col-md-4)
├── register.html             # Ajout info rôle USER
└── admin/
    ├── auteurs.html          # Ajout messages succès/erreur
    └── livres.html           # Ajout messages succès/erreur
```

---

## 🚀 Guide d'utilisation

### 1️⃣ Créer un Auteur

#### Étape par étape :

1. **Accéder au formulaire**
   - Connectez-vous en tant qu'admin
   - Allez sur `/admin/auteurs`
   - Cliquez sur le bouton **"Nouvel Auteur"**
   - URL : `http://localhost:8080/admin/auteurs/nouveau`

2. **Remplir le formulaire**
   - **Nom*** (obligatoire) : 2-100 caractères
   - **Prénom** (optionnel) : max 100 caractères
   - **Nationalité** (optionnel) : max 100 caractères
   - **Date de naissance** (optionnel) : doit être dans le passé
   - **Date de décès** (optionnel) : doit être après la date de naissance
   - **Biographie** (optionnel) : max 1000 caractères

3. **Valider**
   - Cliquez sur **"Créer"**
   - Message de succès affiché : "Auteur créé avec succès : [Nom Complet]"
   - Redirection vers `/admin/auteurs`

#### Exemple de données :
```
Nom: Hugo
Prénom: Victor
Nationalité: Française
Date de naissance: 1802-02-26
Biographie: Écrivain, dramaturge, poète, homme politique français...
```

---

### 2️⃣ Créer un Livre

#### Étape par étape :

1. **Accéder au formulaire**
   - Connectez-vous en tant qu'admin
   - Allez sur `/admin/livres`
   - Cliquez sur le bouton **"Nouveau Livre"**
   - URL : `http://localhost:8080/admin/livres/nouveau`

2. **Remplir le formulaire**
   - **Titre*** (obligatoire) : 2-200 caractères
   - **ISBN*** (obligatoire) : Format ISBN-10 ou ISBN-13
   - **Auteur*** (obligatoire) : Sélectionner dans la liste déroulante
   - **Année de publication** (optionnel) : 1000-2100
   - **Nombre de pages*** (obligatoire) : minimum 1
   - **Quantité disponible*** (obligatoire) : minimum 0
   - **Description** (optionnel) : max 1000 caractères

3. **Valider**
   - Cliquez sur **"Créer"**
   - Message de succès : "Livre créé avec succès : [Titre]"
   - Le livre apparaît automatiquement dans le catalogue utilisateur
   - Redirection vers `/admin/livres`

#### Exemple de données :
```
Titre: Les Misérables
ISBN: 978-2-07-036822-8
Auteur: Victor Hugo (sélectionner dans la liste)
Année de publication: 1862
Nombre de pages: 1232
Quantité disponible: 5
Description: Roman historique et social...
```

#### 💡 Note importante :
Si l'auteur n'existe pas encore, cliquez sur le lien **"Créer un nouvel auteur"** qui s'ouvre dans un nouvel onglet.

---

### 3️⃣ Modifier un Auteur

1. **Accéder au formulaire**
   - Allez sur `/admin/auteurs`
   - Cliquez sur l'icône **"Modifier"** (crayon jaune) sur la carte de l'auteur
   - URL : `http://localhost:8080/admin/auteurs/{id}/modifier`

2. **Modifier les champs**
   - Les champs sont pré-remplis avec les données existantes
   - Modifiez les informations souhaitées

3. **Valider**
   - Cliquez sur **"Modifier"**
   - Message de succès : "Auteur modifié avec succès : [Nom Complet]"

---

### 4️⃣ Modifier un Livre

1. **Accéder au formulaire**
   - Allez sur `/admin/livres`
   - Cliquez sur l'icône **"Modifier"** (crayon jaune) dans la colonne Actions
   - URL : `http://localhost:8080/admin/livres/{id}/modifier`

2. **Modifier les champs**
   - Les champs sont pré-remplis avec les données existantes
   - Vous pouvez changer l'auteur via la liste déroulante

3. **Valider**
   - Cliquez sur **"Modifier"**
   - Message de succès : "Livre modifié avec succès : [Titre]"

---

### 5️⃣ Supprimer un Auteur ou un Livre

1. **Supprimer un auteur**
   - Sur `/admin/auteurs`, cliquez sur l'icône **"Supprimer"** (poubelle rouge)
   - Confirmez la suppression dans la popup
   - L'auteur est supprimé via l'API REST

2. **Supprimer un livre**
   - Sur `/admin/livres`, cliquez sur l'icône **"Supprimer"** (poubelle rouge)
   - Confirmez la suppression
   - Le livre disparaît du catalogue utilisateur

⚠️ **Attention** : La suppression est définitive !

---

### 6️⃣ Inscription Utilisateur

1. **Accéder au formulaire**
   - Allez sur `/register`
   - URL : `http://localhost:8080/register`

2. **Remplir le formulaire**
   - **Nom*** (obligatoire) : 2-100 caractères
   - **Prénom** (optionnel) : max 100 caractères
   - **Email*** (obligatoire) : format email valide, unique
   - **Mot de passe*** (obligatoire) : minimum 8 caractères
   - **Téléphone** (optionnel) : 10 chiffres
   - **Adresse** (optionnel) : max 200 caractères

3. **Valider**
   - Cliquez sur **"Créer mon compte"**
   - Le rôle **"ROLE_USER"** est attribué automatiquement
   - Le compte est actif par défaut
   - Redirection vers `/login` avec message de succès

#### Exemple de données :
```
Nom: Dupont
Prénom: Marie
Email: marie.dupont@example.com
Mot de passe: motdepasse123
Téléphone: 0612345678
Adresse: 10 Rue de la Paix, 75000 Paris
```

---

## 🔗 Connexion entre Formulaires et Contrôleurs

### Architecture MVC

```
┌─────────────────────┐
│   Templates HTML    │  (Vue)
│  - auteur-form.html │
│  - livre-form.html  │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│   Contrôleurs       │  (Contrôleur)
│ AdminWebController  │
│  - @GetMapping      │
│  - @PostMapping     │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│     Services        │  (Logique métier)
│  - AuteurService    │
│  - LivreService     │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│   Repositories      │  (Accès données)
│ - AuteurRepository  │
│ - LivreRepository   │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│   Base de données   │
│       MySQL         │
└─────────────────────┘
```

### Routes implémentées

#### Auteurs
```java
GET  /admin/auteurs/nouveau          → Affiche le formulaire de création
POST /admin/auteurs/nouveau          → Traite la création
GET  /admin/auteurs/{id}/modifier    → Affiche le formulaire de modification
POST /admin/auteurs/{id}/modifier    → Traite la modification
```

#### Livres
```java
GET  /admin/livres/nouveau           → Affiche le formulaire de création
POST /admin/livres/nouveau           → Traite la création
GET  /admin/livres/{id}/modifier     → Affiche le formulaire de modification
POST /admin/livres/{id}/modifier     → Traite la modification
```

#### Utilisateurs
```java
GET  /register                       → Affiche le formulaire d'inscription
POST /register                       → Traite l'inscription
```

---

## 🧪 Comment tester l'enregistrement

### Test 1 : Créer un auteur

1. Démarrez l'application : `mvn spring-boot:run`
2. Ouvrez votre navigateur : `http://localhost:8080`
3. Connectez-vous en tant qu'admin
4. Allez sur `/admin/auteurs/nouveau`
5. Remplissez le formulaire et soumettez
6. Vérifiez le message de succès
7. Vérifiez dans la base de données :
   ```sql
   SELECT * FROM auteurs ORDER BY id DESC LIMIT 1;
   ```

### Test 2 : Créer un livre

1. Allez sur `/admin/livres/nouveau`
2. Sélectionnez un auteur existant
3. Remplissez tous les champs obligatoires
4. Soumettez le formulaire
5. Vérifiez que le livre apparaît sur `/admin/livres`
6. **Important** : Vérifiez que le livre apparaît aussi sur la page d'accueil `/`
7. Vérifiez dans la base de données :
   ```sql
   SELECT l.*, a.nom, a.prenom 
   FROM livres l 
   JOIN auteurs a ON l.auteur_id = a.id 
   ORDER BY l.id DESC LIMIT 1;
   ```

### Test 3 : Inscription utilisateur

1. Déconnectez-vous (si connecté)
2. Allez sur `/register`
3. Remplissez le formulaire
4. Soumettez
5. Vérifiez la redirection vers `/login`
6. Connectez-vous avec les identifiants créés
7. Vérifiez dans la base de données :
   ```sql
   SELECT id, nom, prenom, email, role, actif 
   FROM utilisateurs 
   WHERE email = 'votre.email@example.com';
   ```

### Test 4 : Pagination utilisateur (6 livres)

1. Créez au moins 10 livres via l'interface admin
2. Allez sur la page d'accueil `/`
3. Vérifiez que seulement **6 livres** sont affichés
4. Vérifiez qu'il y a **3 livres par ligne** (grille 3 colonnes)
5. Cliquez sur "Suivant" pour voir les 4 livres suivants
6. Testez la pagination

---

## 🔍 Validation des données

### Auteur
- ✅ Nom : obligatoire, 2-100 caractères
- ✅ Prénom : optionnel, max 100 caractères
- ✅ Date de naissance : doit être dans le passé
- ✅ Date de décès : doit être après la date de naissance
- ✅ Biographie : max 1000 caractères

### Livre
- ✅ Titre : obligatoire, 2-200 caractères
- ✅ ISBN : obligatoire, format ISBN valide (10 ou 13 chiffres)
- ✅ Auteur : obligatoire (relation Many-to-One)
- ✅ Nombre de pages : obligatoire, minimum 1
- ✅ Quantité disponible : obligatoire, minimum 0
- ✅ Année : optionnel, 1000-2100
- ✅ Description : max 1000 caractères

### Utilisateur
- ✅ Nom : obligatoire, 2-100 caractères
- ✅ Email : obligatoire, format email, unique
- ✅ Mot de passe : obligatoire, minimum 8 caractères (hashé avec BCrypt)
- ✅ Téléphone : optionnel, 10 chiffres
- ✅ Rôle : "ROLE_USER" par défaut
- ✅ Actif : true par défaut

---

## 🎨 Fonctionnalités UX

### Formulaires
- ✨ Compteur de caractères pour biographie/description
- ✨ Validation en temps réel (HTML5 + JavaScript)
- ✨ Messages d'erreur clairs
- ✨ Messages de succès avec redirection
- ✨ Boutons "Annuler" pour revenir en arrière
- ✨ Champs pré-remplis en mode modification

### Catalogue utilisateur
- ✨ Design moderne avec cartes Bootstrap
- ✨ Icônes Font Awesome
- ✨ Badge de disponibilité (vert/rouge)
- ✨ Pagination intuitive
- ✨ Barre de recherche

---

## 🔐 Sécurité

- 🔒 Tous les formulaires admin nécessitent le rôle **ROLE_ADMIN**
- 🔒 Mot de passe hashé avec **BCrypt** lors de l'inscription
- 🔒 Protection CSRF activée (tokens automatiques)
- 🔒 Validation côté serveur (annotations Jakarta)
- 🔒 Email unique vérifié en base de données

---

## 📊 Flux de données

### Création d'un livre par l'admin

```
1. Admin clique sur "Nouveau Livre"
   ↓
2. GET /admin/livres/nouveau
   ↓
3. AdminWebController.afficherFormulaireNouveauLivre()
   ↓
4. Récupère la liste des auteurs
   ↓
5. Affiche livre-form.html
   ↓
6. Admin remplit et soumet le formulaire
   ↓
7. POST /admin/livres/nouveau
   ↓
8. AdminWebController.creerLivre()
   ↓
9. LivreService.creerLivre()
   ↓
10. LivreRepository.save()
    ↓
11. Enregistrement en base MySQL
    ↓
12. Redirection vers /admin/livres
    ↓
13. Le livre apparaît automatiquement sur / (catalogue utilisateur)
```

---

## 🐛 Résolution de problèmes

### Problème : Le formulaire ne s'affiche pas
- ✅ Vérifiez que vous êtes connecté en tant qu'admin
- ✅ Vérifiez l'URL : `/admin/auteurs/nouveau` ou `/admin/livres/nouveau`
- ✅ Vérifiez les logs Spring Boot pour les erreurs

### Problème : Erreur "Auteur non trouvé" lors de la création de livre
- ✅ Assurez-vous d'avoir créé au moins un auteur
- ✅ Vérifiez que l'auteur est bien sélectionné dans la liste déroulante

### Problème : ISBN invalide
- ✅ Format attendu : 10 ou 13 chiffres (tirets autorisés)
- ✅ Exemples valides : `978-2-07-036822-8` ou `2070368228`

### Problème : Email déjà utilisé
- ✅ Chaque email doit être unique
- ✅ Utilisez un autre email ou supprimez l'utilisateur existant

### Problème : Les livres n'apparaissent pas sur la page d'accueil
- ✅ Vérifiez que la quantité disponible > 0
- ✅ Actualisez la page (F5)
- ✅ Vérifiez en base : `SELECT * FROM livres;`

---

## 📝 Résumé des URLs

| Fonctionnalité | URL | Méthode | Accès |
|----------------|-----|---------|-------|
| Liste auteurs | `/admin/auteurs` | GET | Admin |
| Créer auteur | `/admin/auteurs/nouveau` | GET/POST | Admin |
| Modifier auteur | `/admin/auteurs/{id}/modifier` | GET/POST | Admin |
| Liste livres | `/admin/livres` | GET | Admin |
| Créer livre | `/admin/livres/nouveau` | GET/POST | Admin |
| Modifier livre | `/admin/livres/{id}/modifier` | GET/POST | Admin |
| Inscription | `/register` | GET/POST | Public |
| Catalogue | `/` | GET | Public |

---

## ✅ Checklist de test

- [ ] Créer un auteur avec tous les champs
- [ ] Créer un auteur avec seulement le nom
- [ ] Modifier un auteur existant
- [ ] Supprimer un auteur
- [ ] Créer un livre avec tous les champs
- [ ] Créer un livre avec champs obligatoires uniquement
- [ ] Modifier un livre existant
- [ ] Supprimer un livre
- [ ] Vérifier que le livre apparaît sur la page d'accueil
- [ ] Inscrire un nouvel utilisateur
- [ ] Se connecter avec le nouvel utilisateur
- [ ] Vérifier la pagination (6 livres par page)
- [ ] Tester la recherche de livres
- [ ] Vérifier les messages d'erreur
- [ ] Vérifier les messages de succès

---

## 🎓 Conclusion

Tous les formulaires sont maintenant **fonctionnels et connectés à la base de données MySQL**. Les données sont persistantes et les livres ajoutés par l'admin apparaissent automatiquement dans le catalogue utilisateur avec une pagination de 6 livres par page.

Le code est **bien organisé**, **commenté** et suit les **bonnes pratiques Spring Boot** (MVC, Services, Repositories, Validation).

**Bon développement ! 🚀**

# 📡 Documentation API REST - Bibliothèque

## 🔐 Authentification

Toutes les routes `/api/admin/**` nécessitent une authentification avec le rôle `ADMIN`.

### Méthodes d'authentification supportées :
1. **HTTP Basic Authentication** (pour les tests et outils comme Postman)
2. **Form Login** (pour l'interface web)

### Exemple avec curl :
```bash
curl -u admin@bibliotheque.com:admin123 http://localhost:8080/api/admin/livres
```

---

## 📚 API Auteurs

### Lister tous les auteurs (avec pagination)
```http
GET /api/admin/auteurs?page=0&size=10&sort=nom
```

**Paramètres de requête :**
- `page` (optionnel, défaut: 0) : Numéro de la page
- `size` (optionnel, défaut: 10) : Nombre d'éléments par page
- `sort` (optionnel, défaut: nom) : Champ de tri

**Réponse (200 OK) :**
```json
{
  "content": [
    {
      "id": 1,
      "nom": "Hugo",
      "prenom": "Victor",
      "dateNaissance": "1802-02-26",
      "dateDeces": "1885-05-22",
      "nationalite": "Française",
      "biographie": "Écrivain, poète...",
      "livres": []
    }
  ],
  "pageable": {...},
  "totalElements": 5,
  "totalPages": 1
}
```

### Obtenir un auteur par ID
```http
GET /api/admin/auteurs/{id}
```

**Réponse (200 OK) :**
```json
{
  "id": 1,
  "nom": "Hugo",
  "prenom": "Victor",
  "dateNaissance": "1802-02-26",
  "dateDeces": "1885-05-22",
  "nationalite": "Française",
  "biographie": "Écrivain, poète...",
  "livres": [...]
}
```

### Rechercher des auteurs
```http
GET /api/admin/auteurs/recherche?keyword=hugo&page=0&size=10
```

**Paramètres de requête :**
- `keyword` (requis) : Mot-clé à rechercher
- `page` (optionnel) : Numéro de la page
- `size` (optionnel) : Taille de la page

### Créer un auteur
```http
POST /api/admin/auteurs
Content-Type: application/json
```

**Corps de la requête :**
```json
{
  "nom": "Proust",
  "prenom": "Marcel",
  "dateNaissance": "1871-07-10",
  "dateDeces": "1922-11-18",
  "nationalite": "Française",
  "biographie": "Écrivain français..."
}
```

**Réponse (201 Created) :**
```json
{
  "id": 6,
  "nom": "Proust",
  "prenom": "Marcel",
  ...
}
```

### Modifier un auteur
```http
PUT /api/admin/auteurs/{id}
Content-Type: application/json
```

**Corps de la requête :** (même structure que POST)

**Réponse (200 OK) :** Auteur modifié

### Supprimer un auteur
```http
DELETE /api/admin/auteurs/{id}
```

**Réponse (204 No Content)**

### Statistiques des auteurs
```http
GET /api/admin/auteurs/statistiques
```

**Réponse (200 OK) :**
```json
{
  "nombreTotal": 5,
  "auteursRecents": [...]
}
```

---

## 📖 API Livres

### Lister tous les livres (avec pagination)
```http
GET /api/admin/livres?page=0&size=10&sort=titre
```

### Obtenir un livre par ID
```http
GET /api/admin/livres/{id}
```

### Rechercher des livres
```http
GET /api/admin/livres/recherche?keyword=harry&page=0&size=10
```

### Obtenir les livres disponibles
```http
GET /api/admin/livres/disponibles?page=0&size=10
```

### Obtenir les livres d'un auteur
```http
GET /api/admin/livres/auteur/{auteurId}
```

### Obtenir un livre par ISBN
```http
GET /api/admin/livres/isbn/{isbn}
```

### Créer un livre
```http
POST /api/admin/livres
Content-Type: application/json
```

**Corps de la requête :**
```json
{
  "titre": "Le Petit Prince",
  "isbn": "978-2-07-061275-8",
  "nombrePages": 96,
  "anneePublication": 1943,
  "quantiteDisponible": 5,
  "description": "Conte philosophique...",
  "auteur": {
    "id": 1
  }
}
```

**Réponse (201 Created)**

### Modifier un livre
```http
PUT /api/admin/livres/{id}
Content-Type: application/json
```

### Supprimer un livre
```http
DELETE /api/admin/livres/{id}
```

### Statistiques des livres
```http
GET /api/admin/livres/statistiques
```

---

## 📋 API Emprunts

### Lister tous les emprunts
```http
GET /api/admin/emprunts?page=0&size=10
```

### Obtenir un emprunt par ID
```http
GET /api/admin/emprunts/{id}
```

### Obtenir les emprunts en cours
```http
GET /api/admin/emprunts/en-cours?page=0&size=10
```

### Obtenir les emprunts en retard
```http
GET /api/admin/emprunts/en-retard?page=0&size=10
```

### Obtenir les emprunts d'un utilisateur
```http
GET /api/admin/emprunts/utilisateur/{utilisateurId}
```

### Obtenir les emprunts d'un livre
```http
GET /api/admin/emprunts/livre/{livreId}
```

### Obtenir les emprunts par période
```http
GET /api/admin/emprunts/periode?dateDebut=2024-01-01&dateFin=2024-12-31
```

### Créer un emprunt
```http
POST /api/admin/emprunts?livreId=1&utilisateurId=2
```

**Paramètres de requête :**
- `livreId` (requis) : ID du livre à emprunter
- `utilisateurId` (requis) : ID de l'utilisateur

**Réponse (201 Created) :**
```json
{
  "id": 1,
  "livre": {...},
  "utilisateur": {...},
  "dateEmprunt": "2024-10-28",
  "dateRetourPrevue": "2024-11-18",
  "dateRetourEffective": null,
  "statut": "EN_COURS"
}
```

### Retourner un livre
```http
PUT /api/admin/emprunts/{id}/retour
```

**Réponse (200 OK) :** Emprunt mis à jour avec date de retour

### Supprimer un emprunt
```http
DELETE /api/admin/emprunts/{id}
```

### Statistiques des emprunts
```http
GET /api/admin/emprunts/statistiques
```

### Mettre à jour les statuts
```http
POST /api/admin/emprunts/mettre-a-jour-statuts
```

---

## 👥 API Utilisateurs

### Lister tous les utilisateurs
```http
GET /api/admin/utilisateurs?page=0&size=10&sort=nom
```

### Obtenir un utilisateur par ID
```http
GET /api/admin/utilisateurs/{id}
```

### Rechercher des utilisateurs
```http
GET /api/admin/utilisateurs/recherche?keyword=martin&page=0&size=10
```

### Obtenir les utilisateurs par rôle
```http
GET /api/admin/utilisateurs/role/{role}
```

Exemple : `/api/admin/utilisateurs/role/ROLE_ADMIN`

### Obtenir les utilisateurs actifs
```http
GET /api/admin/utilisateurs/actifs
```

### Créer un utilisateur
```http
POST /api/admin/utilisateurs
Content-Type: application/json
```

**Corps de la requête :**
```json
{
  "nom": "Durand",
  "prenom": "Marie",
  "email": "marie.durand@email.com",
  "password": "password123",
  "role": "ROLE_USER",
  "telephone": "0612345678",
  "adresse": "15 Rue de la Paix",
  "actif": true
}
```

**Réponse (201 Created)**

### Modifier un utilisateur
```http
PUT /api/admin/utilisateurs/{id}
Content-Type: application/json
```

### Supprimer un utilisateur
```http
DELETE /api/admin/utilisateurs/{id}
```

### Changer le statut actif
```http
PUT /api/admin/utilisateurs/{id}/statut?actif=true
```

**Paramètres de requête :**
- `actif` (requis) : true ou false

### Changer le rôle
```http
PUT /api/admin/utilisateurs/{id}/role?role=ROLE_ADMIN
```

**Paramètres de requête :**
- `role` (requis) : ROLE_USER ou ROLE_ADMIN

### Statistiques des utilisateurs
```http
GET /api/admin/utilisateurs/statistiques
```

---

## 📊 API Dashboard

### Statistiques globales
```http
GET /api/admin/dashboard/statistiques
```

**Réponse (200 OK) :**
```json
{
  "livres": {
    "total": 8,
    "disponibles": 6
  },
  "auteurs": {
    "total": 5
  },
  "emprunts": {
    "total": 10,
    "enCours": 3,
    "enRetard": 1
  },
  "utilisateurs": {
    "total": 4,
    "actifs": 4,
    "admins": 1,
    "users": 3
  }
}
```

### Résumé du dashboard
```http
GET /api/admin/dashboard/resume
```

**Réponse (200 OK) :**
```json
{
  "totalLivres": 8,
  "totalAuteurs": 5,
  "totalUtilisateurs": 4,
  "empruntsEnCours": 3,
  "empruntsEnRetard": 1
}
```

---

## 🔴 Codes de Réponse HTTP

- **200 OK** : Requête réussie
- **201 Created** : Ressource créée avec succès
- **204 No Content** : Suppression réussie
- **400 Bad Request** : Données invalides
- **401 Unauthorized** : Authentification requise
- **403 Forbidden** : Accès refusé (rôle insuffisant)
- **404 Not Found** : Ressource non trouvée
- **500 Internal Server Error** : Erreur serveur

---

## 🧪 Exemples avec Postman

### Configuration de l'authentification
1. Sélectionnez l'onglet **Authorization**
2. Type : **Basic Auth**
3. Username : `admin@bibliotheque.com`
4. Password : `admin123`

### Exemple de requête POST
```
POST http://localhost:8080/api/admin/livres
Authorization: Basic admin@bibliotheque.com:admin123
Content-Type: application/json

{
  "titre": "Nouveau Livre",
  "isbn": "978-2-12-345678-9",
  "nombrePages": 250,
  "anneePublication": 2024,
  "quantiteDisponible": 3,
  "description": "Description du livre",
  "auteur": {
    "id": 1
  }
}
```

---

## 💡 Conseils d'utilisation

1. **Pagination** : Utilisez toujours la pagination pour les grandes listes
2. **Recherche** : La recherche est insensible à la casse
3. **Validation** : Toutes les données sont validées côté serveur
4. **Transactions** : Les opérations sont transactionnelles
5. **Sécurité** : N'oubliez pas l'authentification pour les routes admin

---

## 🐛 Gestion des Erreurs

Les erreurs sont retournées au format JSON :

```json
{
  "timestamp": "2024-10-28T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/admin/livres"
}
```

---

**Note** : Cette API est conçue pour un usage administratif. Pour une utilisation en production, ajoutez des mécanismes de rate limiting et de monitoring.

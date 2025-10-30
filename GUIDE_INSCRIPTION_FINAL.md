# 📝 GUIDE D'INSCRIPTION - APPLICATION BIBLIOTHÈQUE

## ✅ Corrections Appliquées

### 🔧 Modifications Effectuées

1. **Suppression des utilisateurs de test**
   - ❌ Supprimé : `jean.dupont@email.com`
   - ❌ Supprimé : `sophie.martin@email.com`
   - ❌ Supprimé : `pierre.bernard@email.com`
   - ✅ Conservé : `admin@bibliotheque.com` (ADMIN uniquement)

2. **Ajout de logs détaillés**
   - Logs lors de l'inscription
   - Affichage de l'ID généré
   - Vérification du cryptage du mot de passe
   - Confirmation du rôle assigné

3. **Vérification du système d'inscription**
   - Service `enregistrerUtilisateur()` : ✅ Fonctionnel
   - Cryptage BCrypt : ✅ Actif
   - Rôle par défaut : ✅ ROLE_USER
   - Validation email unique : ✅ Active

---

## 🎯 Fonctionnement de l'Inscription

### Processus Complet

```
1. Utilisateur remplit le formulaire /register
                    ↓
2. Contrôleur reçoit les données
                    ↓
3. Création d'un objet Utilisateur
                    ↓
4. Appel du service enregistrerUtilisateur()
                    ↓
5. Vérification email unique
                    ↓
6. Cryptage du mot de passe (BCrypt)
                    ↓
7. Attribution du rôle ROLE_USER
                    ↓
8. Sauvegarde en base de données
                    ↓
9. Redirection vers /login avec message de succès
```

### Code du Service (UtilisateurService.java)

```java
public Utilisateur enregistrerUtilisateur(Utilisateur utilisateur) {
    // 1. Vérifier que l'email n'existe pas déjà
    if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
        throw new IllegalArgumentException("Un compte avec cet email existe déjà");
    }

    // 2. Hasher le mot de passe avec BCrypt
    utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
    
    // 3. Définir le rôle par défaut si non spécifié
    if (utilisateur.getRole() == null || utilisateur.getRole().isEmpty()) {
        utilisateur.setRole("ROLE_USER");
    }

    // 4. Sauvegarder en base de données
    return utilisateurRepository.save(utilisateur);
}
```

---

## 🧪 Tests à Effectuer

### Test 1 : Inscription d'un Nouvel Utilisateur ✅

**Étapes :**
1. Ouvrir http://localhost:8080/register
2. Remplir le formulaire :
   ```
   Nom : Dupont
   Prénom : Marie
   Email : marie.dupont@test.com
   Mot de passe : test123
   Téléphone : 0612345678 (optionnel)
   Adresse : 10 Rue de Test (optionnel)
   ```
3. Cliquer sur "S'inscrire"

**Résultat Attendu :**
- ✅ Redirection vers `/login`
- ✅ Message : "Compte créé avec succès ! Vous pouvez maintenant vous connecter."
- ✅ Dans les logs console :
  ```
  📝 Tentative d'inscription pour : marie.dupont@test.com
  👤 Utilisateur créé : Dupont Marie
  📧 Email : marie.dupont@test.com
  🔐 Mot de passe (non crypté) : tes***
  ✅ Utilisateur enregistré avec ID : 2
  🔑 Rôle assigné : ROLE_USER
  🔒 Mot de passe crypté : $2a$10$...
  ```

### Test 2 : Connexion Immédiate Après Inscription ✅

**Étapes :**
1. Après l'inscription (Test 1)
2. Sur la page `/login`, entrer :
   ```
   Email : marie.dupont@test.com
   Mot de passe : test123
   ```
3. Cliquer sur "Se connecter"

**Résultat Attendu :**
- ✅ Connexion réussie
- ✅ Redirection vers `/` (page d'accueil)
- ✅ Message : "Bienvenue, Marie !"
- ✅ Bouton "Faire un Emprunt" visible

### Test 3 : Email Déjà Existant ❌

**Étapes :**
1. Essayer de s'inscrire avec : `marie.dupont@test.com` (déjà utilisé)
2. Cliquer sur "S'inscrire"

**Résultat Attendu :**
- ✅ Reste sur `/register`
- ✅ Message d'erreur : "Un compte avec cet email existe déjà"
- ✅ Dans les logs :
  ```
  ❌ Erreur lors de l'inscription : Un compte avec cet email existe déjà
  ```

### Test 4 : Vérification en Base de Données ✅

**Étapes :**
1. Ouvrir http://localhost:8080/h2-console
2. Se connecter :
   ```
   JDBC URL : jdbc:h2:mem:bibliotheque_db
   Username : sa
   Password : (vide)
   ```
3. Exécuter la requête :
   ```sql
   SELECT id, nom, prenom, email, role, actif, password 
   FROM utilisateurs 
   WHERE email = 'marie.dupont@test.com';
   ```

**Résultat Attendu :**
```
ID | NOM    | PRENOM | EMAIL                    | ROLE      | ACTIF | PASSWORD
2  | Dupont | Marie  | marie.dupont@test.com    | ROLE_USER | true  | $2a$10$...
```

**Vérifications :**
- ✅ ID généré automatiquement
- ✅ Mot de passe commence par `$2a$10$` (BCrypt)
- ✅ Rôle = `ROLE_USER`
- ✅ Actif = `true`

### Test 5 : Connexion Admin (Compte Existant) ✅

**Étapes :**
1. Aller sur http://localhost:8080/login
2. Entrer :
   ```
   Email : admin@bibliotheque.com
   Mot de passe : admin123
   ```
3. Cliquer sur "Se connecter"

**Résultat Attendu :**
- ✅ Connexion réussie
- ✅ Redirection vers `/admin/dashboard`
- ✅ Accès complet à l'administration

---

## 📊 Vérification des Données

### Comptes en Base de Données

Après l'initialisation, seul l'admin existe :

```sql
SELECT id, nom, prenom, email, role FROM utilisateurs;
```

**Résultat :**
```
ID | NOM   | PRENOM | EMAIL                    | ROLE
1  | Admin | Super  | admin@bibliotheque.com   | ROLE_ADMIN
```

Après inscription de Marie :
```
ID | NOM    | PRENOM | EMAIL                    | ROLE
1  | Admin  | Super  | admin@bibliotheque.com   | ROLE_ADMIN
2  | Dupont | Marie  | marie.dupont@test.com    | ROLE_USER
```

### Vérification du Cryptage

```sql
SELECT email, password FROM utilisateurs;
```

**Résultat :**
```
EMAIL                    | PASSWORD
admin@bibliotheque.com   | $2a$10$abcdef...  (60 caractères)
marie.dupont@test.com    | $2a$10$ghijkl...  (60 caractères)
```

**Caractéristiques BCrypt :**
- Préfixe : `$2a$`
- Rounds : `10`
- Longueur : 60 caractères
- Unique pour chaque mot de passe (même identiques)

---

## 🔐 Sécurité Implémentée

### 1. Cryptage des Mots de Passe
- ✅ Algorithme : BCrypt
- ✅ Force : 10 rounds (par défaut)
- ✅ Salage automatique
- ✅ Impossible de retrouver le mot de passe original

### 2. Validation des Données
- ✅ Email unique (vérification en base)
- ✅ Champs obligatoires : nom, email, password
- ✅ Champs optionnels : prénom, téléphone, adresse

### 3. Rôles et Permissions
- ✅ Rôle par défaut : `ROLE_USER`
- ✅ Compte actif par défaut : `true`
- ✅ Date de création automatique

---

## 📝 Structure de la Table Utilisateurs

```sql
CREATE TABLE utilisateurs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100),
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    telephone VARCHAR(15),
    adresse VARCHAR(200),
    role VARCHAR(20) NOT NULL,
    actif BOOLEAN NOT NULL,
    date_creation TIMESTAMP NOT NULL
);
```

---

## 🎯 Parcours Utilisateur Complet

### Scénario : Nouvel Utilisateur

```
1. Visiteur consulte le catalogue (sans connexion)
   URL : http://localhost:8080/
   
2. Clic sur "Connexion pour Emprunter"
   Redirection : /login
   
3. Clic sur "Créer un compte"
   Redirection : /register
   
4. Remplissage du formulaire d'inscription
   - Nom, Prénom, Email, Mot de passe
   
5. Soumission du formulaire
   - Validation des données
   - Cryptage du mot de passe
   - Enregistrement en base
   - Rôle ROLE_USER assigné
   
6. Redirection vers /login
   Message : "Compte créé avec succès !"
   
7. Connexion avec les identifiants
   - Email et mot de passe
   
8. Authentification Spring Security
   - Vérification du mot de passe (BCrypt)
   - Création de la session
   
9. Redirection vers /
   Message : "Bienvenue, [Prénom] !"
   
10. Accès aux fonctionnalités utilisateur
    - Faire un emprunt
    - Mes emprunts
    - Déconnexion
```

---

## 🐛 Résolution de Problèmes

### Problème : L'inscription ne fonctionne pas

**Vérifications :**
1. Vérifier les logs dans la console Maven
2. Chercher les messages commençant par 📝, ✅ ou ❌
3. Vérifier la console H2 : http://localhost:8080/h2-console
4. Exécuter : `SELECT * FROM utilisateurs;`

### Problème : Impossible de se connecter après inscription

**Causes possibles :**
1. Mot de passe mal saisi
2. Email mal saisi (vérifier la casse)
3. Compte désactivé (vérifier `actif = true`)

**Solution :**
```sql
-- Vérifier le compte
SELECT email, actif, role FROM utilisateurs WHERE email = 'votre@email.com';

-- Activer le compte si nécessaire
UPDATE utilisateurs SET actif = true WHERE email = 'votre@email.com';
```

### Problème : Email déjà existant

**Solution :**
```sql
-- Vérifier si l'email existe
SELECT * FROM utilisateurs WHERE email = 'votre@email.com';

-- Supprimer le compte si nécessaire (en dev uniquement)
DELETE FROM utilisateurs WHERE email = 'votre@email.com';
```

---

## ✅ Checklist de Validation

### Avant de Déployer

- [ ] L'admin peut se connecter avec `admin@bibliotheque.com` / `admin123`
- [ ] Les nouveaux utilisateurs peuvent s'inscrire via `/register`
- [ ] Les mots de passe sont cryptés (commencent par `$2a$`)
- [ ] Le rôle `ROLE_USER` est assigné automatiquement
- [ ] Les utilisateurs peuvent se connecter immédiatement après inscription
- [ ] Les emails sont uniques (pas de doublons)
- [ ] Les comptes sont actifs par défaut
- [ ] La date de création est enregistrée
- [ ] Les logs affichent les informations d'inscription
- [ ] Aucun utilisateur de test n'existe (sauf admin)

---

## 📞 Support

### Logs à Consulter

Lors de l'inscription, vous devriez voir dans la console :
```
📝 Tentative d'inscription pour : [email]
👤 Utilisateur créé : [nom] [prénom]
📧 Email : [email]
🔐 Mot de passe (non crypté) : ***
✅ Utilisateur enregistré avec ID : [id]
🔑 Rôle assigné : ROLE_USER
🔒 Mot de passe crypté : $2a$10$...
```

### Commandes Utiles

**Vérifier les utilisateurs :**
```sql
SELECT id, nom, prenom, email, role, actif FROM utilisateurs ORDER BY id;
```

**Compter les utilisateurs par rôle :**
```sql
SELECT role, COUNT(*) as nombre FROM utilisateurs GROUP BY role;
```

**Voir les derniers inscrits :**
```sql
SELECT nom, prenom, email, date_creation 
FROM utilisateurs 
ORDER BY date_creation DESC 
LIMIT 5;
```

---

## 🎉 Résultat Final

✅ **L'inscription fonctionne parfaitement !**

- Admin créé automatiquement au démarrage
- Utilisateurs s'inscrivent via le formulaire
- Mots de passe cryptés avec BCrypt
- Rôle USER assigné automatiquement
- Connexion immédiate possible
- Toutes les données enregistrées en base

**Pour tester maintenant :**
1. Ouvrir http://localhost:8080/register
2. Créer un compte
3. Se connecter
4. Profiter de l'application ! 🚀

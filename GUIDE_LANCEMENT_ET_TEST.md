# 🚀 Guide Complet : Lancement et Test de l'Application

## 📋 Table des matières
1. [Prérequis](#prérequis)
2. [Démarrer MySQL](#démarrer-mysql)
3. [Lancer l'application depuis IntelliJ](#lancer-lapplication-depuis-intellij)
4. [Vérifier la connexion à la base de données](#vérifier-la-connexion-à-la-base-de-données)
5. [Tester l'enregistrement des données](#tester-lenregistrement-des-données)
6. [Résolution des problèmes courants](#résolution-des-problèmes-courants)

---

## 🔧 Prérequis

Avant de commencer, assurez-vous d'avoir :
- ✅ **Java 17** ou supérieur installé
- ✅ **MySQL** installé et en cours d'exécution
- ✅ **IntelliJ IDEA** (Community ou Ultimate)
- ✅ **Maven** (intégré dans IntelliJ)

---

## 🗄️ Démarrer MySQL

### Sur Windows

1. **Ouvrir les Services Windows**
   - Appuyez sur `Win + R`
   - Tapez `services.msc` et appuyez sur Entrée

2. **Démarrer le service MySQL**
   - Cherchez "MySQL" ou "MySQL80" dans la liste
   - Clic droit → **Démarrer**
   - Le statut doit afficher "En cours d'exécution"

### Alternative : Ligne de commande

```bash
# Démarrer MySQL
net start MySQL80

# Vérifier que MySQL fonctionne
mysql -u root -p
```

### Créer la base de données (si nécessaire)

```sql
-- Se connecter à MySQL
mysql -u root -p

-- Créer la base de données
CREATE DATABASE IF NOT EXISTS bibliotheque_db;

-- Vérifier
SHOW DATABASES;

-- Quitter
EXIT;
```

> **Note** : L'application créera automatiquement la base de données grâce à `createDatabaseIfNotExist=true` dans `application.properties`.

---

## 🎯 Lancer l'application depuis IntelliJ

### Méthode 1 : Utiliser la classe principale (RECOMMANDÉ)

1. **Ouvrir le projet dans IntelliJ**
   - File → Open → Sélectionnez le dossier `bibliotheque`

2. **Localiser la classe principale**
   - Naviguez vers : `src/main/java/com/bibliotheque/BibliothequeApplication.java`

3. **Lancer l'application**
   - Clic droit sur `BibliothequeApplication.java`
   - Sélectionnez **"Run 'BibliothequeApplication'"**
   - Ou cliquez sur l'icône ▶️ verte à côté de la classe

4. **Raccourci clavier**
   - Ouvrez `BibliothequeApplication.java`
   - Appuyez sur `Shift + F10` (Windows/Linux) ou `Ctrl + R` (Mac)

### Méthode 2 : Utiliser Maven

1. **Ouvrir le terminal IntelliJ**
   - View → Tool Windows → Terminal
   - Ou appuyez sur `Alt + F12`

2. **Exécuter la commande Maven**
   ```bash
   mvn spring-boot:run
   ```

### Méthode 3 : Configuration d'exécution personnalisée

1. **Créer une configuration**
   - Run → Edit Configurations...
   - Cliquez sur **+** → Spring Boot
   - Name : `Bibliotheque App`
   - Main class : `com.bibliotheque.BibliothequeApplication`
   - Cliquez sur **OK**

2. **Lancer la configuration**
   - Sélectionnez "Bibliotheque App" dans la liste déroulante
   - Cliquez sur ▶️ Run

---

## ✅ Vérifier la connexion à la base de données

### 1. Vérifier les logs au démarrage

Lorsque l'application démarre, vous devriez voir dans la console :

```
🚀 Démarrage de l'application...
📊 Configuration de la base de données :
   - URL : jdbc:mysql://localhost:3306/bibliotheque_db
   - Username : root
   - Driver : com.mysql.cj.jdbc.Driver

✅ Connexion à la base de données établie
✅ Tables créées/mises à jour automatiquement (Hibernate DDL)

🌐 Application démarrée sur : http://localhost:8080
```

### 2. Vérifier que le serveur est démarré

Cherchez cette ligne dans les logs :

```
Tomcat started on port(s): 8080 (http) with context path ''
Started BibliothequeApplication in X.XXX seconds
```

### 3. Tester l'accès à l'application

Ouvrez votre navigateur et accédez à :
- **Page d'accueil** : http://localhost:8080
- **Page de connexion** : http://localhost:8080/login
- **Page d'inscription** : http://localhost:8080/register

### 4. Vérifier les tables dans MySQL

```sql
-- Se connecter à MySQL
mysql -u root -p

-- Utiliser la base de données
USE bibliotheque_db;

-- Lister les tables
SHOW TABLES;

-- Vous devriez voir :
-- +---------------------------+
-- | Tables_in_bibliotheque_db |
-- +---------------------------+
-- | auteurs                   |
-- | emprunts                  |
-- | livres                    |
-- | utilisateurs              |
-- +---------------------------+

-- Vérifier la structure d'une table
DESCRIBE utilisateurs;
```

---

## 🧪 Tester l'enregistrement des données

### Test 1 : Créer un utilisateur

1. **Via l'interface web**
   - Allez sur http://localhost:8080/register
   - Remplissez le formulaire :
     - Nom : `Dupont`
     - Prénom : `Jean`
     - Email : `jean.dupont@test.com`
     - Mot de passe : `password123`
   - Cliquez sur **S'inscrire**

2. **Vérifier dans les logs**
   
   Vous devriez voir :
   ```
   📝 Début de l'enregistrement de l'utilisateur : jean.dupont@test.com
   🔐 Hashage du mot de passe pour : jean.dupont@test.com
   🔑 Rôle par défaut assigné : ROLE_USER
   💾 Sauvegarde de l'utilisateur dans la base de données...
   ✅ Utilisateur enregistré avec succès - ID: 1, Email: jean.dupont@test.com, Rôle: ROLE_USER
   ```

3. **Vérifier dans MySQL**
   ```sql
   USE bibliotheque_db;
   
   SELECT id, nom, prenom, email, role, actif 
   FROM utilisateurs;
   
   -- Résultat attendu :
   -- +----+--------+--------+-----------------------+-----------+-------+
   -- | id | nom    | prenom | email                 | role      | actif |
   -- +----+--------+--------+-----------------------+-----------+-------+
   -- |  1 | Dupont | Jean   | jean.dupont@test.com  | ROLE_USER |     1 |
   -- +----+--------+--------+-----------------------+-----------+-------+
   ```

### Test 2 : Se connecter

1. **Via l'interface web**
   - Allez sur http://localhost:8080/login
   - Email : `jean.dupont@test.com`
   - Mot de passe : `password123`
   - Cliquez sur **Se connecter**

2. **Vérification**
   - Vous devriez être redirigé vers la page d'accueil
   - Votre nom devrait apparaître dans le menu

### Test 3 : Créer un emprunt (nécessite des livres)

**Prérequis** : Vous devez d'abord créer un auteur et un livre via l'interface admin.

1. **Se connecter en tant qu'admin**
   - Créez un compte admin via MySQL :
   ```sql
   -- Mot de passe : admin123 (hashé avec BCrypt)
   INSERT INTO utilisateurs (nom, email, password, role, actif, date_creation)
   VALUES ('Admin', 'admin@bibliotheque.com', 
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
           'ROLE_ADMIN', 1, NOW());
   ```

2. **Créer un auteur**
   - Allez sur http://localhost:8080/admin/auteurs/nouveau
   - Nom : `Hugo`
   - Prénom : `Victor`
   - Cliquez sur **Enregistrer**

3. **Créer un livre**
   - Allez sur http://localhost:8080/admin/livres/nouveau
   - Titre : `Les Misérables`
   - ISBN : `978-2-07-036194-3`
   - Auteur : Sélectionnez `Victor Hugo`
   - Nombre de pages : `1500`
   - Quantité disponible : `5`
   - Cliquez sur **Enregistrer**

4. **Créer un emprunt**
   - Déconnectez-vous et reconnectez-vous avec le compte utilisateur
   - Allez sur http://localhost:8080/faire-emprunt
   - Sélectionnez le livre
   - Cliquez sur **Emprunter**

5. **Vérifier dans les logs**
   ```
   📚 Début de création d'emprunt - Livre ID: 1, Utilisateur ID: 1
   📖 Livre trouvé : Les Misérables (Quantité disponible: 5)
   👤 Utilisateur trouvé : Jean Dupont (jean.dupont@test.com)
   📊 Nombre d'emprunts en cours : 0/5
   📅 Dates - Emprunt: 2025-01-15, Retour prévu: 2025-02-05
   🔽 Décrémentation de la quantité du livre...
   💾 Sauvegarde de l'emprunt dans la base de données...
   ✅ Emprunt créé avec succès - ID: 1, Livre: Les Misérables, Utilisateur: Jean Dupont
   ```

6. **Vérifier dans MySQL**
   ```sql
   SELECT e.id, l.titre, u.nom, e.date_emprunt, e.date_retour_prevue, e.statut
   FROM emprunts e
   JOIN livres l ON e.livre_id = l.id
   JOIN utilisateurs u ON e.utilisateur_id = u.id;
   ```

---

## 🔍 Comment savoir si la connexion fonctionne ?

### Signes que la connexion fonctionne ✅

1. **Logs de démarrage sans erreur**
   - Pas de `SQLException`
   - Pas de `Connection refused`
   - Message "Started BibliothequeApplication"

2. **Tables créées automatiquement**
   ```sql
   SHOW TABLES;
   -- Doit afficher : auteurs, emprunts, livres, utilisateurs
   ```

3. **Logs SQL visibles**
   - Grâce à `spring.jpa.show-sql=true`, vous verrez les requêtes SQL dans la console

4. **L'application répond**
   - http://localhost:8080 affiche la page d'accueil

### Signes de problème ❌

1. **Erreur de connexion**
   ```
   Communications link failure
   The last packet sent successfully to the server was 0 milliseconds ago
   ```
   → **Solution** : MySQL n'est pas démarré

2. **Erreur d'authentification**
   ```
   Access denied for user 'root'@'localhost'
   ```
   → **Solution** : Vérifiez le mot de passe dans `application.properties`

3. **Base de données inexistante**
   ```
   Unknown database 'bibliotheque_db'
   ```
   → **Solution** : Créez la base manuellement ou vérifiez l'URL

---

## 🐛 Résolution des problèmes courants

### Problème 1 : MySQL ne démarre pas

**Symptôme** : `Can't connect to MySQL server on 'localhost'`

**Solutions** :
1. Vérifiez que MySQL est installé
2. Démarrez le service MySQL (voir section "Démarrer MySQL")
3. Vérifiez le port (par défaut 3306) :
   ```bash
   netstat -an | findstr 3306
   ```

### Problème 2 : Mot de passe MySQL incorrect

**Symptôme** : `Access denied for user 'root'@'localhost'`

**Solution** : Modifiez `application.properties`
```properties
spring.datasource.password=VOTRE_MOT_DE_PASSE
```

### Problème 3 : Port 8080 déjà utilisé

**Symptôme** : `Port 8080 was already in use`

**Solutions** :
1. Arrêtez l'autre application utilisant le port
2. Ou changez le port dans `application.properties` :
   ```properties
   server.port=8081
   ```

### Problème 4 : Les données ne s'enregistrent pas

**Causes possibles** :
1. ❌ Validation échouée (vérifiez les logs)
2. ❌ Transaction rollback (erreur dans le service)
3. ❌ Contraintes de base de données violées

**Solution** : Activez les logs détaillés (déjà fait) et vérifiez :
```
📝 Début de l'enregistrement...
💾 Sauvegarde dans la base de données...
✅ Enregistré avec succès - ID: X
```

Si vous ne voyez pas "✅ Enregistré avec succès", il y a une erreur avant la sauvegarde.

### Problème 5 : Erreur de validation

**Symptôme** : `ConstraintViolationException`

**Causes** :
- Email invalide
- Champ obligatoire manquant
- Format incorrect (ISBN, téléphone, etc.)

**Solution** : Vérifiez les messages d'erreur dans les logs et corrigez les données.

---

## 📊 Commandes SQL utiles

### Vérifier tous les utilisateurs
```sql
SELECT id, nom, prenom, email, role, actif, date_creation 
FROM utilisateurs;
```

### Vérifier tous les emprunts
```sql
SELECT 
    e.id,
    u.nom AS utilisateur,
    l.titre AS livre,
    e.date_emprunt,
    e.date_retour_prevue,
    e.statut
FROM emprunts e
JOIN utilisateurs u ON e.utilisateur_id = u.id
JOIN livres l ON e.livre_id = l.id
ORDER BY e.date_emprunt DESC;
```

### Vérifier les livres disponibles
```sql
SELECT id, titre, isbn, quantite_disponible 
FROM livres 
WHERE quantite_disponible > 0;
```

### Compter les enregistrements
```sql
SELECT 
    (SELECT COUNT(*) FROM utilisateurs) AS nb_utilisateurs,
    (SELECT COUNT(*) FROM livres) AS nb_livres,
    (SELECT COUNT(*) FROM auteurs) AS nb_auteurs,
    (SELECT COUNT(*) FROM emprunts) AS nb_emprunts;
```

### Supprimer toutes les données (ATTENTION !)
```sql
-- Désactiver les contraintes de clés étrangères
SET FOREIGN_KEY_CHECKS = 0;

-- Vider les tables
TRUNCATE TABLE emprunts;
TRUNCATE TABLE livres;
TRUNCATE TABLE auteurs;
TRUNCATE TABLE utilisateurs;

-- Réactiver les contraintes
SET FOREIGN_KEY_CHECKS = 1;
```

---

## 🎓 Résumé pour débutant

### Pour lancer l'application :
1. ✅ Démarrez MySQL
2. ✅ Ouvrez IntelliJ
3. ✅ Clic droit sur `BibliothequeApplication.java` → Run
4. ✅ Attendez "Started BibliothequeApplication"
5. ✅ Ouvrez http://localhost:8080

### Pour tester l'enregistrement :
1. ✅ Créez un compte sur /register
2. ✅ Vérifiez les logs (✅ Utilisateur enregistré avec succès)
3. ✅ Vérifiez dans MySQL : `SELECT * FROM utilisateurs;`

### Pour vérifier que tout fonctionne :
- ✅ Pas d'erreur rouge dans les logs
- ✅ Message "Started BibliothequeApplication"
- ✅ http://localhost:8080 s'affiche
- ✅ Les tables existent dans MySQL
- ✅ Les données apparaissent dans MySQL après création

---

## 📞 Besoin d'aide ?

Si vous rencontrez toujours des problèmes :
1. Copiez les logs d'erreur complets
2. Vérifiez que MySQL fonctionne : `mysql -u root -p`
3. Vérifiez `application.properties`
4. Consultez les logs détaillés avec les emojis (📝, 💾, ✅, ❌)

**Les corrections apportées** :
- ✅ Validation `@Future` → `@FutureOrPresent` dans `Emprunt.java`
- ✅ Logs détaillés ajoutés dans `UtilisateurService` et `EmpruntService`
- ✅ Configuration MySQL vérifiée dans `application.properties`

# 🚀 Guide de Démarrage Rapide - Bibliothèque

## ✅ Étapes d'installation

### 1. Vérifier les prérequis

Assurez-vous d'avoir installé :
- ✅ Java 17 ou supérieur
- ✅ MySQL 8.0 ou supérieur
- ✅ Maven 3.6 ou supérieur

Vérification :
```bash
java -version
mysql --version
mvn -version
```

### 2. Configurer MySQL

Ouvrez MySQL et créez la base de données :
```sql
CREATE DATABASE bibliotheque_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**Important** : Modifiez le fichier `src/main/resources/application.properties` avec vos identifiants MySQL :
```properties
spring.datasource.username=root
spring.datasource.password=VOTRE_MOT_DE_PASSE
```

### 3. Compiler le projet

Dans le dossier du projet :
```bash
mvn clean install
```

Cette commande va :
- Télécharger toutes les dépendances
- Compiler le code
- Exécuter les tests
- Créer le fichier JAR

### 4. Lancer l'application

```bash
mvn spring-boot:run
```

Ou directement avec le JAR :
```bash
java -jar target/bibliotheque-0.0.1-SNAPSHOT.jar
```

### 5. Vérifier que l'application fonctionne

Ouvrez votre navigateur et accédez à :
```
http://localhost:8080
```

Vous devriez voir la page d'accueil de la bibliothèque.

---

## 🔐 Connexion

### Compte Administrateur
- **URL** : http://localhost:8080/login
- **Email** : `admin@bibliotheque.com`
- **Mot de passe** : `admin123`

### Comptes Utilisateurs
- **Email** : `jean.dupont@email.com` | **Mot de passe** : `user123`
- **Email** : `sophie.martin@email.com` | **Mot de passe** : `user123`
- **Email** : `pierre.bernard@email.com` | **Mot de passe** : `user123`

---

## 🧪 Tester l'API REST

### Avec curl (Windows PowerShell)

#### 1. Obtenir la liste des livres
```powershell
$headers = @{
    Authorization = "Basic " + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("admin@bibliotheque.com:admin123"))
}
Invoke-RestMethod -Uri "http://localhost:8080/api/admin/livres" -Headers $headers -Method Get
```

#### 2. Obtenir les statistiques du dashboard
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/admin/dashboard/statistiques" -Headers $headers -Method Get
```

#### 3. Créer un nouveau livre
```powershell
$body = @{
    titre = "Test Livre"
    isbn = "978-2-99-999999-9"
    nombrePages = 200
    anneePublication = 2024
    quantiteDisponible = 5
    description = "Livre de test"
    auteur = @{
        id = 1
    }
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/admin/livres" -Headers $headers -Method Post -Body $body -ContentType "application/json"
```

### Avec Postman

1. **Téléchargez Postman** : https://www.postman.com/downloads/

2. **Configurez l'authentification** :
   - Ouvrez Postman
   - Créez une nouvelle requête
   - Allez dans l'onglet "Authorization"
   - Type : "Basic Auth"
   - Username : `admin@bibliotheque.com`
   - Password : `admin123`

3. **Testez les endpoints** :
   ```
   GET http://localhost:8080/api/admin/livres
   GET http://localhost:8080/api/admin/auteurs
   GET http://localhost:8080/api/admin/emprunts
   GET http://localhost:8080/api/admin/utilisateurs
   GET http://localhost:8080/api/admin/dashboard/statistiques
   ```

---

## 📊 Données de Test Disponibles

Au démarrage, l'application crée automatiquement :

### Auteurs (5)
- Victor Hugo
- Albert Camus
- J.K. Rowling
- J.R.R. Tolkien
- Émile Zola

### Livres (8)
- Les Misérables
- Notre-Dame de Paris
- L'Étranger
- La Peste
- Harry Potter à l'école des sorciers
- Le Seigneur des Anneaux - La Communauté de l'Anneau
- Germinal
- L'Assommoir

### Utilisateurs (4)
- 1 Administrateur
- 3 Utilisateurs normaux

---

## 🎯 Scénarios de Test

### Scénario 1 : Créer un emprunt

1. Connectez-vous en tant qu'admin
2. Allez sur : `POST http://localhost:8080/api/admin/emprunts?livreId=1&utilisateurId=2`
3. Vérifiez que l'emprunt est créé
4. Vérifiez que la quantité du livre a diminué

### Scénario 2 : Retourner un livre

1. Créez un emprunt (voir scénario 1)
2. Notez l'ID de l'emprunt
3. Allez sur : `PUT http://localhost:8080/api/admin/emprunts/{id}/retour`
4. Vérifiez que le statut est "RETOURNE"
5. Vérifiez que la quantité du livre a augmenté

### Scénario 3 : Rechercher des livres

1. Allez sur : `GET http://localhost:8080/api/admin/livres/recherche?keyword=harry&page=0&size=10`
2. Vérifiez que Harry Potter apparaît dans les résultats

### Scénario 4 : Créer un utilisateur

1. Allez sur : `POST http://localhost:8080/api/admin/utilisateurs`
2. Envoyez le JSON :
```json
{
  "nom": "Test",
  "prenom": "Utilisateur",
  "email": "test@email.com",
  "password": "password123",
  "role": "ROLE_USER",
  "actif": true
}
```
3. Vérifiez que l'utilisateur est créé

---

## 🔍 Vérifier la Base de Données

Connectez-vous à MySQL :
```bash
mysql -u root -p
```

Puis exécutez :
```sql
USE bibliotheque_db;

-- Voir tous les livres
SELECT * FROM livres;

-- Voir tous les auteurs
SELECT * FROM auteurs;

-- Voir tous les emprunts
SELECT * FROM emprunts;

-- Voir tous les utilisateurs
SELECT * FROM utilisateurs;

-- Statistiques
SELECT COUNT(*) as total_livres FROM livres;
SELECT COUNT(*) as total_auteurs FROM auteurs;
SELECT COUNT(*) as total_utilisateurs FROM utilisateurs;
SELECT COUNT(*) as emprunts_en_cours FROM emprunts WHERE statut = 'EN_COURS';
```

---

## ⚠️ Résolution des Problèmes Courants

### Problème : "Access denied for user"
**Solution** : Vérifiez vos identifiants MySQL dans `application.properties`

### Problème : "Port 8080 already in use"
**Solution** : 
1. Arrêtez l'autre application utilisant le port 8080
2. Ou changez le port dans `application.properties` :
```properties
server.port=8081
```

### Problème : "Table doesn't exist"
**Solution** : 
1. Vérifiez que la base de données existe
2. Vérifiez la configuration dans `application.properties`
3. Relancez l'application (Hibernate créera les tables automatiquement)

### Problème : "401 Unauthorized" sur les API
**Solution** : Vérifiez que vous utilisez les bons identifiants d'authentification

### Problème : Les données de test ne sont pas créées
**Solution** : 
1. Supprimez toutes les données de la base
2. Relancez l'application
3. Le DataInitializer s'exécutera automatiquement

---

## 📝 Logs de l'Application

Les logs sont affichés dans la console. Pour plus de détails, vous pouvez modifier le niveau de log dans `application.properties` :

```properties
# Niveau DEBUG pour voir plus de détails
logging.level.com.bibliotheque=DEBUG
logging.level.org.springframework.security=DEBUG
```

---

## 🎓 Prochaines Étapes

1. ✅ Explorez l'API avec Postman
2. ✅ Testez tous les endpoints CRUD
3. ✅ Créez des emprunts et testez les retours
4. ✅ Vérifiez les validations (essayez de créer un livre avec un ISBN invalide)
5. ✅ Testez la pagination et la recherche
6. ✅ Consultez les statistiques du dashboard

---

## 📞 Besoin d'Aide ?

Si vous rencontrez des problèmes :
1. Vérifiez les logs de l'application
2. Consultez la documentation API (`API_DOCUMENTATION.md`)
3. Vérifiez la configuration MySQL
4. Assurez-vous que toutes les dépendances sont installées

---

**Bon développement ! 🚀**

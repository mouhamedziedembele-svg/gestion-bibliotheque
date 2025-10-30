# 🚀 Démarrage Rapide

## ⚡ Méthode 1 : Avec H2 Database (RECOMMANDÉ pour débuter)

**Aucune installation de MySQL requise !**

### Étape 1 : Compiler le projet
```bash
mvn clean install -DskipTests
```

### Étape 2 : Lancer l'application avec H2
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Étape 3 : Accéder à l'application
- **Application** : http://localhost:8080
- **Console H2** : http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:bibliotheque_db`
  - Username: `sa`
  - Password: (laisser vide)

### ✅ Comptes de test
- **Admin** : admin@bibliotheque.com / admin123
- **User** : jean.dupont@email.com / user123

---

## 🐬 Méthode 2 : Avec MySQL (Pour la production)

### Prérequis
1. **Installer MySQL** : https://dev.mysql.com/downloads/installer/
2. **Démarrer MySQL**

### Étape 1 : Créer la base de données
```sql
CREATE DATABASE bibliotheque_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### Étape 2 : Configurer le mot de passe
Modifiez `src/main/resources/application.properties` :
```properties
spring.datasource.password=VOTRE_MOT_DE_PASSE_MYSQL
```

### Étape 3 : Compiler et lancer
```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

### Étape 4 : Accéder à l'application
- **Application** : http://localhost:8080

---

## 🔧 Résolution des Problèmes

### Erreur : "Process terminated with exit code: 1"
**Solution** : Utilisez le profil `dev` avec H2
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Erreur : "Access denied for user 'root'@'localhost'"
**Solution** : Vérifiez le mot de passe MySQL dans `application.properties`

### Erreur : "Communications link failure"
**Solution** : MySQL n'est pas démarré. Démarrez MySQL ou utilisez H2

### Port 8080 déjà utilisé
**Solution** : Changez le port dans `application.properties`
```properties
server.port=8081
```

---

## 📊 Données de Test

Au premier démarrage, l'application crée automatiquement :
- ✅ 1 administrateur
- ✅ 3 utilisateurs
- ✅ 5 auteurs (Hugo, Camus, Rowling, Tolkien, Zola)
- ✅ 8 livres

---

## 🎯 Prochaines Étapes

1. Connectez-vous avec le compte admin
2. Explorez le dashboard
3. Testez les fonctionnalités CRUD
4. Consultez la documentation API : `API_DOCUMENTATION.md`

---

## 💡 Conseils

- **Développement** : Utilisez H2 (profil `dev`)
- **Production** : Utilisez MySQL (profil par défaut)
- **Tests** : `mvn test` (utilise H2 automatiquement)

---

**Bon développement ! 🚀**

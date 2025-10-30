# 🎯 Configuration IntelliJ IDEA - Guide Complet

## 📋 Table des matières
1. [Ouvrir le projet](#ouvrir-le-projet)
2. [Configurer le JDK](#configurer-le-jdk)
3. [Configurer Maven](#configurer-maven)
4. [Créer une configuration d'exécution](#créer-une-configuration-dexécution)
5. [Lancer l'application](#lancer-lapplication)
6. [Déboguer l'application](#déboguer-lapplication)
7. [Raccourcis clavier utiles](#raccourcis-clavier-utiles)

---

## 📂 Ouvrir le projet

### Méthode 1 : Ouvrir un projet existant

1. **Lancer IntelliJ IDEA**
2. **Cliquer sur "Open"** (ou File → Open)
3. **Naviguer vers** : `C:\Users\mdembele\Desktop\bibliotheque`
4. **Sélectionner le dossier** `bibliotheque`
5. **Cliquer sur "OK"**

### Méthode 2 : Depuis l'écran d'accueil

1. **Lancer IntelliJ IDEA**
2. **Cliquer sur "Open"** dans l'écran d'accueil
3. **Sélectionner** le dossier du projet
4. **Attendre** que IntelliJ indexe le projet (barre de progression en bas)

### Vérification

Après ouverture, vous devriez voir :
- ✅ Structure du projet dans le panneau de gauche
- ✅ Fichier `pom.xml` reconnu (icône Maven)
- ✅ Dossiers `src/main/java` et `src/main/resources`
- ✅ Pas d'erreurs rouges dans le code

---

## ☕ Configurer le JDK

### Vérifier le JDK actuel

1. **File → Project Structure** (ou `Ctrl + Alt + Shift + S`)
2. **Aller dans "Project"**
3. **Vérifier "SDK"** : Doit être Java 17 ou supérieur

### Ajouter un JDK si nécessaire

1. **File → Project Structure → Project**
2. **Cliquer sur "SDK" → "Add SDK" → "Download JDK"**
3. **Sélectionner** :
   - Version : **17** (ou 21)
   - Vendor : **Oracle OpenJDK** ou **Amazon Corretto**
4. **Cliquer sur "Download"**
5. **Appliquer** et **OK**

### Vérifier la version du langage

1. **File → Project Structure → Project**
2. **Language level** : Doit être **17 - Sealed types, always-strict floating-point semantics**

---

## 🔧 Configurer Maven

### Vérification automatique

IntelliJ détecte automatiquement le fichier `pom.xml` et configure Maven.

### Vérification manuelle

1. **View → Tool Windows → Maven** (ou cliquer sur l'onglet Maven à droite)
2. **Vérifier** que le projet `bibliotheque` apparaît
3. **Cliquer sur l'icône de rafraîchissement** (🔄) pour télécharger les dépendances

### Télécharger les dépendances

Si les dépendances ne sont pas téléchargées :

1. **Ouvrir le panneau Maven** (à droite)
2. **Clic droit sur le projet** → **Reload project**
3. **Ou exécuter** : `mvn clean install` dans le terminal

### Vérifier les dépendances

1. **Ouvrir** `pom.xml`
2. **Vérifier** qu'il n'y a pas d'erreurs rouges
3. **Les dépendances** doivent être téléchargées dans `External Libraries`

---

## ▶️ Créer une configuration d'exécution

### Méthode automatique (Recommandée)

1. **Ouvrir** `src/main/java/com/bibliotheque/BibliothequeApplication.java`
2. **Chercher** la méthode `main`
3. **Cliquer sur l'icône verte** ▶️ à côté de `public static void main`
4. **Sélectionner** "Run 'BibliothequeApplication.main()'"

IntelliJ crée automatiquement la configuration !

### Méthode manuelle

1. **Run → Edit Configurations...** (ou cliquer sur la liste déroulante en haut à droite)
2. **Cliquer sur "+"** → **Spring Boot**
3. **Configurer** :
   - **Name** : `Bibliotheque App`
   - **Main class** : `com.bibliotheque.BibliothequeApplication`
   - **Use classpath of module** : `bibliotheque`
   - **JRE** : Java 17 ou supérieur
4. **Cliquer sur "Apply"** puis **"OK"**

### Configuration avancée (optionnelle)

Pour ajouter des options JVM ou des variables d'environnement :

1. **Run → Edit Configurations...**
2. **Sélectionner** votre configuration
3. **Modify options** → Cocher ce dont vous avez besoin :
   - **VM options** : `-Xmx512m` (mémoire max)
   - **Environment variables** : `SPRING_PROFILES_ACTIVE=dev`
   - **Program arguments** : `--server.port=8081`

---

## 🚀 Lancer l'application

### Méthode 1 : Bouton Run (Plus simple)

1. **Sélectionner** la configuration dans la liste déroulante (en haut à droite)
2. **Cliquer sur le bouton vert** ▶️ **Run**
3. **Attendre** le message dans la console : `Started BibliothequeApplication`

### Méthode 2 : Raccourci clavier

1. **Ouvrir** `BibliothequeApplication.java`
2. **Appuyer sur** `Shift + F10` (Windows/Linux) ou `Ctrl + R` (Mac)

### Méthode 3 : Menu contextuel

1. **Clic droit** sur `BibliothequeApplication.java`
2. **Sélectionner** "Run 'BibliothequeApplication.main()'"

### Méthode 4 : Terminal Maven

1. **View → Tool Windows → Terminal** (ou `Alt + F12`)
2. **Taper** :
   ```bash
   mvn spring-boot:run
   ```

### Vérifier que l'application fonctionne

Dans la console, vous devriez voir :

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

Started BibliothequeApplication in 5.234 seconds (JVM running for 6.123)
```

**Indicateurs de succès** :
- ✅ Pas d'erreurs rouges
- ✅ Message "Started BibliothequeApplication"
- ✅ Port 8080 mentionné : `Tomcat started on port(s): 8080`
- ✅ Logs SQL visibles (si activés)

---

## 🐛 Déboguer l'application

### Lancer en mode debug

1. **Cliquer sur l'icône de debug** 🐞 (à côté du bouton Run)
2. **Ou appuyer sur** `Shift + F9`

### Ajouter des points d'arrêt (breakpoints)

1. **Ouvrir** un fichier Java (ex: `UtilisateurService.java`)
2. **Cliquer** dans la marge gauche (à côté du numéro de ligne)
3. **Un point rouge** apparaît = breakpoint activé

### Utiliser le debugger

Lorsque l'exécution s'arrête sur un breakpoint :

- **F8** : Exécuter la ligne suivante (Step Over)
- **F7** : Entrer dans la méthode (Step Into)
- **Shift + F8** : Sortir de la méthode (Step Out)
- **F9** : Continuer jusqu'au prochain breakpoint (Resume)

### Inspecter les variables

Dans le panneau **Debugger** (en bas) :
- **Variables** : Voir les valeurs des variables locales
- **Watches** : Ajouter des expressions à surveiller
- **Console** : Voir les logs

---

## ⏹️ Arrêter l'application

### Méthode 1 : Bouton Stop

1. **Cliquer sur le carré rouge** ⏹️ dans la console

### Méthode 2 : Raccourci clavier

1. **Appuyer sur** `Ctrl + F2`

### Méthode 3 : Terminal

1. **Dans le terminal** où l'application tourne
2. **Appuyer sur** `Ctrl + C`

---

## ⌨️ Raccourcis clavier utiles

### Exécution
| Action | Windows/Linux | Mac |
|--------|--------------|-----|
| Lancer l'application | `Shift + F10` | `Ctrl + R` |
| Déboguer l'application | `Shift + F9` | `Ctrl + D` |
| Arrêter l'application | `Ctrl + F2` | `Cmd + F2` |
| Relancer | `Ctrl + F5` | `Cmd + R` |

### Navigation
| Action | Windows/Linux | Mac |
|--------|--------------|-----|
| Rechercher un fichier | `Ctrl + Shift + N` | `Cmd + Shift + O` |
| Rechercher une classe | `Ctrl + N` | `Cmd + O` |
| Aller à la ligne | `Ctrl + G` | `Cmd + L` |
| Rechercher partout | `Double Shift` | `Double Shift` |

### Édition
| Action | Windows/Linux | Mac |
|--------|--------------|-----|
| Formater le code | `Ctrl + Alt + L` | `Cmd + Alt + L` |
| Optimiser les imports | `Ctrl + Alt + O` | `Cmd + Alt + O` |
| Complétion de code | `Ctrl + Space` | `Ctrl + Space` |
| Renommer | `Shift + F6` | `Shift + F6` |

### Outils
| Action | Windows/Linux | Mac |
|--------|--------------|-----|
| Ouvrir le terminal | `Alt + F12` | `Alt + F12` |
| Structure du projet | `Ctrl + Alt + Shift + S` | `Cmd + ;` |
| Panneau Maven | `Ctrl + E` puis taper "Maven" | `Cmd + E` |

---

## 🔍 Vérifier la connexion à la base de données

### Configurer la connexion dans IntelliJ (optionnel)

IntelliJ Ultimate permet de se connecter directement à MySQL :

1. **View → Tool Windows → Database**
2. **Cliquer sur "+"** → **Data Source** → **MySQL**
3. **Configurer** :
   - **Host** : `localhost`
   - **Port** : `3306`
   - **Database** : `bibliotheque_db`
   - **User** : `root`
   - **Password** : (votre mot de passe)
4. **Test Connection** → Doit afficher "Successful"
5. **OK**

Vous pouvez maintenant explorer la base de données directement dans IntelliJ !

---

## 📊 Panneau de logs

### Comprendre les logs

Dans la console d'exécution, vous verrez :

```
📝 Début de l'enregistrement de l'utilisateur : test@test.com
🔐 Hashage du mot de passe pour : test@test.com
💾 Sauvegarde de l'utilisateur dans la base de données...
✅ Utilisateur enregistré avec succès - ID: 1
```

### Filtrer les logs

1. **Cliquer sur l'icône d'engrenage** ⚙️ dans la console
2. **Sélectionner** le niveau de log :
   - **DEBUG** : Tous les logs (très verbeux)
   - **INFO** : Logs informatifs (recommandé)
   - **WARN** : Avertissements uniquement
   - **ERROR** : Erreurs uniquement

---

## ⚠️ Problèmes courants

### Problème 1 : "Cannot resolve symbol 'SpringApplication'"

**Cause** : Dépendances Maven non téléchargées

**Solution** :
1. Panneau Maven → Clic droit → **Reload project**
2. Ou : `mvn clean install` dans le terminal

### Problème 2 : "SDK is not defined"

**Cause** : JDK non configuré

**Solution** :
1. File → Project Structure → Project
2. SDK → Add SDK → Download JDK
3. Sélectionner Java 17

### Problème 3 : "Port 8080 already in use"

**Cause** : Une autre application utilise le port 8080

**Solution** :
1. Arrêter l'autre application
2. Ou modifier `application.properties` :
   ```properties
   server.port=8081
   ```

### Problème 4 : Logs SQL non visibles

**Cause** : Configuration de logs

**Solution** :
Vérifier dans `application.properties` :
```properties
spring.jpa.show-sql=true
logging.level.com.bibliotheque=DEBUG
```

---

## 🎓 Conseils pour débutants

### 1. Toujours vérifier la console

Après avoir lancé l'application, lisez les logs :
- ✅ Pas d'erreurs rouges = Bon
- ❌ Erreurs rouges = Problème à résoudre

### 2. Utiliser l'auto-complétion

Tapez `Ctrl + Space` pour voir les suggestions de code.

### 3. Formater le code régulièrement

Appuyez sur `Ctrl + Alt + L` pour formater automatiquement votre code.

### 4. Utiliser les breakpoints

Pour comprendre le flux d'exécution, ajoutez des breakpoints et lancez en mode debug.

### 5. Lire les messages d'erreur

IntelliJ affiche des messages d'erreur clairs. Lisez-les attentivement !

---

## 📚 Ressources utiles

### Documentation IntelliJ
- [IntelliJ IDEA Documentation](https://www.jetbrains.com/idea/documentation/)
- [Spring Boot in IntelliJ IDEA](https://www.jetbrains.com/help/idea/spring-boot.html)

### Raccourcis clavier
- [IntelliJ Keyboard Shortcuts](https://www.jetbrains.com/help/idea/mastering-keyboard-shortcuts.html)

---

## ✅ Checklist de configuration

Avant de lancer l'application, vérifiez :

- [ ] Projet ouvert dans IntelliJ
- [ ] JDK 17 ou supérieur configuré
- [ ] Dépendances Maven téléchargées
- [ ] Pas d'erreurs rouges dans le code
- [ ] MySQL démarré
- [ ] Configuration d'exécution créée
- [ ] `application.properties` configuré correctement

---

## 🚀 Commande rapide

Pour lancer rapidement l'application :

1. **Ouvrir IntelliJ**
2. **Ouvrir** `BibliothequeApplication.java`
3. **Appuyer sur** `Shift + F10`
4. **Attendre** "Started BibliothequeApplication"
5. **Ouvrir** http://localhost:8080

C'est tout ! 🎉

---

**Date** : 29 octobre 2025
**Version IntelliJ** : Compatible avec toutes les versions récentes
**Niveau** : Débutant à Intermédiaire

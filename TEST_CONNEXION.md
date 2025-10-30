# 🔐 Test de Connexion

## ✅ Corrections Appliquées

1. **Correction du double préfixe ROLE_** dans `CustomUserDetailsService`
   - Le problème : `.roles()` ajoute automatiquement "ROLE_", mais nos utilisateurs ont déjà "ROLE_ADMIN" ou "ROLE_USER"
   - Solution : On enlève le préfixe avant de passer le rôle à `.roles()`

2. **Bean BCryptPasswordEncoder unique** dans `SecurityConfig`
   - Création d'un bean unique pour l'encodage des mots de passe
   - Garantit la cohérence entre l'encodage et la vérification

3. **Vérification du compte actif**
   - Ajout de la vérification que le compte est actif avant l'authentification

## 🧪 Tests à Effectuer

### Test 1 : Connexion Admin
1. Ouvrir : http://localhost:8080/login
2. Email : `admin@bibliotheque.com`
3. Mot de passe : `admin123`
4. **Résultat attendu** : Redirection vers `/admin/dashboard`

### Test 2 : Connexion Utilisateur
1. Ouvrir : http://localhost:8080/login
2. Email : `jean.dupont@email.com`
3. Mot de passe : `user123`
4. **Résultat attendu** : Redirection vers `/` (catalogue)

### Test 3 : Connexion Échouée
1. Ouvrir : http://localhost:8080/login
2. Email : `test@test.com`
3. Mot de passe : `wrongpassword`
4. **Résultat attendu** : Message d'erreur "Email ou mot de passe incorrect"

### Test 4 : Inscription
1. Ouvrir : http://localhost:8080/register
2. Remplir le formulaire
3. **Résultat attendu** : Redirection vers `/login` avec message de succès

## 🔍 Vérification dans la Console H2

Si la connexion ne fonctionne toujours pas, vérifiez la base de données :

1. Ouvrir : http://localhost:8080/h2-console
2. JDBC URL : `jdbc:h2:mem:bibliotheque_db`
3. Username : `sa`
4. Password : (laisser vide)

### Requête SQL pour vérifier les utilisateurs :
```sql
SELECT id, email, nom, prenom, role, actif FROM utilisateurs;
```

### Requête pour voir les mots de passe encodés :
```sql
SELECT email, password, role FROM utilisateurs WHERE email = 'admin@bibliotheque.com';
```

Le mot de passe doit commencer par `$2a$` (BCrypt).

## 🐛 Débogage

Si la connexion échoue encore :

1. **Vérifier les logs** dans la console Maven
   - Chercher : `UsernameNotFoundException`
   - Chercher : `BadCredentialsException`

2. **Activer le debug Spring Security**
   - Déjà activé dans `application.properties`
   - Regarder les logs pour voir le processus d'authentification

3. **Vérifier que le rôle est correct**
   ```sql
   SELECT role FROM utilisateurs WHERE email = 'admin@bibliotheque.com';
   ```
   - Doit retourner : `ROLE_ADMIN`

## 📝 Notes Importantes

- Les mots de passe sont encodés avec BCrypt
- Les rôles doivent avoir le préfixe `ROLE_` dans la base de données
- Spring Security enlève automatiquement le préfixe lors de l'utilisation de `.roles()`
- Les comptes doivent être actifs (`actif = true`)

---

**Si tout fonctionne correctement, vous devriez pouvoir vous connecter avec les comptes de test ! 🎉**

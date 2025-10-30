# Script PowerShell pour configurer PostgreSQL pour l'application Bibliothèque
# Exécuter en tant qu'administrateur si nécessaire

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Configuration PostgreSQL - Bibliothèque" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Vérifier si PostgreSQL est installé
Write-Host "1. Vérification de l'installation PostgreSQL..." -ForegroundColor Yellow

$psqlPath = Get-Command psql -ErrorAction SilentlyContinue
if (-not $psqlPath) {
    Write-Host "❌ PostgreSQL n'est pas installé ou n'est pas dans le PATH" -ForegroundColor Red
    Write-Host "   Téléchargez-le depuis : https://www.postgresql.org/download/windows/" -ForegroundColor Yellow
    exit 1
}

Write-Host "✅ PostgreSQL trouvé : $($psqlPath.Source)" -ForegroundColor Green
Write-Host ""

# 2. Vérifier si le service PostgreSQL est démarré
Write-Host "2. Vérification du service PostgreSQL..." -ForegroundColor Yellow

$pgService = Get-Service -Name "postgresql*" -ErrorAction SilentlyContinue | Select-Object -First 1

if ($pgService) {
    Write-Host "   Service trouvé : $($pgService.Name)" -ForegroundColor Cyan
    
    if ($pgService.Status -eq "Running") {
        Write-Host "✅ Le service PostgreSQL est démarré" -ForegroundColor Green
    } else {
        Write-Host "⚠️  Le service PostgreSQL est arrêté. Tentative de démarrage..." -ForegroundColor Yellow
        try {
            Start-Service $pgService.Name
            Write-Host "✅ Service démarré avec succès" -ForegroundColor Green
        } catch {
            Write-Host "❌ Impossible de démarrer le service. Démarrez-le manuellement." -ForegroundColor Red
            Write-Host "   Commande : Start-Service $($pgService.Name)" -ForegroundColor Yellow
            exit 1
        }
    }
} else {
    Write-Host "⚠️  Service PostgreSQL non trouvé" -ForegroundColor Yellow
    Write-Host "   Vérifiez que PostgreSQL est correctement installé" -ForegroundColor Yellow
}

Write-Host ""

# 3. Demander le mot de passe PostgreSQL
Write-Host "3. Configuration de la connexion..." -ForegroundColor Yellow
$password = Read-Host "   Entrez le mot de passe de l'utilisateur 'postgres'" -AsSecureString
$BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)
$plainPassword = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)

# 4. Tester la connexion
Write-Host ""
Write-Host "4. Test de la connexion à PostgreSQL..." -ForegroundColor Yellow

$env:PGPASSWORD = $plainPassword
$testConnection = psql -U postgres -c "SELECT version();" 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Connexion réussie à PostgreSQL" -ForegroundColor Green
} else {
    Write-Host "❌ Échec de la connexion. Vérifiez le mot de passe." -ForegroundColor Red
    Write-Host "   Erreur : $testConnection" -ForegroundColor Red
    exit 1
}

Write-Host ""

# 5. Vérifier si la base de données existe déjà
Write-Host "5. Vérification de la base de données 'bibliotheque_db'..." -ForegroundColor Yellow

$checkDb = psql -U postgres -lqt 2>&1 | Select-String -Pattern "bibliotheque_db"

if ($checkDb) {
    Write-Host "⚠️  La base de données 'bibliotheque_db' existe déjà" -ForegroundColor Yellow
    $response = Read-Host "   Voulez-vous la supprimer et la recréer ? (o/N)"
    
    if ($response -eq "o" -or $response -eq "O") {
        Write-Host "   Suppression de la base de données..." -ForegroundColor Yellow
        psql -U postgres -c "DROP DATABASE IF EXISTS bibliotheque_db;" 2>&1 | Out-Null
        Write-Host "✅ Base de données supprimée" -ForegroundColor Green
    } else {
        Write-Host "✅ Conservation de la base de données existante" -ForegroundColor Green
        Write-Host ""
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host "Configuration terminée !" -ForegroundColor Green
        Write-Host "========================================" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "Vous pouvez maintenant lancer l'application :" -ForegroundColor Yellow
        Write-Host "   mvn spring-boot:run" -ForegroundColor Cyan
        exit 0
    }
}

# 6. Créer la base de données
Write-Host ""
Write-Host "6. Création de la base de données 'bibliotheque_db'..." -ForegroundColor Yellow

$createDb = psql -U postgres -c "CREATE DATABASE bibliotheque_db WITH OWNER = postgres ENCODING = 'UTF8';" 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Base de données créée avec succès" -ForegroundColor Green
} else {
    Write-Host "❌ Erreur lors de la création de la base de données" -ForegroundColor Red
    Write-Host "   Erreur : $createDb" -ForegroundColor Red
    exit 1
}

# 7. Vérifier la création
Write-Host ""
Write-Host "7. Vérification finale..." -ForegroundColor Yellow

$verifyDb = psql -U postgres -d bibliotheque_db -c "SELECT current_database();" 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Connexion à 'bibliotheque_db' réussie" -ForegroundColor Green
} else {
    Write-Host "❌ Impossible de se connecter à la base de données" -ForegroundColor Red
    exit 1
}

# 8. Mettre à jour application.properties si nécessaire
Write-Host ""
Write-Host "8. Configuration de l'application..." -ForegroundColor Yellow

$appPropsPath = "src\main\resources\application.properties"
if (Test-Path $appPropsPath) {
    $content = Get-Content $appPropsPath -Raw
    
    # Vérifier si le mot de passe est "postgres"
    if ($plainPassword -ne "postgres") {
        Write-Host "⚠️  Votre mot de passe PostgreSQL n'est pas 'postgres'" -ForegroundColor Yellow
        Write-Host "   Mettez à jour le fichier application.properties :" -ForegroundColor Yellow
        Write-Host "   spring.datasource.password=$plainPassword" -ForegroundColor Cyan
    } else {
        Write-Host "✅ Configuration par défaut compatible" -ForegroundColor Green
    }
} else {
    Write-Host "⚠️  Fichier application.properties non trouvé" -ForegroundColor Yellow
}

# Nettoyer le mot de passe de l'environnement
Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue

# 9. Résumé
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Configuration terminée avec succès ! ✅" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Informations de connexion :" -ForegroundColor Yellow
Write-Host "  • Host     : localhost" -ForegroundColor Cyan
Write-Host "  • Port     : 5432" -ForegroundColor Cyan
Write-Host "  • Database : bibliotheque_db" -ForegroundColor Cyan
Write-Host "  • Username : postgres" -ForegroundColor Cyan
Write-Host ""
Write-Host "Prochaines étapes :" -ForegroundColor Yellow
Write-Host "  1. Compiler le projet : mvn clean install" -ForegroundColor Cyan
Write-Host "  2. Lancer l'application : mvn spring-boot:run" -ForegroundColor Cyan
Write-Host "  3. Accéder à l'application : http://localhost:8080" -ForegroundColor Cyan
Write-Host ""
Write-Host "Les tables seront créées automatiquement au premier démarrage." -ForegroundColor Green
Write-Host ""

# Script pour mettre à jour tous les liens de déconnexion dans les pages admin

$files = @(
    "src\main\resources\templates\admin\livres.html",
    "src\main\resources\templates\admin\auteurs.html",
    "src\main\resources\templates\admin\emprunts.html",
    "src\main\resources\templates\admin\utilisateurs.html"
)

$oldPattern = '<a href="/logout"><i class="fas fa-sign-out-alt me-2"></i> Déconnexion</a>'
$newPattern = @'
<form th:action="@{/logout}" method="post" style="margin: 0;">
                        <button type="submit" style="width: 100%; text-align: left; background: none; border: none; color: white; padding: 15px 20px; cursor: pointer; transition: all 0.3s; display: block;">
                            <i class="fas fa-sign-out-alt me-2"></i> Déconnexion
                        </button>
                    </form>
'@

foreach ($file in $files) {
    if (Test-Path $file) {
        Write-Host "Mise à jour de $file..."
        $content = Get-Content $file -Raw -Encoding UTF8
        $content = $content -replace [regex]::Escape($oldPattern), $newPattern
        Set-Content $file -Value $content -Encoding UTF8 -NoNewline
        Write-Host "✓ $file mis à jour" -ForegroundColor Green
    } else {
        Write-Host "✗ $file introuvable" -ForegroundColor Red
    }
}

Write-Host "`n✅ Mise à jour terminée!" -ForegroundColor Green
Write-Host "Redémarrez l'application pour appliquer les changements."

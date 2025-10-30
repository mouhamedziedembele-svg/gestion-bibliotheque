package com.bibliotheque.controller.admin;

import com.bibliotheque.service.AuteurService;
import com.bibliotheque.service.EmpruntService;
import com.bibliotheque.service.LivreService;
import com.bibliotheque.service.UtilisateurService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur REST pour le tableau de bord administrateur.
 * Fournit les statistiques globales de la bibliothèque.
 */
@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final AuteurService auteurService;
    private final LivreService livreService;
    private final EmpruntService empruntService;
    private final UtilisateurService utilisateurService;

    public AdminDashboardController(
            AuteurService auteurService,
            LivreService livreService,
            EmpruntService empruntService,
            UtilisateurService utilisateurService) {
        this.auteurService = auteurService;
        this.livreService = livreService;
        this.empruntService = empruntService;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Récupère les statistiques globales du système
     * GET /api/admin/dashboard/statistiques
     * @return Map contenant toutes les statistiques
     */
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> obtenirStatistiquesGlobales() {
        Map<String, Object> stats = new HashMap<>();
        
        // Statistiques des livres
        Map<String, Object> livresStats = new HashMap<>();
        livresStats.put("total", livreService.compterLivres());
        livresStats.put("disponibles", livreService.obtenirLivresDisponibles().size());
        stats.put("livres", livresStats);
        
        // Statistiques des auteurs
        Map<String, Object> auteursStats = new HashMap<>();
        auteursStats.put("total", auteurService.compterAuteurs());
        stats.put("auteurs", auteursStats);
        
        // Statistiques des emprunts
        Map<String, Object> empruntsStats = new HashMap<>();
        empruntsStats.put("total", empruntService.compterEmprunts());
        empruntsStats.put("enCours", empruntService.obtenirEmpruntsEnCours().size());
        empruntsStats.put("enRetard", empruntService.obtenirEmpruntsEnRetard().size());
        stats.put("emprunts", empruntsStats);
        
        // Statistiques des utilisateurs
        Map<String, Object> utilisateursStats = new HashMap<>();
        utilisateursStats.put("total", utilisateurService.compterUtilisateurs());
        utilisateursStats.put("actifs", utilisateurService.compterUtilisateursActifs());
        utilisateursStats.put("admins", utilisateurService.compterParRole("ROLE_ADMIN"));
        utilisateursStats.put("users", utilisateurService.compterParRole("ROLE_USER"));
        stats.put("utilisateurs", utilisateursStats);
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Récupère un résumé rapide pour le dashboard
     * GET /api/admin/dashboard/resume
     * @return Map contenant le résumé
     */
    @GetMapping("/resume")
    public ResponseEntity<Map<String, Long>> obtenirResume() {
        Map<String, Long> resume = new HashMap<>();
        resume.put("totalLivres", livreService.compterLivres());
        resume.put("totalAuteurs", auteurService.compterAuteurs());
        resume.put("totalUtilisateurs", utilisateurService.compterUtilisateurs());
        resume.put("empruntsEnCours", (long) empruntService.obtenirEmpruntsEnCours().size());
        resume.put("empruntsEnRetard", (long) empruntService.obtenirEmpruntsEnRetard().size());
        return ResponseEntity.ok(resume);
    }
}

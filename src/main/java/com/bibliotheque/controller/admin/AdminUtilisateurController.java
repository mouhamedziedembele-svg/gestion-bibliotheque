package com.bibliotheque.controller.admin;

import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour la gestion des utilisateurs (partie admin).
 * Accessible uniquement aux administrateurs.
 * Fournit les endpoints pour le CRUD complet des utilisateurs.
 */
@RestController
@RequestMapping("/api/admin/utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUtilisateurController {

    private final UtilisateurService utilisateurService;

    public AdminUtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /**
     * Récupère tous les utilisateurs avec pagination
     * GET /api/admin/utilisateurs?page=0&size=10&sort=nom,asc
     */
    @GetMapping
    public ResponseEntity<Page<Utilisateur>> obtenirTousLesUtilisateurs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nom") String sort) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<Utilisateur> utilisateurs = utilisateurService.obtenirTousLesUtilisateurs(pageable);
        return ResponseEntity.ok(utilisateurs);
    }

    /**
     * Récupère un utilisateur par son ID
     * GET /api/admin/utilisateurs/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Utilisateur> obtenirUtilisateurParId(@PathVariable Long id) {
        return utilisateurService.obtenirUtilisateurParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Recherche des utilisateurs par mot-clé avec pagination
     * GET /api/admin/utilisateurs/recherche?keyword=martin&page=0&size=10
     */
    @GetMapping("/recherche")
    public ResponseEntity<Page<Utilisateur>> rechercherUtilisateurs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom"));
        Page<Utilisateur> utilisateurs = utilisateurService.rechercherUtilisateurs(keyword, pageable);
        return ResponseEntity.ok(utilisateurs);
    }

    /**
     * Récupère les utilisateurs par rôle
     * GET /api/admin/utilisateurs/role/{role}
     */
    @GetMapping("/role/{role}")
    public ResponseEntity<List<Utilisateur>> obtenirUtilisateursParRole(@PathVariable String role) {
        List<Utilisateur> utilisateurs = utilisateurService.obtenirUtilisateursParRole(role);
        return ResponseEntity.ok(utilisateurs);
    }

    /**
     * Récupère les utilisateurs actifs
     * GET /api/admin/utilisateurs/actifs
     */
    @GetMapping("/actifs")
    public ResponseEntity<List<Utilisateur>> obtenirUtilisateursActifs() {
        List<Utilisateur> utilisateurs = utilisateurService.obtenirUtilisateursActifs();
        return ResponseEntity.ok(utilisateurs);
    }

    /**
     * Crée un nouvel utilisateur
     * POST /api/admin/utilisateurs
     */
    @PostMapping
    public ResponseEntity<Utilisateur> creerUtilisateur(@Valid @RequestBody Utilisateur utilisateur) {
        try {
            Utilisateur utilisateurCree = utilisateurService.creerUtilisateur(utilisateur);
            return ResponseEntity.status(HttpStatus.CREATED).body(utilisateurCree);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Met à jour un utilisateur existant
     * PUT /api/admin/utilisateurs/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Utilisateur> modifierUtilisateur(
            @PathVariable Long id,
            @Valid @RequestBody Utilisateur utilisateur) {
        try {
            Utilisateur utilisateurModifie = utilisateurService.modifierUtilisateur(id, utilisateur);
            return ResponseEntity.ok(utilisateurModifie);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Supprime un utilisateur
     * DELETE /api/admin/utilisateurs/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerUtilisateur(@PathVariable Long id) {
        try {
            utilisateurService.supprimerUtilisateur(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Active ou désactive un compte utilisateur
     * PUT /api/admin/utilisateurs/{id}/statut?actif=true
     */
    @PutMapping("/{id}/statut")
    public ResponseEntity<Utilisateur> changerStatutActif(
            @PathVariable Long id,
            @RequestParam boolean actif) {
        try {
            Utilisateur utilisateur = utilisateurService.changerStatutActif(id, actif);
            return ResponseEntity.ok(utilisateur);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Change le rôle d'un utilisateur
     * PUT /api/admin/utilisateurs/{id}/role?role=ROLE_ADMIN
     */
    @PutMapping("/{id}/role")
    public ResponseEntity<Utilisateur> changerRole(
            @PathVariable Long id,
            @RequestParam String role) {
        try {
            Utilisateur utilisateur = utilisateurService.changerRole(id, role);
            return ResponseEntity.ok(utilisateur);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupère les statistiques des utilisateurs
     * GET /api/admin/utilisateurs/statistiques
     */
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("nombreTotal", utilisateurService.compterUtilisateurs());
        stats.put("nombreActifs", utilisateurService.compterUtilisateursActifs());
        stats.put("nombreAdmins", utilisateurService.compterParRole("ROLE_ADMIN"));
        stats.put("nombreUsers", utilisateurService.compterParRole("ROLE_USER"));
        return ResponseEntity.ok(stats);
    }
}

package com.bibliotheque.controller.admin;

import com.bibliotheque.model.Emprunt;
import com.bibliotheque.service.EmpruntService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour la gestion des emprunts (partie admin).
 * Accessible uniquement aux administrateurs.
 * Fournit les endpoints pour gérer les emprunts.
 */
@RestController
@RequestMapping("/api/admin/emprunts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminEmpruntController {

    private final EmpruntService empruntService;

    public AdminEmpruntController(EmpruntService empruntService) {
        this.empruntService = empruntService;
    }

    /**
     * Récupère tous les emprunts avec pagination
     * GET /api/admin/emprunts?page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Page<Emprunt>> obtenirTousLesEmprunts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateEmprunt"));
        Page<Emprunt> emprunts = empruntService.obtenirTousLesEmprunts(pageable);
        return ResponseEntity.ok(emprunts);
    }

    /**
     * Récupère un emprunt par son ID
     * GET /api/admin/emprunts/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Emprunt> obtenirEmpruntParId(@PathVariable Long id) {
        return empruntService.obtenirEmpruntParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Récupère les emprunts en cours avec pagination
     * GET /api/admin/emprunts/en-cours?page=0&size=10
     */
    @GetMapping("/en-cours")
    public ResponseEntity<Page<Emprunt>> obtenirEmpruntsEnCours(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Emprunt> emprunts = empruntService.obtenirEmpruntsEnCours(pageable);
        return ResponseEntity.ok(emprunts);
    }

    /**
     * Récupère les emprunts en retard avec pagination
     * GET /api/admin/emprunts/en-retard?page=0&size=10
     */
    @GetMapping("/en-retard")
    public ResponseEntity<Page<Emprunt>> obtenirEmpruntsEnRetard(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Emprunt> emprunts = empruntService.obtenirEmpruntsEnRetard(pageable);
        return ResponseEntity.ok(emprunts);
    }

    /**
     * Récupère les emprunts d'un utilisateur
     * GET /api/admin/emprunts/utilisateur/{utilisateurId}
     */
    @GetMapping("/utilisateur/{utilisateurId}")
    public ResponseEntity<List<Emprunt>> obtenirEmpruntsParUtilisateur(@PathVariable Long utilisateurId) {
        List<Emprunt> emprunts = empruntService.obtenirEmpruntsParUtilisateur(utilisateurId);
        return ResponseEntity.ok(emprunts);
    }

    /**
     * Récupère les emprunts d'un livre
     * GET /api/admin/emprunts/livre/{livreId}
     */
    @GetMapping("/livre/{livreId}")
    public ResponseEntity<List<Emprunt>> obtenirEmpruntsParLivre(@PathVariable Long livreId) {
        List<Emprunt> emprunts = empruntService.obtenirEmpruntsParLivre(livreId);
        return ResponseEntity.ok(emprunts);
    }

    /**
     * Récupère les emprunts par période
     * GET /api/admin/emprunts/periode?dateDebut=2024-01-01&dateFin=2024-12-31
     */
    @GetMapping("/periode")
    public ResponseEntity<List<Emprunt>> obtenirEmpruntsParPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        
        List<Emprunt> emprunts = empruntService.obtenirEmpruntsParPeriode(dateDebut, dateFin);
        return ResponseEntity.ok(emprunts);
    }

    /**
     * Crée un nouvel emprunt
     * POST /api/admin/emprunts?livreId=1&utilisateurId=2
     */
    @PostMapping
    public ResponseEntity<Emprunt> creerEmprunt(
            @RequestParam Long livreId,
            @RequestParam Long utilisateurId) {
        try {
            Emprunt emprunt = empruntService.creerEmprunt(livreId, utilisateurId);
            return ResponseEntity.status(HttpStatus.CREATED).body(emprunt);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Enregistre le retour d'un livre
     * PUT /api/admin/emprunts/{id}/retour
     */
    @PutMapping("/{id}/retour")
    public ResponseEntity<Emprunt> retournerLivre(@PathVariable Long id) {
        try {
            Emprunt emprunt = empruntService.retournerLivre(id);
            return ResponseEntity.ok(emprunt);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Supprime un emprunt
     * DELETE /api/admin/emprunts/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerEmprunt(@PathVariable Long id) {
        try {
            empruntService.supprimerEmprunt(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupère les statistiques des emprunts
     * GET /api/admin/emprunts/statistiques
     */
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("nombreTotal", empruntService.compterEmprunts());
        stats.put("empruntsEnCours", empruntService.obtenirEmpruntsEnCours().size());
        stats.put("empruntsEnRetard", empruntService.obtenirEmpruntsEnRetard().size());
        return ResponseEntity.ok(stats);
    }

    /**
     * Met à jour les statuts des emprunts (marque les emprunts en retard)
     * POST /api/admin/emprunts/mettre-a-jour-statuts
     */
    @PostMapping("/mettre-a-jour-statuts")
    public ResponseEntity<Void> mettreAJourStatuts() {
        empruntService.mettreAJourStatutsEmprunts();
        return ResponseEntity.ok().build();
    }
}

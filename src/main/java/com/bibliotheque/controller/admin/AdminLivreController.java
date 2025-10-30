package com.bibliotheque.controller.admin;

import com.bibliotheque.model.Livre;
import com.bibliotheque.service.LivreService;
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
 * Contrôleur REST pour la gestion des livres (partie admin).
 * Accessible uniquement aux administrateurs.
 * Fournit les endpoints pour le CRUD complet des livres.
 */
@RestController
@RequestMapping("/api/admin/livres")
@PreAuthorize("hasRole('ADMIN')")
public class AdminLivreController {

    private final LivreService livreService;

    public AdminLivreController(LivreService livreService) {
        this.livreService = livreService;
    }

    /**
     * Récupère tous les livres avec pagination
     * GET /api/admin/livres?page=0&size=10&sort=titre,asc
     */
    @GetMapping
    public ResponseEntity<Page<Livre>> obtenirTousLesLivres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "titre") String sort) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<Livre> livres = livreService.obtenirTousLesLivres(pageable);
        return ResponseEntity.ok(livres);
    }

    /**
     * Récupère un livre par son ID
     * GET /api/admin/livres/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Livre> obtenirLivreParId(@PathVariable Long id) {
        return livreService.obtenirLivreParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Recherche des livres par mot-clé avec pagination
     * GET /api/admin/livres/recherche?keyword=java&page=0&size=10
     */
    @GetMapping("/recherche")
    public ResponseEntity<Page<Livre>> rechercherLivres(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("titre"));
        Page<Livre> livres = livreService.rechercherLivres(keyword, pageable);
        return ResponseEntity.ok(livres);
    }

    /**
     * Récupère les livres disponibles avec pagination
     * GET /api/admin/livres/disponibles?page=0&size=10
     */
    @GetMapping("/disponibles")
    public ResponseEntity<Page<Livre>> obtenirLivresDisponibles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("titre"));
        Page<Livre> livres = livreService.obtenirLivresDisponibles(pageable);
        return ResponseEntity.ok(livres);
    }

    /**
     * Récupère les livres d'un auteur
     * GET /api/admin/livres/auteur/{auteurId}
     */
    @GetMapping("/auteur/{auteurId}")
    public ResponseEntity<List<Livre>> obtenirLivresParAuteur(@PathVariable Long auteurId) {
        List<Livre> livres = livreService.rechercherParAuteur(auteurId);
        return ResponseEntity.ok(livres);
    }

    /**
     * Crée un nouveau livre
     * POST /api/admin/livres
     */
    @PostMapping
    public ResponseEntity<Livre> creerLivre(@Valid @RequestBody Livre livre) {
        try {
            Livre livreCree = livreService.creerLivre(livre);
            return ResponseEntity.status(HttpStatus.CREATED).body(livreCree);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Met à jour un livre existant
     * PUT /api/admin/livres/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Livre> modifierLivre(
            @PathVariable Long id,
            @Valid @RequestBody Livre livre) {
        try {
            Livre livreModifie = livreService.modifierLivre(id, livre);
            return ResponseEntity.ok(livreModifie);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Supprime un livre
     * DELETE /api/admin/livres/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerLivre(@PathVariable Long id) {
        try {
            livreService.supprimerLivre(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupère les statistiques des livres
     * GET /api/admin/livres/statistiques
     */
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("nombreTotal", livreService.compterLivres());
        stats.put("livresDisponibles", livreService.obtenirLivresDisponibles().size());
        stats.put("livresRecents", livreService.obtenirTousLesLivres(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "id"))).getContent());
        return ResponseEntity.ok(stats);
    }

    /**
     * Récupère un livre par son ISBN
     * GET /api/admin/livres/isbn/{isbn}
     */
    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<Livre> obtenirLivreParIsbn(@PathVariable String isbn) {
        return livreService.obtenirLivreParIsbn(isbn)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

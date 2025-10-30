package com.bibliotheque.controller.admin;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.service.AuteurService;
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
 * Contrôleur REST pour la gestion des auteurs (partie admin).
 * Accessible uniquement aux administrateurs.
 * Fournit les endpoints pour le CRUD complet des auteurs.
 */
@RestController
@RequestMapping("/api/admin/auteurs")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAuteurController {

    private final AuteurService auteurService;

    /**
     * Constructeur avec injection de dépendance
     * @param auteurService Le service des auteurs
     */
    public AdminAuteurController(AuteurService auteurService) {
        this.auteurService = auteurService;
    }

    /**
     * Récupère tous les auteurs avec pagination
     * GET /api/admin/auteurs?page=0&size=10&sort=nom,asc
     * @param page Numéro de la page (défaut: 0)
     * @param size Taille de la page (défaut: 10)
     * @param sort Critère de tri (défaut: nom)
     * @return Page d'auteurs
     */
    @GetMapping
    public ResponseEntity<Page<Auteur>> obtenirTousLesAuteurs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nom") String sort) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<Auteur> auteurs = auteurService.obtenirTousLesAuteurs(pageable);
        return ResponseEntity.ok(auteurs);
    }

    /**
     * Récupère un auteur par son ID
     * GET /api/admin/auteurs/{id}
     * @param id L'ID de l'auteur
     * @return L'auteur trouvé ou 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<Auteur> obtenirAuteurParId(@PathVariable Long id) {
        return auteurService.obtenirAuteurParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Recherche des auteurs par mot-clé avec pagination
     * GET /api/admin/auteurs/recherche?keyword=hugo&page=0&size=10
     * @param keyword Le mot-clé à rechercher
     * @param page Numéro de la page
     * @param size Taille de la page
     * @return Page d'auteurs correspondants
     */
    @GetMapping("/recherche")
    public ResponseEntity<Page<Auteur>> rechercherAuteurs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom"));
        Page<Auteur> auteurs = auteurService.rechercherAuteurs(keyword, pageable);
        return ResponseEntity.ok(auteurs);
    }

    /**
     * Crée un nouvel auteur
     * POST /api/admin/auteurs
     * @param auteur L'auteur à créer (validé)
     * @return L'auteur créé avec statut 201
     */
    @PostMapping
    public ResponseEntity<Auteur> creerAuteur(@Valid @RequestBody Auteur auteur) {
        try {
            Auteur auteurCree = auteurService.creerAuteur(auteur);
            return ResponseEntity.status(HttpStatus.CREATED).body(auteurCree);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Met à jour un auteur existant
     * PUT /api/admin/auteurs/{id}
     * @param id L'ID de l'auteur à modifier
     * @param auteur Les nouvelles données de l'auteur (validées)
     * @return L'auteur modifié ou 404
     */
    @PutMapping("/{id}")
    public ResponseEntity<Auteur> modifierAuteur(
            @PathVariable Long id,
            @Valid @RequestBody Auteur auteur) {
        try {
            Auteur auteurModifie = auteurService.modifierAuteur(id, auteur);
            return ResponseEntity.ok(auteurModifie);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Supprime un auteur
     * DELETE /api/admin/auteurs/{id}
     * @param id L'ID de l'auteur à supprimer
     * @return 204 No Content ou 404
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerAuteur(@PathVariable Long id) {
        try {
            auteurService.supprimerAuteur(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Récupère les statistiques des auteurs
     * GET /api/admin/auteurs/statistiques
     * @return Map contenant les statistiques
     */
    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> obtenirStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("nombreTotal", auteurService.compterAuteurs());
        stats.put("auteursRecents", auteurService.obtenirTousLesAuteurs(
                PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "id"))).getContent());
        return ResponseEntity.ok(stats);
    }

    /**
     * Récupère les auteurs par nationalité
     * GET /api/admin/auteurs/nationalite/{nationalite}
     * @param nationalite La nationalité recherchée
     * @return Liste des auteurs de cette nationalité
     */
    @GetMapping("/nationalite/{nationalite}")
    public ResponseEntity<List<Auteur>> obtenirAuteursParNationalite(@PathVariable String nationalite) {
        List<Auteur> auteurs = auteurService.rechercherParNationalite(nationalite);
        return ResponseEntity.ok(auteurs);
    }
}

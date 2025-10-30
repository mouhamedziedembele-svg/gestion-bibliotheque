package com.bibliotheque.controller.api;

import com.bibliotheque.model.Emprunt;
import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.service.EmpruntService;
import com.bibliotheque.service.UtilisateurService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur API REST pour les emprunts côté utilisateur.
 */
@RestController
@RequestMapping("/api/user/emprunts")
public class UserEmpruntController {

    private final EmpruntService empruntService;
    private final UtilisateurService utilisateurService;

    public UserEmpruntController(EmpruntService empruntService, UtilisateurService utilisateurService) {
        this.empruntService = empruntService;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Emprunter un livre
     */
    @PostMapping
    public ResponseEntity<?> emprunterLivre(@RequestParam Long livreId, Authentication authentication) {
        try {
            String email = authentication.getName();
            Utilisateur utilisateur = utilisateurService.findByEmail(email);

            if (utilisateur == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Utilisateur non trouvé"));
            }

            long empruntsEnCours = utilisateur.getNombreEmpruntsEnCours();
            if (empruntsEnCours >= 5) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Vous avez atteint la limite de 5 emprunts simultanés"));
            }

            Emprunt emprunt = empruntService.creerEmprunt(livreId, utilisateur.getId());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Livre emprunté avec succès !");
            response.put("emprunt", emprunt);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'emprunt"));
        }
    }

    /**
     * Obtenir les emprunts de l'utilisateur connecté
     */
    @GetMapping
    public ResponseEntity<List<Emprunt>> mesEmprunts(Authentication authentication) {
        try {
            String email = authentication.getName();
            Utilisateur utilisateur = utilisateurService.findByEmail(email);

            if (utilisateur == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            List<Emprunt> emprunts = empruntService.obtenirEmpruntsParUtilisateur(utilisateur.getId());
            return ResponseEntity.ok(emprunts);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Obtenir les statistiques d'emprunts
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> statistiques(Authentication authentication) {
        try {
            String email = authentication.getName();
            Utilisateur utilisateur = utilisateurService.findByEmail(email);

            if (utilisateur == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            List<Emprunt> emprunts = empruntService.obtenirEmpruntsParUtilisateur(utilisateur.getId());

            Map<String, Long> stats = new HashMap<>();
            stats.put("total", (long) emprunts.size());
            stats.put("enCours", emprunts.stream().filter(e -> "EN_COURS".equals(e.getStatut())).count());
            stats.put("enRetard", emprunts.stream().filter(e -> "EN_RETARD".equals(e.getStatut())).count());
            stats.put("retournes", emprunts.stream().filter(e -> "RETOURNE".equals(e.getStatut())).count());

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

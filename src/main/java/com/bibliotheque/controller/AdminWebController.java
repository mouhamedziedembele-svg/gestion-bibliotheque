package com.bibliotheque.controller;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.model.Livre;
import com.bibliotheque.service.AuteurService;
import com.bibliotheque.service.EmpruntService;
import com.bibliotheque.service.LivreService;
import com.bibliotheque.service.UtilisateurService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur Web pour l'interface d'administration.
 * Gère les pages HTML Thymeleaf pour l'admin.
 */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminWebController {

    private final LivreService livreService;
    private final AuteurService auteurService;
    private final EmpruntService empruntService;
    private final UtilisateurService utilisateurService;

    public AdminWebController(LivreService livreService, 
                             AuteurService auteurService,
                             EmpruntService empruntService,
                             UtilisateurService utilisateurService) {
        this.livreService = livreService;
        this.auteurService = auteurService;
        this.empruntService = empruntService;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Page du dashboard admin
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Préparer les statistiques
        Map<String, Object> stats = new HashMap<>();
        
        // Stats livres
        Map<String, Object> livresStats = new HashMap<>();
        livresStats.put("total", livreService.compterLivres());
        livresStats.put("disponibles", livreService.obtenirLivresDisponibles().size());
        stats.put("livres", livresStats);
        
        // Stats auteurs
        Map<String, Object> auteursStats = new HashMap<>();
        auteursStats.put("total", auteurService.compterAuteurs());
        stats.put("auteurs", auteursStats);
        
        // Stats emprunts
        Map<String, Object> empruntsStats = new HashMap<>();
        empruntsStats.put("total", empruntService.compterEmprunts());
        empruntsStats.put("enCours", empruntService.obtenirEmpruntsEnCours().size());
        empruntsStats.put("enRetard", empruntService.obtenirEmpruntsEnRetard().size());
        stats.put("emprunts", empruntsStats);
        
        // Stats utilisateurs
        Map<String, Object> utilisateursStats = new HashMap<>();
        utilisateursStats.put("total", utilisateurService.compterUtilisateurs());
        utilisateursStats.put("actifs", utilisateurService.compterUtilisateursActifs());
        utilisateursStats.put("admins", utilisateurService.compterParRole("ROLE_ADMIN"));
        utilisateursStats.put("users", utilisateurService.compterParRole("ROLE_USER"));
        stats.put("utilisateurs", utilisateursStats);
        
        model.addAttribute("stats", stats);
        return "admin/dashboard";
    }

    /**
     * Page de gestion des livres
     */
    @GetMapping("/livres")
    public String livres(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("titre"));
        model.addAttribute("livres", livreService.obtenirTousLesLivres(pageable));
        return "admin/livres";
    }

    /**
     * Page de recherche de livres
     */
    @GetMapping("/livres/recherche")
    public String rechercherLivres(@RequestParam String keyword,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("titre"));
        model.addAttribute("livres", livreService.rechercherLivres(keyword, pageable));
        model.addAttribute("keyword", keyword);
        return "admin/livres";
    }

    /**
     * Page de gestion des auteurs
     */
    @GetMapping("/auteurs")
    public String auteurs(@RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "10") int size,
                         Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom"));
        model.addAttribute("auteurs", auteurService.obtenirTousLesAuteurs(pageable));
        return "admin/auteurs";
    }

    /**
     * Page de gestion des emprunts
     */
    @GetMapping("/emprunts")
    public String emprunts(@RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size,
                          Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateEmprunt"));
        model.addAttribute("emprunts", empruntService.obtenirTousLesEmprunts(pageable));
        return "admin/emprunts";
    }

    /**
     * Page de gestion des utilisateurs
     */
    @GetMapping("/utilisateurs")
    public String utilisateurs(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom"));
        model.addAttribute("utilisateurs", utilisateurService.obtenirTousLesUtilisateurs(pageable));
        return "admin/utilisateurs";
    }

    // ==================== FORMULAIRES AUTEURS ====================

    /**
     * Affiche le formulaire de création d'un auteur
     */
    @GetMapping("/auteurs/nouveau")
    public String afficherFormulaireNouvelAuteur(Model model) {
        model.addAttribute("auteur", new Auteur());
        return "admin/auteur-form";
    }

    /**
     * Traite la soumission du formulaire de création d'auteur
     */
    @PostMapping("/auteurs/nouveau")
    public String creerAuteur(@ModelAttribute Auteur auteur, 
                             RedirectAttributes redirectAttributes) {
        try {
            Auteur auteurCree = auteurService.creerAuteur(auteur);
            redirectAttributes.addFlashAttribute("success", 
                "Auteur créé avec succès : " + auteurCree.getNomComplet());
            return "redirect:/admin/auteurs";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/auteurs/nouveau";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de la création de l'auteur : " + e.getMessage());
            return "redirect:/admin/auteurs/nouveau";
        }
    }

    /**
     * Affiche le formulaire de modification d'un auteur
     */
    @GetMapping("/auteurs/{id}/modifier")
    public String afficherFormulaireModifierAuteur(@PathVariable Long id, Model model) {
        return auteurService.obtenirAuteurParId(id)
                .map(auteur -> {
                    model.addAttribute("auteur", auteur);
                    return "admin/auteur-form";
                })
                .orElse("redirect:/admin/auteurs");
    }

    /**
     * Traite la soumission du formulaire de modification d'auteur
     */
    @PostMapping("/auteurs/{id}/modifier")
    public String modifierAuteur(@PathVariable Long id,
                                @ModelAttribute Auteur auteur,
                                RedirectAttributes redirectAttributes) {
        try {
            Auteur auteurModifie = auteurService.modifierAuteur(id, auteur);
            redirectAttributes.addFlashAttribute("success", 
                "Auteur modifié avec succès : " + auteurModifie.getNomComplet());
            return "redirect:/admin/auteurs";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/auteurs/" + id + "/modifier";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de la modification de l'auteur : " + e.getMessage());
            return "redirect:/admin/auteurs/" + id + "/modifier";
        }
    }

    // ==================== FORMULAIRES LIVRES ====================

    /**
     * Affiche le formulaire de création d'un livre
     */
    @GetMapping("/livres/nouveau")
    public String afficherFormulaireNouveauLivre(Model model) {
        model.addAttribute("livre", new Livre());
        model.addAttribute("auteurs", auteurService.obtenirTousLesAuteurs());
        return "admin/livre-form";
    }

    /**
     * Traite la soumission du formulaire de création de livre
     */
    @PostMapping("/livres/nouveau")
    public String creerLivre(@ModelAttribute Livre livre,
                            RedirectAttributes redirectAttributes) {
        try {
            // Vérifier que l'auteur est bien défini
            if (livre.getAuteur() == null || livre.getAuteur().getId() == null) {
                redirectAttributes.addFlashAttribute("error", "Veuillez sélectionner un auteur");
                return "redirect:/admin/livres/nouveau";
            }
            
            // Récupérer l'auteur complet et l'associer au livre
            Long auteurId = livre.getAuteur().getId();
            return auteurService.obtenirAuteurParId(auteurId)
                    .map(auteur -> {
                        livre.setAuteur(auteur);
                        Livre livreCree = livreService.creerLivre(livre);
                        redirectAttributes.addFlashAttribute("success", 
                            "Livre créé avec succès : " + livreCree.getTitre());
                        return "redirect:/admin/livres";
                    })
                    .orElseGet(() -> {
                        redirectAttributes.addFlashAttribute("error", "Auteur non trouvé");
                        return "redirect:/admin/livres/nouveau";
                    });
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/livres/nouveau";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de la création du livre : " + e.getMessage());
            return "redirect:/admin/livres/nouveau";
        }
    }

    /**
     * Affiche le formulaire de modification d'un livre
     */
    @GetMapping("/livres/{id}/modifier")
    public String afficherFormulaireModifierLivre(@PathVariable Long id, Model model) {
        return livreService.obtenirLivreParId(id)
                .map(livre -> {
                    model.addAttribute("livre", livre);
                    model.addAttribute("auteurs", auteurService.obtenirTousLesAuteurs());
                    return "admin/livre-form";
                })
                .orElse("redirect:/admin/livres");
    }

    /**
     * Traite la soumission du formulaire de modification de livre
     */
    @PostMapping("/livres/{id}/modifier")
    public String modifierLivre(@PathVariable Long id,
                               @ModelAttribute Livre livre,
                               RedirectAttributes redirectAttributes) {
        try {
            // Vérifier que l'auteur est bien défini
            if (livre.getAuteur() == null || livre.getAuteur().getId() == null) {
                redirectAttributes.addFlashAttribute("error", "Veuillez sélectionner un auteur");
                return "redirect:/admin/livres/" + id + "/modifier";
            }
            
            // Récupérer l'auteur complet et l'associer au livre
            Long auteurId = livre.getAuteur().getId();
            return auteurService.obtenirAuteurParId(auteurId)
                    .map(auteur -> {
                        livre.setAuteur(auteur);
                        Livre livreModifie = livreService.modifierLivre(id, livre);
                        redirectAttributes.addFlashAttribute("success", 
                            "Livre modifié avec succès : " + livreModifie.getTitre());
                        return "redirect:/admin/livres";
                    })
                    .orElseGet(() -> {
                        redirectAttributes.addFlashAttribute("error", "Auteur non trouvé");
                        return "redirect:/admin/livres/" + id + "/modifier";
                    });
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/livres/" + id + "/modifier";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de la modification du livre : " + e.getMessage());
            return "redirect:/admin/livres/" + id + "/modifier";
        }
    }

    // ==================== FORMULAIRES EMPRUNTS (ADMIN) ====================

    /**
     * Affiche le formulaire de création d'un emprunt (admin)
     * L'admin peut sélectionner l'utilisateur pour lequel créer l'emprunt
     */
    @GetMapping("/emprunts/nouveau")
    public String afficherFormulaireNouvelEmprunt(Model model) {
        model.addAttribute("livresDisponibles", livreService.obtenirLivresDisponibles());
        model.addAttribute("utilisateurs", utilisateurService.obtenirUtilisateursActifs());
        return "admin/emprunt-form";
    }

    /**
     * Traite la soumission du formulaire de création d'emprunt (admin)
     */
    @PostMapping("/emprunts/nouveau")
    public String creerEmprunt(@RequestParam Long livreId,
                              @RequestParam Long utilisateurId,
                              @RequestParam String dateEmprunt,
                              @RequestParam String dateRetourPrevue,
                              RedirectAttributes redirectAttributes) {
        try {
            java.time.LocalDate dateEmpruntParsed = java.time.LocalDate.parse(dateEmprunt);
            java.time.LocalDate dateRetourPrevueParsed = java.time.LocalDate.parse(dateRetourPrevue);
            
            empruntService.creerEmprunt(livreId, utilisateurId, dateEmpruntParsed, dateRetourPrevueParsed);
            redirectAttributes.addFlashAttribute("success", "Emprunt créé avec succès");
            return "redirect:/admin/emprunts";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/emprunts/nouveau";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Erreur lors de la création de l'emprunt : " + e.getMessage());
            return "redirect:/admin/emprunts/nouveau";
        }
    }

}

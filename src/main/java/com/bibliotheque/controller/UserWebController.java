package com.bibliotheque.controller;

import com.bibliotheque.model.Emprunt;
import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.service.EmpruntService;
import com.bibliotheque.service.LivreService;
import com.bibliotheque.service.UtilisateurService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur Web pour les pages utilisateurs (non-admin).
 * Gère le catalogue, les emprunts utilisateurs, etc.
 */
@Controller
public class UserWebController {

    private final LivreService livreService;
    private final EmpruntService empruntService;
    private final UtilisateurService utilisateurService;

    public UserWebController(LivreService livreService,
                            EmpruntService empruntService,
                            UtilisateurService utilisateurService) {
        this.livreService = livreService;
        this.empruntService = empruntService;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Page d'accueil - Catalogue des livres
     * Affiche 6 livres par page pour les utilisateurs
     */
    @GetMapping("/")
    public String index(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "6") int size,
                       Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("titre"));
        model.addAttribute("livres", livreService.obtenirTousLesLivres(pageable));
        return "index";
    }

    /**
     * Page de recherche de livres
     * Affiche 6 livres par page pour les utilisateurs
     */
    @GetMapping("/recherche")
    public String recherche(@RequestParam String keyword,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "6") int size,
                           Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("titre"));
        model.addAttribute("livres", livreService.rechercherLivres(keyword, pageable));
        model.addAttribute("keyword", keyword);
        return "index";
    }

    /**
     * Page des emprunts de l'utilisateur connecté
     */
    @GetMapping("/mes-emprunts")
    public String mesEmprunts(@RequestParam(defaultValue = "all") String filter,
                             Authentication authentication, 
                             Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }

        // Récupérer l'utilisateur connecté
        String email = authentication.getName();
        Utilisateur utilisateur = utilisateurService.findByEmail(email);

        if (utilisateur == null) {
            return "redirect:/login";
        }

        // Récupérer les emprunts de l'utilisateur
        var tousLesEmprunts = empruntService.obtenirEmpruntsParUtilisateur(utilisateur.getId());

        // Filtrer selon le paramètre
        var emprunts = tousLesEmprunts;
        if ("en-cours".equals(filter)) {
            emprunts = tousLesEmprunts.stream()
                    .filter(e -> "EN_COURS".equals(e.getStatut()))
                    .toList();
        } else if ("en-retard".equals(filter)) {
            emprunts = tousLesEmprunts.stream()
                    .filter(e -> "EN_RETARD".equals(e.getStatut()))
                    .toList();
        } else if ("retournes".equals(filter)) {
            emprunts = tousLesEmprunts.stream()
                    .filter(e -> "RETOURNE".equals(e.getStatut()))
                    .toList();
        }

        // Calculer les statistiques
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", (long) tousLesEmprunts.size());
        stats.put("enCours", tousLesEmprunts.stream().filter(e -> "EN_COURS".equals(e.getStatut())).count());
        stats.put("enRetard", tousLesEmprunts.stream().filter(e -> "EN_RETARD".equals(e.getStatut())).count());
        stats.put("retournes", tousLesEmprunts.stream().filter(e -> "RETOURNE".equals(e.getStatut())).count());

        model.addAttribute("emprunts", emprunts);
        model.addAttribute("stats", stats);
        model.addAttribute("filter", filter);
        model.addAttribute("utilisateur", utilisateur);
        return "mes-emprunts";
    }

    /**
     * Page de connexion
     */
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    /**
     * Page d'inscription
     */
    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    /**
     * Page de formulaire d'emprunt
     */
    @GetMapping("/faire-emprunt")
    public String afficherFormulaireEmprunt(Authentication authentication, Model model) {
        if (authentication == null) {
            return "redirect:/login";
        }

        // Récupérer uniquement les livres disponibles
        var livresDisponibles = livreService.obtenirTousLesLivres()
                .stream()
                .filter(livre -> livre.getQuantiteDisponible() > 0)
                .toList();

        model.addAttribute("livresDisponibles", livresDisponibles);
        return "faire-emprunt";
    }

    /**
     * Traitement du formulaire d'emprunt
     */
    @PostMapping("/faire-emprunt")
    public String traiterEmprunt(@RequestParam Long livreId,
                                 @RequestParam String dateEmprunt,
                                 @RequestParam String dateRetourPrevue,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            if (authentication == null) {
                return "redirect:/login";
            }

            // Récupérer l'utilisateur connecté
            String email = authentication.getName();
            Utilisateur utilisateur = utilisateurService.findByEmail(email);

            if (utilisateur == null) {
                redirectAttributes.addFlashAttribute("error", "Utilisateur non trouvé");
                return "redirect:/faire-emprunt";
            }

            // Vérifier la limite d'emprunts
            long empruntsEnCours = utilisateur.getNombreEmpruntsEnCours();
            if (empruntsEnCours >= 5) {
                redirectAttributes.addFlashAttribute("error", "Vous avez atteint la limite de 5 emprunts simultanés");
                return "redirect:/faire-emprunt";
            }

            // Convertir les dates du formulaire
            java.time.LocalDate dateEmpruntParsed = java.time.LocalDate.parse(dateEmprunt);
            java.time.LocalDate dateRetourPrevueParsed = java.time.LocalDate.parse(dateRetourPrevue);

            // Créer l'emprunt avec les dates personnalisées
            Emprunt emprunt = empruntService.creerEmprunt(livreId, utilisateur.getId(), 
                                                          dateEmpruntParsed, dateRetourPrevueParsed);

            redirectAttributes.addFlashAttribute("success", "Emprunt créé avec succès ! Vous pouvez consulter vos emprunts.");
            return "redirect:/mes-emprunts";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/faire-emprunt";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création de l'emprunt");
            return "redirect:/faire-emprunt";
        }
    }

    /**
     * Traitement de l'inscription
     */
    @PostMapping("/register")
    public String register(@RequestParam String nom,
                          @RequestParam(required = false) String prenom,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam(required = false) String telephone,
                          @RequestParam(required = false) String adresse,
                          RedirectAttributes redirectAttributes) {
        try {
            System.out.println("📝 Tentative d'inscription pour : " + email);
            
            // Créer un nouvel utilisateur
            Utilisateur utilisateur = new Utilisateur();
            utilisateur.setNom(nom);
            utilisateur.setPrenom(prenom);
            utilisateur.setEmail(email);
            utilisateur.setPassword(password);
            utilisateur.setTelephone(telephone);
            utilisateur.setAdresse(adresse);

            System.out.println("👤 Utilisateur créé : " + utilisateur.getNom() + " " + utilisateur.getPrenom());
            System.out.println("📧 Email : " + utilisateur.getEmail());
            System.out.println("🔐 Mot de passe (non crypté) : " + password.substring(0, Math.min(3, password.length())) + "***");
            
            // Enregistrer l'utilisateur
            Utilisateur savedUser = utilisateurService.enregistrerUtilisateur(utilisateur);
            
            System.out.println("✅ Utilisateur enregistré avec ID : " + savedUser.getId());
            System.out.println("🔑 Rôle assigné : " + savedUser.getRole());
            System.out.println("🔒 Mot de passe crypté : " + savedUser.getPassword().substring(0, 10) + "...");

            redirectAttributes.addFlashAttribute("success", "Compte créé avec succès ! Vous pouvez maintenant vous connecter.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            System.err.println("❌ Erreur lors de l'inscription : " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        } catch (Exception e) {
            System.err.println("❌ Erreur inattendue lors de l'inscription : " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Une erreur est survenue lors de la création du compte");
            return "redirect:/register";
        }
    }
}

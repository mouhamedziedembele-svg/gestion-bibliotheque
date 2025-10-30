package com.bibliotheque.service;

import com.bibliotheque.model.Emprunt;
import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.repository.EmpruntRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service métier pour gérer les emprunts.
 * Gère la logique métier liée aux emprunts : création, retour, recherche.
 */
@Service
@Transactional
public class EmpruntService {

    private static final Logger log = LoggerFactory.getLogger(EmpruntService.class);
    
    private final EmpruntRepository empruntRepository;
    private final LivreService livreService;
    private final UtilisateurService utilisateurService;

    /**
     * Durée par défaut d'un emprunt en jours
     */
    private static final int DUREE_EMPRUNT_JOURS = 21; // 3 semaines

    /**
     * Nombre maximum d'emprunts simultanés par utilisateur
     */
    private static final int MAX_EMPRUNTS_PAR_UTILISATEUR = 5;

    /**
     * Constructeur avec injection de dépendances
     * @param empruntRepository Le repository des emprunts
     * @param livreService Le service des livres
     * @param utilisateurService Le service des utilisateurs
     */
    public EmpruntService(EmpruntRepository empruntRepository, 
                          LivreService livreService,
                          UtilisateurService utilisateurService) {
        this.empruntRepository = empruntRepository;
        this.livreService = livreService;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Récupère tous les emprunts
     * @return Liste de tous les emprunts
     */
    @Transactional(readOnly = true)
    public List<Emprunt> obtenirTousLesEmprunts() {
        return empruntRepository.findAll();
    }

    /**
     * Récupère tous les emprunts avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts
     */
    @Transactional(readOnly = true)
    public Page<Emprunt> obtenirTousLesEmprunts(Pageable pageable) {
        return empruntRepository.findAll(pageable);
    }

    /**
     * Récupère un emprunt par son ID
     * @param id L'ID de l'emprunt
     * @return Optional contenant l'emprunt si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<Emprunt> obtenirEmpruntParId(Long id) {
        return empruntRepository.findById(id);
    }

    /**
     * Crée un nouvel emprunt avec dates par défaut
     * @param livreId L'ID du livre à emprunter
     * @param utilisateurId L'ID de l'utilisateur qui emprunte
     * @return L'emprunt créé
     * @throws RuntimeException si le livre ou l'utilisateur n'existe pas, ou si les conditions ne sont pas remplies
     */
    public Emprunt creerEmprunt(Long livreId, Long utilisateurId) {
        LocalDate dateEmprunt = LocalDate.now();
        LocalDate dateRetourPrevue = dateEmprunt.plusDays(DUREE_EMPRUNT_JOURS);
        return creerEmprunt(livreId, utilisateurId, dateEmprunt, dateRetourPrevue);
    }

    /**
     * Crée un nouvel emprunt avec des dates personnalisées
     * @param livreId L'ID du livre à emprunter
     * @param utilisateurId L'ID de l'utilisateur qui emprunte
     * @param dateEmprunt La date d'emprunt choisie
     * @param dateRetourPrevue La date de retour prévue choisie
     * @return L'emprunt créé
     * @throws RuntimeException si le livre ou l'utilisateur n'existe pas, ou si les conditions ne sont pas remplies
     */
    public Emprunt creerEmprunt(Long livreId, Long utilisateurId, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        log.info("📚 Début de création d'emprunt - Livre ID: {}, Utilisateur ID: {}", livreId, utilisateurId);
        
        // Récupérer le livre et l'utilisateur
        Livre livre = livreService.obtenirLivreParId(livreId)
                .orElseThrow(() -> new RuntimeException("Livre non trouvé avec l'ID: " + livreId));
        log.debug("📖 Livre trouvé : {} (Quantité disponible: {})", livre.getTitre(), livre.getQuantiteDisponible());
        
        Utilisateur utilisateur = utilisateurService.obtenirUtilisateurParId(utilisateurId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + utilisateurId));
        log.debug("👤 Utilisateur trouvé : {} ({})", utilisateur.getNomComplet(), utilisateur.getEmail());

        // Vérifier que l'utilisateur est actif
        if (!utilisateur.getActif()) {
            log.warn("❌ Utilisateur inactif : {}", utilisateur.getEmail());
            throw new RuntimeException("Ce compte utilisateur est désactivé");
        }

        // Vérifier que le livre est disponible
        if (livre.getQuantiteDisponible() <= 0) {
            log.warn("❌ Livre non disponible : {}", livre.getTitre());
            throw new RuntimeException("Ce livre n'est plus disponible");
        }

        // Vérifier que l'utilisateur n'a pas atteint le maximum d'emprunts
        long nombreEmpruntsEnCours = empruntRepository.countEmpruntsEnCoursByUtilisateur(utilisateurId);
        log.debug("📊 Nombre d'emprunts en cours : {}/{}", nombreEmpruntsEnCours, MAX_EMPRUNTS_PAR_UTILISATEUR);
        if (nombreEmpruntsEnCours >= MAX_EMPRUNTS_PAR_UTILISATEUR) {
            log.warn("❌ Limite d'emprunts atteinte pour : {}", utilisateur.getEmail());
            throw new RuntimeException("Vous avez atteint le nombre maximum d'emprunts simultanés (" + MAX_EMPRUNTS_PAR_UTILISATEUR + ")");
        }

        // Créer l'emprunt avec les dates fournies
        log.debug("📅 Dates - Emprunt: {}, Retour prévu: {}", dateEmprunt, dateRetourPrevue);
        
        Emprunt emprunt = new Emprunt();
        emprunt.setLivre(livre);
        emprunt.setUtilisateur(utilisateur);
        emprunt.setDateEmprunt(dateEmprunt);
        emprunt.setDateRetourPrevue(dateRetourPrevue);
        emprunt.setStatut("EN_COURS");

        // Décrémenter la quantité disponible du livre
        log.debug("🔽 Décrémentation de la quantité du livre...");
        livreService.decrementerQuantite(livreId);

        log.info("💾 Sauvegarde de l'emprunt dans la base de données...");
        Emprunt savedEmprunt = empruntRepository.save(emprunt);
        log.info("✅ Emprunt créé avec succès - ID: {}, Livre: {}, Utilisateur: {}", 
                 savedEmprunt.getId(), livre.getTitre(), utilisateur.getNomComplet());
        
        return savedEmprunt;
    }

    /**
     * Enregistre le retour d'un livre emprunté
     * @param empruntId L'ID de l'emprunt
     * @return L'emprunt mis à jour
     * @throws RuntimeException si l'emprunt n'existe pas ou est déjà retourné
     */
    public Emprunt retournerLivre(Long empruntId) {
        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new RuntimeException("Emprunt non trouvé avec l'ID: " + empruntId));

        // Vérifier que le livre n'est pas déjà retourné
        if (emprunt.getDateRetourEffective() != null) {
            throw new RuntimeException("Ce livre a déjà été retourné");
        }

        // Marquer l'emprunt comme retourné
        emprunt.marquerCommeRetourne();

        // Incrémenter la quantité disponible du livre
        livreService.incrementerQuantite(emprunt.getLivre().getId());

        return empruntRepository.save(emprunt);
    }

    /**
     * Récupère les emprunts d'un utilisateur
     * @param utilisateurId L'ID de l'utilisateur
     * @return Liste des emprunts de cet utilisateur
     */
    @Transactional(readOnly = true)
    public List<Emprunt> obtenirEmpruntsParUtilisateur(Long utilisateurId) {
        return empruntRepository.findByUtilisateurId(utilisateurId);
    }

    /**
     * Récupère les emprunts d'un utilisateur avec pagination
     * @param utilisateurId L'ID de l'utilisateur
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts
     */
    @Transactional(readOnly = true)
    public Page<Emprunt> obtenirEmpruntsParUtilisateur(Long utilisateurId, Pageable pageable) {
        return empruntRepository.findByUtilisateurId(utilisateurId, pageable);
    }

    /**
     * Récupère les emprunts d'un livre
     * @param livreId L'ID du livre
     * @return Liste des emprunts de ce livre
     */
    @Transactional(readOnly = true)
    public List<Emprunt> obtenirEmpruntsParLivre(Long livreId) {
        return empruntRepository.findByLivreId(livreId);
    }

    /**
     * Récupère les emprunts en cours
     * @return Liste des emprunts en cours
     */
    @Transactional(readOnly = true)
    public List<Emprunt> obtenirEmpruntsEnCours() {
        return empruntRepository.findEmpruntsEnCours();
    }

    /**
     * Récupère les emprunts en cours avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts en cours
     */
    @Transactional(readOnly = true)
    public Page<Emprunt> obtenirEmpruntsEnCours(Pageable pageable) {
        return empruntRepository.findEmpruntsEnCours(pageable);
    }

    /**
     * Récupère les emprunts en retard
     * @return Liste des emprunts en retard
     */
    @Transactional(readOnly = true)
    public List<Emprunt> obtenirEmpruntsEnRetard() {
        return empruntRepository.findEmpruntsEnRetard(LocalDate.now());
    }

    /**
     * Récupère les emprunts en retard avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts en retard
     */
    @Transactional(readOnly = true)
    public Page<Emprunt> obtenirEmpruntsEnRetard(Pageable pageable) {
        return empruntRepository.findEmpruntsEnRetard(LocalDate.now(), pageable);
    }

    /**
     * Récupère les emprunts par statut
     * @param statut Le statut recherché
     * @return Liste des emprunts avec ce statut
     */
    @Transactional(readOnly = true)
    public List<Emprunt> obtenirEmpruntsParStatut(String statut) {
        return empruntRepository.findByStatut(statut);
    }

    /**
     * Récupère les emprunts par statut avec pagination
     * @param statut Le statut recherché
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts
     */
    @Transactional(readOnly = true)
    public Page<Emprunt> obtenirEmpruntsParStatut(String statut, Pageable pageable) {
        return empruntRepository.findByStatut(statut, pageable);
    }

    /**
     * Récupère les emprunts entre deux dates
     * @param dateDebut Date de début
     * @param dateFin Date de fin
     * @return Liste des emprunts dans cette période
     */
    @Transactional(readOnly = true)
    public List<Emprunt> obtenirEmpruntsParPeriode(LocalDate dateDebut, LocalDate dateFin) {
        return empruntRepository.findByDateEmpruntBetween(dateDebut, dateFin);
    }

    /**
     * Met à jour le statut des emprunts en retard
     * Cette méthode peut être appelée périodiquement (par un scheduler)
     */
    public void mettreAJourStatutsEmprunts() {
        List<Emprunt> empruntsEnRetard = obtenirEmpruntsEnRetard();
        for (Emprunt emprunt : empruntsEnRetard) {
            if (!"EN_RETARD".equals(emprunt.getStatut())) {
                emprunt.setStatut("EN_RETARD");
                empruntRepository.save(emprunt);
            }
        }
    }

    /**
     * Compte le nombre total d'emprunts
     * @return Le nombre d'emprunts
     */
    @Transactional(readOnly = true)
    public long compterEmprunts() {
        return empruntRepository.count();
    }

    /**
     * Compte le nombre d'emprunts en cours pour un utilisateur
     * @param utilisateurId L'ID de l'utilisateur
     * @return Le nombre d'emprunts en cours
     */
    @Transactional(readOnly = true)
    public long compterEmpruntsEnCoursParUtilisateur(Long utilisateurId) {
        return empruntRepository.countEmpruntsEnCoursByUtilisateur(utilisateurId);
    }

    /**
     * Supprime un emprunt (à utiliser avec précaution)
     * @param id L'ID de l'emprunt à supprimer
     */
    public void supprimerEmprunt(Long id) {
        if (!empruntRepository.existsById(id)) {
            throw new RuntimeException("Emprunt non trouvé avec l'ID: " + id);
        }
        empruntRepository.deleteById(id);
    }
}

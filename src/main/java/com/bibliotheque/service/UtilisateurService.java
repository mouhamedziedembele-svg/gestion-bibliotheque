package com.bibliotheque.service;

import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service métier pour gérer les utilisateurs.
 * Gère l'authentification, l'enregistrement et la gestion des comptes utilisateurs.
 */
@Service
@Transactional
public class UtilisateurService {

    private static final Logger log = LoggerFactory.getLogger(UtilisateurService.class);
    
    private final UtilisateurRepository utilisateurRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Constructeur avec injection de dépendance
     * @param utilisateurRepository Le repository des utilisateurs
     */
    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Récupère tous les utilisateurs
     * @return Liste de tous les utilisateurs
     */
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirTousLesUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    /**
     * Récupère tous les utilisateurs avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs
     */
    @Transactional(readOnly = true)
    public Page<Utilisateur> obtenirTousLesUtilisateurs(Pageable pageable) {
        return utilisateurRepository.findAll(pageable);
    }

    /**
     * Récupère un utilisateur par son ID
     * @param id L'ID de l'utilisateur
     * @return Optional contenant l'utilisateur si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<Utilisateur> obtenirUtilisateurParId(Long id) {
        return utilisateurRepository.findById(id);
    }

    /**
     * Récupère un utilisateur par son email
     * @param email L'email de l'utilisateur
     * @return L'utilisateur trouvé ou null
     */
    @Transactional(readOnly = true)
    public Utilisateur findByEmail(String email) {
        return utilisateurRepository.findByEmail(email);
    }

    /**
     * Enregistre un nouvel utilisateur (inscription)
     * @param utilisateur L'utilisateur à enregistrer
     * @return L'utilisateur enregistré
     * @throws IllegalArgumentException si l'email existe déjà
     */
    public Utilisateur enregistrerUtilisateur(Utilisateur utilisateur) {
        log.info("📝 Début de l'enregistrement de l'utilisateur : {}", utilisateur.getEmail());
        
        // Vérifier que l'email n'existe pas déjà
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            log.warn("❌ Email déjà existant : {}", utilisateur.getEmail());
            throw new IllegalArgumentException("Un compte avec cet email existe déjà");
        }

        log.debug("🔐 Hashage du mot de passe pour : {}", utilisateur.getEmail());
        // Hasher le mot de passe
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
        
        // Définir le rôle par défaut si non spécifié
        if (utilisateur.getRole() == null || utilisateur.getRole().isEmpty()) {
            utilisateur.setRole("ROLE_USER");
            log.debug("🔑 Rôle par défaut assigné : ROLE_USER");
        }

        log.info("💾 Sauvegarde de l'utilisateur dans la base de données...");
        Utilisateur savedUser = utilisateurRepository.save(utilisateur);
        log.info("✅ Utilisateur enregistré avec succès - ID: {}, Email: {}, Rôle: {}", 
                 savedUser.getId(), savedUser.getEmail(), savedUser.getRole());
        
        return savedUser;
    }

    /**
     * Crée un nouvel utilisateur (par un admin)
     * @param utilisateur L'utilisateur à créer
     * @return L'utilisateur créé
     */
    public Utilisateur creerUtilisateur(Utilisateur utilisateur) {
        // Vérifier que l'email n'existe pas déjà
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new IllegalArgumentException("Un compte avec cet email existe déjà");
        }

        // Hasher le mot de passe
        utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));

        return utilisateurRepository.save(utilisateur);
    }

    /**
     * Met à jour un utilisateur existant
     * @param id L'ID de l'utilisateur à modifier
     * @param utilisateurModifie Les nouvelles données de l'utilisateur
     * @return L'utilisateur modifié
     * @throws RuntimeException si l'utilisateur n'existe pas
     */
    public Utilisateur modifierUtilisateur(Long id, Utilisateur utilisateurModifie) {
        return utilisateurRepository.findById(id)
                .map(utilisateurExistant -> {
                    // Vérifier si l'email a changé et s'il n'existe pas déjà
                    if (!utilisateurExistant.getEmail().equals(utilisateurModifie.getEmail())) {
                        if (utilisateurRepository.existsByEmail(utilisateurModifie.getEmail())) {
                            throw new IllegalArgumentException("Un compte avec cet email existe déjà");
                        }
                    }

                    // Mise à jour des champs
                    utilisateurExistant.setNom(utilisateurModifie.getNom());
                    utilisateurExistant.setPrenom(utilisateurModifie.getPrenom());
                    utilisateurExistant.setEmail(utilisateurModifie.getEmail());
                    utilisateurExistant.setTelephone(utilisateurModifie.getTelephone());
                    utilisateurExistant.setAdresse(utilisateurModifie.getAdresse());
                    utilisateurExistant.setRole(utilisateurModifie.getRole());
                    utilisateurExistant.setActif(utilisateurModifie.getActif());

                    // Ne mettre à jour le mot de passe que s'il est fourni
                    if (utilisateurModifie.getPassword() != null && !utilisateurModifie.getPassword().isEmpty()) {
                        utilisateurExistant.setPassword(passwordEncoder.encode(utilisateurModifie.getPassword()));
                    }

                    return utilisateurRepository.save(utilisateurExistant);
                })
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
    }

    /**
     * Supprime un utilisateur
     * @param id L'ID de l'utilisateur à supprimer
     * @throws RuntimeException si l'utilisateur n'existe pas
     */
    public void supprimerUtilisateur(Long id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new RuntimeException("Utilisateur non trouvé avec l'ID: " + id);
        }
        utilisateurRepository.deleteById(id);
    }

    /**
     * Active ou désactive un compte utilisateur
     * @param id L'ID de l'utilisateur
     * @param actif true pour activer, false pour désactiver
     * @return L'utilisateur modifié
     */
    public Utilisateur changerStatutActif(Long id, boolean actif) {
        return utilisateurRepository.findById(id)
                .map(utilisateur -> {
                    utilisateur.setActif(actif);
                    return utilisateurRepository.save(utilisateur);
                })
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
    }

    /**
     * Change le rôle d'un utilisateur
     * @param id L'ID de l'utilisateur
     * @param role Le nouveau rôle (ROLE_USER ou ROLE_ADMIN)
     * @return L'utilisateur modifié
     */
    public Utilisateur changerRole(Long id, String role) {
        return utilisateurRepository.findById(id)
                .map(utilisateur -> {
                    utilisateur.setRole(role);
                    return utilisateurRepository.save(utilisateur);
                })
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
    }

    /**
     * Récupère les utilisateurs par rôle
     * @param role Le rôle recherché
     * @return Liste des utilisateurs avec ce rôle
     */
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirUtilisateursParRole(String role) {
        return utilisateurRepository.findByRole(role);
    }

    /**
     * Récupère les utilisateurs par rôle avec pagination
     * @param role Le rôle recherché
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs
     */
    @Transactional(readOnly = true)
    public Page<Utilisateur> obtenirUtilisateursParRole(String role, Pageable pageable) {
        return utilisateurRepository.findByRole(role, pageable);
    }

    /**
     * Récupère les utilisateurs actifs
     * @return Liste des utilisateurs actifs
     */
    @Transactional(readOnly = true)
    public List<Utilisateur> obtenirUtilisateursActifs() {
        return utilisateurRepository.findByActifTrue();
    }

    /**
     * Récupère les utilisateurs actifs avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs actifs
     */
    @Transactional(readOnly = true)
    public Page<Utilisateur> obtenirUtilisateursActifs(Pageable pageable) {
        return utilisateurRepository.findByActifTrue(pageable);
    }

    /**
     * Recherche globale d'utilisateurs avec pagination
     * @param keyword Le mot-clé à rechercher
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs correspondants
     */
    @Transactional(readOnly = true)
    public Page<Utilisateur> rechercherUtilisateurs(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return utilisateurRepository.findAll(pageable);
        }
        return utilisateurRepository.rechercherUtilisateurs(keyword, pageable);
    }

    /**
     * Compte le nombre total d'utilisateurs
     * @return Le nombre d'utilisateurs
     */
    @Transactional(readOnly = true)
    public long compterUtilisateurs() {
        return utilisateurRepository.count();
    }

    /**
     * Compte le nombre d'utilisateurs par rôle
     * @param role Le rôle
     * @return Le nombre d'utilisateurs
     */
    @Transactional(readOnly = true)
    public long compterParRole(String role) {
        return utilisateurRepository.countByRole(role);
    }

    /**
     * Compte le nombre d'utilisateurs actifs
     * @return Le nombre d'utilisateurs actifs
     */
    @Transactional(readOnly = true)
    public long compterUtilisateursActifs() {
        return utilisateurRepository.countByActifTrue();
    }

    /**
     * Vérifie si un email existe déjà
     * @param email L'email à vérifier
     * @return true si l'email existe
     */
    @Transactional(readOnly = true)
    public boolean emailExiste(String email) {
        return utilisateurRepository.existsByEmail(email);
    }
}


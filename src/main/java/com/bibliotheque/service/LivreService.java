package com.bibliotheque.service;

import com.bibliotheque.model.Livre;
import com.bibliotheque.repository.LivreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service métier pour gérer les livres.
 * Gère la logique métier liée aux livres : CRUD, recherche, disponibilité.
 */
@Service
@Transactional
public class LivreService {

    private final LivreRepository livreRepository;

    /**
     * Constructeur avec injection de dépendance
     * @param livreRepository Le repository des livres
     */
    public LivreService(LivreRepository livreRepository) {
        this.livreRepository = livreRepository;
    }

    /**
     * Récupère tous les livres
     * @return Liste de tous les livres
     */
    @Transactional(readOnly = true)
    public List<Livre> obtenirTousLesLivres() {
        return livreRepository.findAll();
    }

    /**
     * Récupère tous les livres avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page de livres
     */
    @Transactional(readOnly = true)
    public Page<Livre> obtenirTousLesLivres(Pageable pageable) {
        return livreRepository.findAll(pageable);
    }

    /**
     * Récupère un livre par son ID
     * @param id L'ID du livre
     * @return Optional contenant le livre si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<Livre> obtenirLivreParId(Long id) {
        return livreRepository.findById(id);
    }

    /**
     * Récupère un livre par son ISBN
     * @param isbn L'ISBN du livre
     * @return Optional contenant le livre si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<Livre> obtenirLivreParIsbn(String isbn) {
        return livreRepository.findByIsbn(isbn);
    }

    /**
     * Crée un nouveau livre
     * @param livre Le livre à créer
     * @return Le livre créé avec son ID généré
     * @throws IllegalArgumentException si l'ISBN existe déjà
     */
    public Livre creerLivre(Livre livre) {
        // Vérifier que l'ISBN n'existe pas déjà
        if (livreRepository.findByIsbn(livre.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("Un livre avec cet ISBN existe déjà: " + livre.getIsbn());
        }
        
        // Validation métier supplémentaire
        if (livre.getQuantiteDisponible() == null || livre.getQuantiteDisponible() < 0) {
            livre.setQuantiteDisponible(1); // Valeur par défaut
        }
        
        return livreRepository.save(livre);
    }

    /**
     * Met à jour un livre existant
     * @param id L'ID du livre à modifier
     * @param livreModifie Les nouvelles données du livre
     * @return Le livre modifié
     * @throws RuntimeException si le livre n'existe pas
     */
    public Livre modifierLivre(Long id, Livre livreModifie) {
        return livreRepository.findById(id)
                .map(livreExistant -> {
                    // Vérifier si l'ISBN a changé et s'il n'existe pas déjà
                    if (!livreExistant.getIsbn().equals(livreModifie.getIsbn())) {
                        if (livreRepository.findByIsbn(livreModifie.getIsbn()).isPresent()) {
                            throw new IllegalArgumentException("Un livre avec cet ISBN existe déjà: " + livreModifie.getIsbn());
                        }
                    }
                    
                    // Mise à jour des champs
                    livreExistant.setTitre(livreModifie.getTitre());
                    livreExistant.setIsbn(livreModifie.getIsbn());
                    livreExistant.setNombrePages(livreModifie.getNombrePages());
                    livreExistant.setQuantiteDisponible(livreModifie.getQuantiteDisponible());
                    livreExistant.setAnneePublication(livreModifie.getAnneePublication());
                    livreExistant.setDescription(livreModifie.getDescription());
                    livreExistant.setAuteur(livreModifie.getAuteur());
                    
                    return livreRepository.save(livreExistant);
                })
                .orElseThrow(() -> new RuntimeException("Livre non trouvé avec l'ID: " + id));
    }

    /**
     * Supprime un livre
     * @param id L'ID du livre à supprimer
     * @throws RuntimeException si le livre n'existe pas
     */
    public void supprimerLivre(Long id) {
        if (!livreRepository.existsById(id)) {
            throw new RuntimeException("Livre non trouvé avec l'ID: " + id);
        }
        livreRepository.deleteById(id);
    }

    /**
     * Recherche des livres par titre
     * @param titre Le titre à rechercher
     * @return Liste des livres correspondants
     */
    @Transactional(readOnly = true)
    public List<Livre> rechercherParTitre(String titre) {
        return livreRepository.findByTitreContainingIgnoreCase(titre);
    }

    /**
     * Recherche des livres par auteur
     * @param auteurId L'ID de l'auteur
     * @return Liste des livres de cet auteur
     */
    @Transactional(readOnly = true)
    public List<Livre> rechercherParAuteur(Long auteurId) {
        return livreRepository.findByAuteurId(auteurId);
    }

    /**
     * Récupère les livres disponibles (quantité > 0)
     * @return Liste des livres disponibles
     */
    @Transactional(readOnly = true)
    public List<Livre> obtenirLivresDisponibles() {
        return livreRepository.findLivresDisponibles();
    }

    /**
     * Récupère les livres disponibles avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page de livres disponibles
     */
    @Transactional(readOnly = true)
    public Page<Livre> obtenirLivresDisponibles(Pageable pageable) {
        return livreRepository.findLivresDisponibles(pageable);
    }

    /**
     * Recherche globale de livres avec pagination
     * @param keyword Le mot-clé à rechercher
     * @param pageable Les paramètres de pagination
     * @return Page de livres correspondants
     */
    @Transactional(readOnly = true)
    public Page<Livre> rechercherLivres(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return livreRepository.findAll(pageable);
        }
        return livreRepository.rechercherLivres(keyword, pageable);
    }

    /**
     * Recherche des livres par année de publication
     * @param annee L'année de publication
     * @return Liste des livres publiés cette année
     */
    @Transactional(readOnly = true)
    public List<Livre> rechercherParAnnee(Integer annee) {
        return livreRepository.findByAnneePublication(annee);
    }

    /**
     * Décrémente la quantité disponible d'un livre (lors d'un emprunt)
     * @param id L'ID du livre
     * @throws RuntimeException si le livre n'existe pas ou n'est pas disponible
     */
    public void decrementerQuantite(Long id) {
        Livre livre = livreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livre non trouvé avec l'ID: " + id));
        
        if (livre.getQuantiteDisponible() <= 0) {
            throw new RuntimeException("Ce livre n'est plus disponible");
        }
        
        livre.decrementerQuantite();
        livreRepository.save(livre);
    }

    /**
     * Incrémente la quantité disponible d'un livre (lors d'un retour)
     * @param id L'ID du livre
     * @throws RuntimeException si le livre n'existe pas
     */
    public void incrementerQuantite(Long id) {
        Livre livre = livreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livre non trouvé avec l'ID: " + id));
        
        livre.incrementerQuantite();
        livreRepository.save(livre);
    }

    /**
     * Compte le nombre total de livres
     * @return Le nombre de livres
     */
    @Transactional(readOnly = true)
    public long compterLivres() {
        return livreRepository.count();
    }

    /**
     * Compte le nombre de livres d'un auteur
     * @param auteurId L'ID de l'auteur
     * @return Le nombre de livres
     */
    @Transactional(readOnly = true)
    public long compterParAuteur(Long auteurId) {
        return livreRepository.countByAuteurId(auteurId);
    }
}

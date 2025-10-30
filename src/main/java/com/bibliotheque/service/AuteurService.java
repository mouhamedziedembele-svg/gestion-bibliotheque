package com.bibliotheque.service;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.repository.AuteurRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service métier pour gérer les auteurs.
 * Contient la logique métier et fait le lien entre les contrôleurs et le repository.
 */
@Service
@Transactional
public class AuteurService {

    private final AuteurRepository auteurRepository;

    /**
     * Constructeur avec injection de dépendance
     * @param auteurRepository Le repository des auteurs
     */
    public AuteurService(AuteurRepository auteurRepository) {
        this.auteurRepository = auteurRepository;
    }

    /**
     * Récupère tous les auteurs
     * @return Liste de tous les auteurs
     */
    @Transactional(readOnly = true)
    public List<Auteur> obtenirTousLesAuteurs() {
        return auteurRepository.findAll();
    }

    /**
     * Récupère tous les auteurs avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'auteurs
     */
    @Transactional(readOnly = true)
    public Page<Auteur> obtenirTousLesAuteurs(Pageable pageable) {
        return auteurRepository.findAll(pageable);
    }

    /**
     * Récupère un auteur par son ID
     * @param id L'ID de l'auteur
     * @return Optional contenant l'auteur si trouvé
     */
    @Transactional(readOnly = true)
    public Optional<Auteur> obtenirAuteurParId(Long id) {
        return auteurRepository.findById(id);
    }

    /**
     * Crée un nouvel auteur
     * @param auteur L'auteur à créer
     * @return L'auteur créé avec son ID généré
     */
    public Auteur creerAuteur(Auteur auteur) {
        // Validation métier supplémentaire si nécessaire
        if (auteur.getDateDeces() != null && auteur.getDateNaissance() != null) {
            if (auteur.getDateDeces().isBefore(auteur.getDateNaissance())) {
                throw new IllegalArgumentException("La date de décès ne peut pas être avant la date de naissance");
            }
        }
        return auteurRepository.save(auteur);
    }

    /**
     * Met à jour un auteur existant
     * @param id L'ID de l'auteur à modifier
     * @param auteurModifie Les nouvelles données de l'auteur
     * @return L'auteur modifié
     * @throws RuntimeException si l'auteur n'existe pas
     */
    public Auteur modifierAuteur(Long id, Auteur auteurModifie) {
        return auteurRepository.findById(id)
                .map(auteurExistant -> {
                    // Mise à jour des champs
                    auteurExistant.setNom(auteurModifie.getNom());
                    auteurExistant.setPrenom(auteurModifie.getPrenom());
                    auteurExistant.setBiographie(auteurModifie.getBiographie());
                    auteurExistant.setDateNaissance(auteurModifie.getDateNaissance());
                    auteurExistant.setDateDeces(auteurModifie.getDateDeces());
                    auteurExistant.setNationalite(auteurModifie.getNationalite());
                    
                    // Validation métier
                    if (auteurExistant.getDateDeces() != null && auteurExistant.getDateNaissance() != null) {
                        if (auteurExistant.getDateDeces().isBefore(auteurExistant.getDateNaissance())) {
                            throw new IllegalArgumentException("La date de décès ne peut pas être avant la date de naissance");
                        }
                    }
                    
                    return auteurRepository.save(auteurExistant);
                })
                .orElseThrow(() -> new RuntimeException("Auteur non trouvé avec l'ID: " + id));
    }

    /**
     * Supprime un auteur
     * @param id L'ID de l'auteur à supprimer
     * @throws RuntimeException si l'auteur n'existe pas
     */
    public void supprimerAuteur(Long id) {
        if (!auteurRepository.existsById(id)) {
            throw new RuntimeException("Auteur non trouvé avec l'ID: " + id);
        }
        auteurRepository.deleteById(id);
    }

    /**
     * Recherche des auteurs par nom
     * @param nom Le nom à rechercher
     * @return Liste des auteurs correspondants
     */
    @Transactional(readOnly = true)
    public List<Auteur> rechercherParNom(String nom) {
        return auteurRepository.findByNomContainingIgnoreCase(nom);
    }

    /**
     * Recherche des auteurs par prénom
     * @param prenom Le prénom à rechercher
     * @return Liste des auteurs correspondants
     */
    @Transactional(readOnly = true)
    public List<Auteur> rechercherParPrenom(String prenom) {
        return auteurRepository.findByPrenomContainingIgnoreCase(prenom);
    }

    /**
     * Recherche des auteurs par nationalité
     * @param nationalite La nationalité à rechercher
     * @return Liste des auteurs de cette nationalité
     */
    @Transactional(readOnly = true)
    public List<Auteur> rechercherParNationalite(String nationalite) {
        return auteurRepository.findByNationalite(nationalite);
    }

    /**
     * Recherche globale d'auteurs avec pagination
     * @param keyword Le mot-clé à rechercher
     * @param pageable Les paramètres de pagination
     * @return Page d'auteurs correspondants
     */
    @Transactional(readOnly = true)
    public Page<Auteur> rechercherAuteurs(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return auteurRepository.findAll(pageable);
        }
        return auteurRepository.rechercherAuteurs(keyword, pageable);
    }

    /**
     * Compte le nombre total d'auteurs
     * @return Le nombre d'auteurs
     */
    @Transactional(readOnly = true)
    public long compterAuteurs() {
        return auteurRepository.count();
    }

    /**
     * Compte le nombre d'auteurs par nationalité
     * @param nationalite La nationalité
     * @return Le nombre d'auteurs
     */
    @Transactional(readOnly = true)
    public long compterParNationalite(String nationalite) {
        return auteurRepository.countByNationalite(nationalite);
    }
}

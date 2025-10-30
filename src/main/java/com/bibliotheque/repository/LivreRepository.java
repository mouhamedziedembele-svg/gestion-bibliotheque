package com.bibliotheque.repository;

import com.bibliotheque.model.Livre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour gérer les opérations CRUD sur les livres.
 * Fournit des méthodes de recherche avancées et de pagination.
 */
@Repository
public interface LivreRepository extends JpaRepository<Livre, Long> {
    
    /**
     * Recherche un livre par son ISBN (identifiant unique)
     * @param isbn L'ISBN du livre
     * @return Optional contenant le livre si trouvé
     */
    Optional<Livre> findByIsbn(String isbn);
    
    /**
     * Recherche des livres par titre (insensible à la casse)
     * @param titre Le titre à rechercher
     * @return Liste des livres correspondants
     */
    List<Livre> findByTitreContainingIgnoreCase(String titre);
    
    /**
     * Recherche des livres par auteur
     * @param auteurId L'ID de l'auteur
     * @return Liste des livres de cet auteur
     */
    @Query("SELECT l FROM Livre l WHERE l.auteur.id = :auteurId")
    List<Livre> findByAuteurId(@Param("auteurId") Long auteurId);
    
    /**
     * Recherche des livres disponibles (quantité > 0)
     * @return Liste des livres disponibles
     */
    @Query("SELECT l FROM Livre l WHERE l.quantiteDisponible > 0")
    List<Livre> findLivresDisponibles();
    
    /**
     * Recherche des livres disponibles avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page de livres disponibles
     */
    @Query("SELECT l FROM Livre l WHERE l.quantiteDisponible > 0")
    Page<Livre> findLivresDisponibles(Pageable pageable);
    
    /**
     * Recherche globale dans titre, description et nom d'auteur avec pagination
     * @param keyword Le mot-clé à rechercher
     * @param pageable Les paramètres de pagination
     * @return Page de livres correspondants
     */
    @Query("SELECT l FROM Livre l LEFT JOIN l.auteur a WHERE " +
           "LOWER(l.titre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.prenom) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Livre> rechercherLivres(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * Recherche des livres par année de publication
     * @param annee L'année de publication
     * @return Liste des livres publiés cette année
     */
    List<Livre> findByAnneePublication(Integer annee);
    
    /**
     * Compte le nombre de livres d'un auteur
     * @param auteurId L'ID de l'auteur
     * @return Le nombre de livres
     */
    @Query("SELECT COUNT(l) FROM Livre l WHERE l.auteur.id = :auteurId")
    long countByAuteurId(@Param("auteurId") Long auteurId);
    
    /**
     * Trouve tous les livres avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page de livres
     */
    Page<Livre> findAll(Pageable pageable);
}

package com.bibliotheque.repository;

import com.bibliotheque.model.Auteur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository pour gérer les opérations CRUD sur les auteurs.
 * Hérite de JpaRepository qui fournit les méthodes de base (save, findById, delete, etc.)
 * et ajoute des méthodes personnalisées pour la recherche et la pagination.
 */
@Repository
public interface AuteurRepository extends JpaRepository<Auteur, Long> {
    
    /**
     * Recherche des auteurs par nom (insensible à la casse)
     * @param nom Le nom à rechercher
     * @return Liste des auteurs correspondants
     */
    List<Auteur> findByNomContainingIgnoreCase(String nom);
    
    /**
     * Recherche des auteurs par prénom (insensible à la casse)
     * @param prenom Le prénom à rechercher
     * @return Liste des auteurs correspondants
     */
    List<Auteur> findByPrenomContainingIgnoreCase(String prenom);
    
    /**
     * Recherche des auteurs par nationalité
     * @param nationalite La nationalité à rechercher
     * @return Liste des auteurs de cette nationalité
     */
    List<Auteur> findByNationalite(String nationalite);
    
    /**
     * Recherche globale dans nom, prénom et nationalité avec pagination
     * @param keyword Le mot-clé à rechercher
     * @param pageable Les paramètres de pagination
     * @return Page d'auteurs correspondants
     */
    @Query("SELECT a FROM Auteur a WHERE " +
           "LOWER(a.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.prenom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.nationalite) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Auteur> rechercherAuteurs(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * Compte le nombre d'auteurs par nationalité
     * @param nationalite La nationalité
     * @return Le nombre d'auteurs
     */
    long countByNationalite(String nationalite);
    
    /**
     * Trouve tous les auteurs avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'auteurs
     */
    Page<Auteur> findAll(Pageable pageable);
}

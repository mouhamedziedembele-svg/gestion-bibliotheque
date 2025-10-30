package com.bibliotheque.repository;

import com.bibliotheque.model.Utilisateur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour gérer les opérations CRUD sur les utilisateurs.
 * Gère l'authentification et les recherches d'utilisateurs.
 */
@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    
    /**
     * Trouve un utilisateur par son email (utilisé pour l'authentification)
     * @param email L'email de l'utilisateur
     * @return L'utilisateur trouvé ou null
     */
    Utilisateur findByEmail(String email);
    
    /**
     * Trouve un utilisateur par son email (version Optional)
     * @param email L'email de l'utilisateur
     * @return Optional contenant l'utilisateur si trouvé
     */
    Optional<Utilisateur> findByEmailIgnoreCase(String email);
    
    /**
     * Vérifie si un email existe déjà
     * @param email L'email à vérifier
     * @return true si l'email existe
     */
    boolean existsByEmail(String email);
    
    /**
     * Trouve les utilisateurs par rôle
     * @param role Le rôle recherché (ROLE_USER ou ROLE_ADMIN)
     * @return Liste des utilisateurs avec ce rôle
     */
    List<Utilisateur> findByRole(String role);
    
    /**
     * Trouve les utilisateurs par rôle avec pagination
     * @param role Le rôle recherché
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs
     */
    Page<Utilisateur> findByRole(String role, Pageable pageable);
    
    /**
     * Trouve les utilisateurs actifs
     * @return Liste des utilisateurs actifs
     */
    List<Utilisateur> findByActifTrue();
    
    /**
     * Trouve les utilisateurs actifs avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs actifs
     */
    Page<Utilisateur> findByActifTrue(Pageable pageable);
    
    /**
     * Recherche globale dans nom, prénom et email avec pagination
     * @param keyword Le mot-clé à rechercher
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs correspondants
     */
    @Query("SELECT u FROM Utilisateur u WHERE " +
           "LOWER(u.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.prenom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Utilisateur> rechercherUtilisateurs(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * Compte le nombre d'utilisateurs par rôle
     * @param role Le rôle
     * @return Le nombre d'utilisateurs
     */
    long countByRole(String role);
    
    /**
     * Compte le nombre d'utilisateurs actifs
     * @return Le nombre d'utilisateurs actifs
     */
    long countByActifTrue();
    
    /**
     * Trouve tous les utilisateurs avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'utilisateurs
     */
    Page<Utilisateur> findAll(Pageable pageable);
}

package com.bibliotheque.repository;

import com.bibliotheque.model.Emprunt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository pour gérer les opérations CRUD sur les emprunts.
 * Permet de suivre l'historique des emprunts et leur statut.
 */
@Repository
public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {
    
    /**
     * Trouve tous les emprunts d'un utilisateur
     * @param utilisateurId L'ID de l'utilisateur
     * @return Liste des emprunts de cet utilisateur
     */
    @Query("SELECT e FROM Emprunt e WHERE e.utilisateur.id = :utilisateurId ORDER BY e.dateEmprunt DESC")
    List<Emprunt> findByUtilisateurId(@Param("utilisateurId") Long utilisateurId);
    
    /**
     * Trouve tous les emprunts d'un utilisateur avec pagination
     * @param utilisateurId L'ID de l'utilisateur
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts
     */
    @Query("SELECT e FROM Emprunt e WHERE e.utilisateur.id = :utilisateurId ORDER BY e.dateEmprunt DESC")
    Page<Emprunt> findByUtilisateurId(@Param("utilisateurId") Long utilisateurId, Pageable pageable);
    
    /**
     * Trouve tous les emprunts d'un livre
     * @param livreId L'ID du livre
     * @return Liste des emprunts de ce livre
     */
    @Query("SELECT e FROM Emprunt e WHERE e.livre.id = :livreId ORDER BY e.dateEmprunt DESC")
    List<Emprunt> findByLivreId(@Param("livreId") Long livreId);
    
    /**
     * Trouve les emprunts en cours (non retournés)
     * @return Liste des emprunts en cours
     */
    @Query("SELECT e FROM Emprunt e WHERE e.statut = 'EN_COURS'")
    List<Emprunt> findEmpruntsEnCours();
    
    /**
     * Trouve les emprunts en cours avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts en cours
     */
    @Query("SELECT e FROM Emprunt e WHERE e.statut = 'EN_COURS' ORDER BY e.dateEmprunt DESC")
    Page<Emprunt> findEmpruntsEnCours(Pageable pageable);
    
    /**
     * Trouve les emprunts en retard (date de retour prévue dépassée et non retournés)
     * @param dateActuelle La date actuelle
     * @return Liste des emprunts en retard
     */
    @Query("SELECT e FROM Emprunt e WHERE e.dateRetourPrevue < :dateActuelle AND e.dateRetourEffective IS NULL")
    List<Emprunt> findEmpruntsEnRetard(@Param("dateActuelle") LocalDate dateActuelle);
    
    /**
     * Trouve les emprunts en retard avec pagination
     * @param dateActuelle La date actuelle
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts en retard
     */
    @Query("SELECT e FROM Emprunt e WHERE e.dateRetourPrevue < :dateActuelle AND e.dateRetourEffective IS NULL ORDER BY e.dateRetourPrevue ASC")
    Page<Emprunt> findEmpruntsEnRetard(@Param("dateActuelle") LocalDate dateActuelle, Pageable pageable);
    
    /**
     * Trouve les emprunts par statut
     * @param statut Le statut recherché (EN_COURS, RETOURNE, EN_RETARD)
     * @return Liste des emprunts avec ce statut
     */
    List<Emprunt> findByStatut(String statut);
    
    /**
     * Trouve les emprunts par statut avec pagination
     * @param statut Le statut recherché
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts
     */
    Page<Emprunt> findByStatut(String statut, Pageable pageable);
    
    /**
     * Compte le nombre d'emprunts en cours pour un utilisateur
     * @param utilisateurId L'ID de l'utilisateur
     * @return Le nombre d'emprunts en cours
     */
    @Query("SELECT COUNT(e) FROM Emprunt e WHERE e.utilisateur.id = :utilisateurId AND e.statut = 'EN_COURS'")
    long countEmpruntsEnCoursByUtilisateur(@Param("utilisateurId") Long utilisateurId);
    
    /**
     * Compte le nombre d'emprunts en cours pour un livre
     * @param livreId L'ID du livre
     * @return Le nombre d'emprunts en cours
     */
    @Query("SELECT COUNT(e) FROM Emprunt e WHERE e.livre.id = :livreId AND e.statut = 'EN_COURS'")
    long countEmpruntsEnCoursByLivre(@Param("livreId") Long livreId);
    
    /**
     * Trouve les emprunts entre deux dates
     * @param dateDebut Date de début
     * @param dateFin Date de fin
     * @return Liste des emprunts dans cette période
     */
    @Query("SELECT e FROM Emprunt e WHERE e.dateEmprunt BETWEEN :dateDebut AND :dateFin ORDER BY e.dateEmprunt DESC")
    List<Emprunt> findByDateEmpruntBetween(@Param("dateDebut") LocalDate dateDebut, @Param("dateFin") LocalDate dateFin);
    
    /**
     * Trouve tous les emprunts avec pagination
     * @param pageable Les paramètres de pagination
     * @return Page d'emprunts
     */
    Page<Emprunt> findAll(Pageable pageable);
}

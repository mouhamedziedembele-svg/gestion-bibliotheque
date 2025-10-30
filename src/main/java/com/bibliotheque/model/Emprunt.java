package com.bibliotheque.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * Entité représentant un emprunt de livre par un utilisateur.
 * Gère le cycle de vie d'un emprunt : date d'emprunt, date de retour prévue et date de retour effective.
 */
@Entity
@Table(name = "emprunts")
public class Emprunt {

    /**
     * Identifiant unique de l'emprunt, généré automatiquement
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Livre emprunté - relation Many-to-One (plusieurs emprunts pour un livre)
     * LAZY loading pour optimiser les performances
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livre_id", nullable = false)
    @NotNull(message = "Le livre est obligatoire")
    private Livre livre;

    /**
     * Utilisateur qui emprunte le livre - relation Many-to-One
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    @NotNull(message = "L'utilisateur est obligatoire")
    private Utilisateur utilisateur;

    /**
     * Date à laquelle l'emprunt a été effectué
     */
    @NotNull(message = "La date d'emprunt est obligatoire")
    @PastOrPresent(message = "La date d'emprunt ne peut pas être dans le futur")
    @Column(name = "date_emprunt", nullable = false)
    private LocalDate dateEmprunt;

    /**
     * Date prévue de retour du livre (généralement 2-4 semaines après l'emprunt)
     */
    @NotNull(message = "La date de retour prévue est obligatoire")
    @FutureOrPresent(message = "La date de retour doit être aujourd'hui ou dans le futur")
    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    /**
     * Date effective de retour du livre (null si le livre n'est pas encore retourné)
     */
    @Column(name = "date_retour_effective")
    private LocalDate dateRetourEffective;

    /**
     * Statut de l'emprunt : EN_COURS, RETOURNE, EN_RETARD
     */
    @NotBlank(message = "Le statut est obligatoire")
    @Column(nullable = false, length = 20)
    private String statut;

    // Constructeurs
    
    /**
     * Constructeur par défaut requis par JPA
     */
    public Emprunt() {
        this.statut = "EN_COURS"; // Statut par défaut lors de la création
    }

    /**
     * Constructeur avec paramètres pour créer un nouvel emprunt
     * @param livre Le livre à emprunter
     * @param utilisateur L'utilisateur qui emprunte
     * @param dateEmprunt La date de l'emprunt
     * @param dateRetourPrevue La date prévue de retour
     */
    public Emprunt(Livre livre, Utilisateur utilisateur, LocalDate dateEmprunt, LocalDate dateRetourPrevue) {
        this();
        this.livre = livre;
        this.utilisateur = utilisateur;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
    }

    // Getters et Setters avec commentaires
    
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }

    public Livre getLivre() { 
        return livre; 
    }
    
    public void setLivre(Livre livre) { 
        this.livre = livre; 
    }

    public Utilisateur getUtilisateur() { 
        return utilisateur; 
    }
    
    public void setUtilisateur(Utilisateur utilisateur) { 
        this.utilisateur = utilisateur; 
    }

    public LocalDate getDateEmprunt() { 
        return dateEmprunt; 
    }
    
    public void setDateEmprunt(LocalDate dateEmprunt) { 
        this.dateEmprunt = dateEmprunt; 
    }

    public LocalDate getDateRetourPrevue() { 
        return dateRetourPrevue; 
    }
    
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { 
        this.dateRetourPrevue = dateRetourPrevue; 
    }

    public LocalDate getDateRetourEffective() { 
        return dateRetourEffective; 
    }
    
    public void setDateRetourEffective(LocalDate dateRetourEffective) { 
        this.dateRetourEffective = dateRetourEffective; 
    }

    public String getStatut() { 
        return statut; 
    }
    
    public void setStatut(String statut) { 
        this.statut = statut; 
    }

    // Méthodes utilitaires
    
    /**
     * Vérifie si l'emprunt est en retard
     * @return true si la date actuelle dépasse la date de retour prévue et que le livre n'est pas retourné
     */
    public boolean estEnRetard() {
        return dateRetourEffective == null && LocalDate.now().isAfter(dateRetourPrevue);
    }

    /**
     * Marque l'emprunt comme retourné en définissant la date de retour effective
     * Logique intelligente :
     * - Si retour avant ou à la date prévue : utilise la date de retour prévue
     * - Si retour après la date prévue : utilise la date du jour (retard)
     */
    public void marquerCommeRetourne() {
        LocalDate aujourdhui = LocalDate.now();
        
        // Si le livre est retourné avant ou à la date prévue, on enregistre la date prévue
        // Sinon, on enregistre la date du jour pour refléter le retard
        if (aujourdhui.isBefore(dateRetourPrevue) || aujourdhui.isEqual(dateRetourPrevue)) {
            this.dateRetourEffective = dateRetourPrevue;
        } else {
            this.dateRetourEffective = aujourdhui;
        }
        
        this.statut = "RETOURNE";
    }

    /**
     * Calcule le nombre de jours de retard
     * @return le nombre de jours de retard, 0 si pas de retard
     */
    public long getJoursDeRetard() {
        if (!estEnRetard()) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(dateRetourPrevue, LocalDate.now());
    }

    @Override
    public String toString() {
        return "Emprunt{" +
                "id=" + id +
                ", livre=" + (livre != null ? livre.getTitre() : "null") +
                ", utilisateur=" + (utilisateur != null ? utilisateur.getNom() : "null") +
                ", dateEmprunt=" + dateEmprunt +
                ", statut='" + statut + '\'' +
                '}';
    }
}

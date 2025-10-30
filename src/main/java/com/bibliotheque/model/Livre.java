package com.bibliotheque.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Year;

/**
 * Entité représentant un livre dans la bibliothèque.
 * Un livre peut être écrit par un seul auteur mais peut être emprunté plusieurs fois.
 */
@Entity
@Table(name = "livres")
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 2, max = 200, message = "Le titre doit contenir entre 2 et 200 caractères")
    @Column(nullable = false, length = 200)
    private String titre;

    @NotBlank(message = "L'ISBN est obligatoire")
    @Pattern(regexp = "^(?=(?:\\D*\\d){10}(?:(?:\\D*\\d){3})?$)[\\d-]+", 
             message = "Format ISBN invalide (ex: 123-4-56-789012-3)")
    @Column(unique = true, nullable = false, length = 17)
    private String isbn;

    @Min(value = 1, message = "Le nombre de pages doit être supérieur à 0")
    @Column(nullable = false)
    private Integer nombrePages;

    @Min(value = 0, message = "La quantité ne peut pas être négative")
    @Column(nullable = false)
    private Integer quantiteDisponible;

    @Min(value = 1000, message = "L'année doit être supérieure à 1000")
    @Max(value = 2100, message = "L'année ne peut pas être dans le futur lointain")
    @Column(name = "annee_publication")
    private Integer anneePublication;

    @Size(max = 1000, message = "La description ne peut pas dépasser 1000 caractères")
    @Column(length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id", nullable = false)
    @NotNull(message = "L'auteur est obligatoire")
    private Auteur auteur;

    // Constructeurs
    public Livre() {
        this.quantiteDisponible = 1; // Valeur par défaut
    }

    public Livre(String titre, String isbn, Auteur auteur) {
        this();
        this.titre = titre;
        this.isbn = isbn;
        this.auteur = auteur;
    }

    // Getters et Setters
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }

    public String getTitre() { 
        return titre; 
    }
    
    public void setTitre(String titre) { 
        this.titre = titre; 
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getNombrePages() {
        return nombrePages;
    }

    public void setNombrePages(Integer nombrePages) {
        this.nombrePages = nombrePages;
    }

    public Integer getQuantiteDisponible() {
        return quantiteDisponible;
    }

    public void setQuantiteDisponible(Integer quantiteDisponible) {
        this.quantiteDisponible = quantiteDisponible;
    }

    public Integer getAnneePublication() {
        return anneePublication;
    }

    public void setAnneePublication(Integer anneePublication) {
        this.anneePublication = anneePublication;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Auteur getAuteur() { 
        return auteur; 
    }
    
    public void setAuteur(Auteur auteur) { 
        this.auteur = auteur; 
    }

    // Méthodes utilitaires
    public void decrementerQuantite() {
        if (this.quantiteDisponible > 0) {
            this.quantiteDisponible--;
        }
    }

    public void incrementerQuantite() {
        this.quantiteDisponible++;
    }

    @Override
    public String toString() {
        return "Livre{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", isbn='" + isbn + '\'' +
                ", quantiteDisponible=" + quantiteDisponible +
                '}';
    }
}

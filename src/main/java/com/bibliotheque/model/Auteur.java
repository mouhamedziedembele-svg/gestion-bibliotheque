package com.bibliotheque.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Entité représentant un auteur dans la bibliothèque.
 * Un auteur peut avoir écrit plusieurs livres.
 */
@Entity
@Table(name = "auteurs")
public class Auteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, length = 100)
    private String nom;

    @Size(max = 100, message = "Le prénom ne peut pas dépasser 100 caractères")
    @Column(length = 100)
    private String prenom;

    @Size(max = 1000, message = "La biographie ne peut pas dépasser 1000 caractères")
    @Column(length = 1000)
    private String biographie;

    @Past(message = "La date de naissance doit être dans le passé")
    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Column(name = "date_deces")
    private LocalDate dateDeces;

    @Size(max = 100, message = "Le pays ne peut pas dépasser 100 caractères")
    @Column(length = 100)
    private String nationalite;

    @OneToMany(mappedBy = "auteur", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Livre> livres;

    // Constructeurs
    public Auteur() {}

    public Auteur(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    // Getters et Setters
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }

    public String getNom() { 
        return nom; 
    }
    
    public void setNom(String nom) { 
        this.nom = nom; 
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getBiographie() {
        return biographie;
    }

    public void setBiographie(String biographie) {
        this.biographie = biographie;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public LocalDate getDateDeces() {
        return dateDeces;
    }

    public void setDateDeces(LocalDate dateDeces) {
        this.dateDeces = dateDeces;
    }

    public String getNationalite() {
        return nationalite;
    }

    public void setNationalite(String nationalite) {
        this.nationalite = nationalite;
    }

    public List<Livre> getLivres() { 
        return livres; 
    }
    
    public void setLivres(List<Livre> livres) { 
        this.livres = livres; 
    }

    // Méthodes utilitaires
    public String getNomComplet() {
        return (prenom != null ? prenom + " " : "") + nom;
    }

    @Override
    public String toString() {
        return "Auteur{" +
                "id=" + id +
                ", nomComplet='" + getNomComplet() + '\'' +
                ", nationalite='" + nationalite + '\'' +
                '}';
    }
}

package com.bibliotheque.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entité représentant un utilisateur de la bibliothèque.
 * Un utilisateur peut être un simple membre (USER) ou un administrateur (ADMIN).
 * Les utilisateurs peuvent emprunter des livres.
 */
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    /**
     * Identifiant unique de l'utilisateur, généré automatiquement
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nom complet de l'utilisateur
     */
    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Column(nullable = false, length = 100)
    private String nom;

    /**
     * Prénom de l'utilisateur
     */
    @Size(max = 100, message = "Le prénom ne peut pas dépasser 100 caractères")
    @Column(length = 100)
    private String prenom;

    /**
     * Email de l'utilisateur - utilisé comme identifiant de connexion
     * Doit être unique dans le système
     */
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    @Column(unique = true, nullable = false, length = 150)
    private String email;

    /**
     * Mot de passe hashé (BCrypt)
     * Ne jamais stocker le mot de passe en clair !
     */
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères")
    @Column(nullable = false)
    private String password;

    /**
     * Rôle de l'utilisateur : ROLE_USER ou ROLE_ADMIN
     * Le préfixe ROLE_ est requis par Spring Security
     */
    @NotBlank(message = "Le rôle est obligatoire")
    @Column(nullable = false, length = 20)
    private String role;

    /**
     * Numéro de téléphone de l'utilisateur (optionnel)
     */
    @Pattern(regexp = "^[0-9]{10}$", message = "Le numéro de téléphone doit contenir 10 chiffres")
    @Column(length = 15)
    private String telephone;

    /**
     * Adresse de l'utilisateur (optionnel)
     */
    @Size(max = 200, message = "L'adresse ne peut pas dépasser 200 caractères")
    @Column(length = 200)
    private String adresse;

    /**
     * Date de création du compte
     */
    @Column(name = "date_creation", nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    /**
     * Compte actif ou désactivé
     */
    @Column(nullable = false)
    private Boolean actif;

    /**
     * Liste des emprunts effectués par cet utilisateur
     * Relation One-to-Many avec Emprunt
     */
    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Emprunt> emprunts;

    // Constructeurs

    /**
     * Constructeur par défaut requis par JPA
     * Initialise les valeurs par défaut
     */
    public Utilisateur() {
        this.role = "ROLE_USER"; // Rôle par défaut
        this.actif = true; // Compte actif par défaut
        this.dateCreation = LocalDateTime.now();
    }

    /**
     * Constructeur avec paramètres essentiels
     * @param nom Nom de l'utilisateur
     * @param email Email de l'utilisateur
     * @param password Mot de passe (sera hashé)
     * @param role Rôle de l'utilisateur
     */
    public Utilisateur(String nom, String email, String password, String role) {
        this();
        this.nom = nom;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getters et Setters avec commentaires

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

    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email; 
    }

    public String getPassword() { 
        return password; 
    }
    
    public void setPassword(String password) { 
        this.password = password; 
    }

    public String getRole() { 
        return role; 
    }
    
    public void setRole(String role) { 
        this.role = role; 
    }

    public String getTelephone() { 
        return telephone; 
    }
    
    public void setTelephone(String telephone) { 
        this.telephone = telephone; 
    }

    public String getAdresse() { 
        return adresse; 
    }
    
    public void setAdresse(String adresse) { 
        this.adresse = adresse; 
    }

    public LocalDateTime getDateCreation() { 
        return dateCreation; 
    }
    
    public void setDateCreation(LocalDateTime dateCreation) { 
        this.dateCreation = dateCreation; 
    }

    public Boolean getActif() { 
        return actif; 
    }
    
    public void setActif(Boolean actif) { 
        this.actif = actif; 
    }

    public List<Emprunt> getEmprunts() { 
        return emprunts; 
    }
    
    public void setEmprunts(List<Emprunt> emprunts) { 
        this.emprunts = emprunts; 
    }

    // Méthodes utilitaires

    /**
     * Retourne le nom complet de l'utilisateur
     * @return Prénom + Nom ou juste Nom si pas de prénom
     */
    public String getNomComplet() {
        return (prenom != null ? prenom + " " : "") + nom;
    }

    /**
     * Vérifie si l'utilisateur est un administrateur
     * @return true si le rôle est ROLE_ADMIN
     */
    public boolean estAdmin() {
        return "ROLE_ADMIN".equals(role);
    }

    /**
     * Compte le nombre d'emprunts en cours (non retournés)
     * @return le nombre d'emprunts actifs
     */
    public long getNombreEmpruntsEnCours() {
        if (emprunts == null) {
            return 0;
        }
        return emprunts.stream()
                .filter(e -> "EN_COURS".equals(e.getStatut()))
                .count();
    }

    @Override
    public String toString() {
        return "Utilisateur{" +
                "id=" + id +
                ", nomComplet='" + getNomComplet() + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", actif=" + actif +
                '}';
    }
}

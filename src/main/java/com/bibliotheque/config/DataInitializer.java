package com.bibliotheque.config;

import com.bibliotheque.model.Auteur;
import com.bibliotheque.model.Livre;
import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.repository.AuteurRepository;
import com.bibliotheque.repository.LivreRepository;
import com.bibliotheque.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;

/**
 * Classe de configuration pour initialiser la base de données avec des données de test.
 * S'exécute automatiquement au démarrage de l'application.
 */
@Configuration
public class DataInitializer {

    /**
     * Bean qui s'exécute au démarrage pour insérer des données de test
     * @param auteurRepository Repository des auteurs
     * @param livreRepository Repository des livres
     * @param utilisateurRepository Repository des utilisateurs
     * @return CommandLineRunner
     */
    @Bean
    public CommandLineRunner initData(
            AuteurRepository auteurRepository,
            LivreRepository livreRepository,
            UtilisateurRepository utilisateurRepository) {
        
        return args -> {
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            
            // Vérifier si des données existent déjà
            if (utilisateurRepository.count() > 0) {
                System.out.println("La base de données contient déjà des données. Initialisation ignorée.");
                return;
            }
            
            System.out.println("Initialisation de la base de données avec des données de test...");
            
            // ========== CRÉATION DES UTILISATEURS ==========
            
            // Créer uniquement un administrateur
            Utilisateur admin = new Utilisateur();
            admin.setNom("Admin");
            admin.setPrenom("Super");
            admin.setEmail("admin@bibliotheque.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            admin.setTelephone("0123456789");
            admin.setAdresse("1 Rue de l'Administration");
            admin.setActif(true);
            utilisateurRepository.save(admin);
            System.out.println("✓ Administrateur créé : admin@bibliotheque.com / admin123");
            System.out.println("✓ Les autres utilisateurs peuvent s'inscrire via le formulaire d'inscription");
            
            // ========== CRÉATION DES AUTEURS ==========
            
            Auteur hugo = new Auteur();
            hugo.setNom("Hugo");
            hugo.setPrenom("Victor");
            hugo.setDateNaissance(LocalDate.of(1802, 2, 26));
            hugo.setDateDeces(LocalDate.of(1885, 5, 22));
            hugo.setNationalite("Française");
            hugo.setBiographie("Écrivain, poète, dramaturge et homme politique français du XIXe siècle.");
            auteurRepository.save(hugo);
            
            Auteur camus = new Auteur();
            camus.setNom("Camus");
            camus.setPrenom("Albert");
            camus.setDateNaissance(LocalDate.of(1913, 11, 7));
            camus.setDateDeces(LocalDate.of(1960, 1, 4));
            camus.setNationalite("Française");
            camus.setBiographie("Écrivain, philosophe, romancier et nouvelliste français. Prix Nobel de littérature en 1957.");
            auteurRepository.save(camus);
            
            Auteur rowling = new Auteur();
            rowling.setNom("Rowling");
            rowling.setPrenom("J.K.");
            rowling.setDateNaissance(LocalDate.of(1965, 7, 31));
            rowling.setNationalite("Britannique");
            rowling.setBiographie("Auteure britannique, connue pour la série Harry Potter.");
            auteurRepository.save(rowling);
            
            Auteur tolkien = new Auteur();
            tolkien.setNom("Tolkien");
            tolkien.setPrenom("J.R.R.");
            tolkien.setDateNaissance(LocalDate.of(1892, 1, 3));
            tolkien.setDateDeces(LocalDate.of(1973, 9, 2));
            tolkien.setNationalite("Britannique");
            tolkien.setBiographie("Écrivain, poète, philologue et professeur d'université britannique, auteur du Seigneur des Anneaux.");
            auteurRepository.save(tolkien);
            
            Auteur zola = new Auteur();
            zola.setNom("Zola");
            zola.setPrenom("Émile");
            zola.setDateNaissance(LocalDate.of(1840, 4, 2));
            zola.setDateDeces(LocalDate.of(1902, 9, 29));
            zola.setNationalite("Française");
            zola.setBiographie("Écrivain et journaliste français, chef de file du naturalisme.");
            auteurRepository.save(zola);
            
            System.out.println("✓ 5 auteurs créés");
            
            // ========== CRÉATION DES LIVRES ==========
            
            Livre livre1 = new Livre();
            livre1.setTitre("Les Misérables");
            livre1.setIsbn("978-2-07-036012-1");
            livre1.setAuteur(hugo);
            livre1.setNombrePages(1488);
            livre1.setAnneePublication(1862);
            livre1.setQuantiteDisponible(3);
            livre1.setDescription("Roman social de Victor Hugo publié en 1862, l'un des plus populaires de la littérature française.");
            livreRepository.save(livre1);
            
            Livre livre2 = new Livre();
            livre2.setTitre("Notre-Dame de Paris");
            livre2.setIsbn("978-2-253-09668-7");
            livre2.setAuteur(hugo);
            livre2.setNombrePages(752);
            livre2.setAnneePublication(1831);
            livre2.setQuantiteDisponible(2);
            livre2.setDescription("Roman historique de Victor Hugo, publié en 1831.");
            livreRepository.save(livre2);
            
            Livre livre3 = new Livre();
            livre3.setTitre("L'Étranger");
            livre3.setIsbn("978-2-07-036002-2");
            livre3.setAuteur(camus);
            livre3.setNombrePages(186);
            livre3.setAnneePublication(1942);
            livre3.setQuantiteDisponible(4);
            livre3.setDescription("Premier roman d'Albert Camus, paru en 1942, considéré comme un classique de la littérature française.");
            livreRepository.save(livre3);
            
            Livre livre4 = new Livre();
            livre4.setTitre("La Peste");
            livre4.setIsbn("978-2-07-036003-9");
            livre4.setAuteur(camus);
            livre4.setNombrePages(352);
            livre4.setAnneePublication(1947);
            livre4.setQuantiteDisponible(3);
            livre4.setDescription("Roman d'Albert Camus publié en 1947, allégorie de l'épidémie de peste qui s'abat sur Oran.");
            livreRepository.save(livre4);
            
            Livre livre5 = new Livre();
            livre5.setTitre("Harry Potter à l'école des sorciers");
            livre5.setIsbn("978-2-07-054120-4");
            livre5.setAuteur(rowling);
            livre5.setNombrePages(320);
            livre5.setAnneePublication(1997);
            livre5.setQuantiteDisponible(5);
            livre5.setDescription("Premier tome de la saga Harry Potter, publié en 1997.");
            livreRepository.save(livre5);
            
            Livre livre6 = new Livre();
            livre6.setTitre("Le Seigneur des Anneaux - La Communauté de l'Anneau");
            livre6.setIsbn("978-2-266-15410-9");
            livre6.setAuteur(tolkien);
            livre6.setNombrePages(656);
            livre6.setAnneePublication(1954);
            livre6.setQuantiteDisponible(2);
            livre6.setDescription("Premier tome de la trilogie du Seigneur des Anneaux.");
            livreRepository.save(livre6);
            
            Livre livre7 = new Livre();
            livre7.setTitre("Germinal");
            livre7.setIsbn("978-2-253-00428-1");
            livre7.setAuteur(zola);
            livre7.setNombrePages(592);
            livre7.setAnneePublication(1885);
            livre7.setQuantiteDisponible(3);
            livre7.setDescription("Roman d'Émile Zola publié en 1885, treizième volume de la série Les Rougon-Macquart.");
            livreRepository.save(livre7);
            
            Livre livre8 = new Livre();
            livre8.setTitre("L'Assommoir");
            livre8.setIsbn("978-2-253-00429-8");
            livre8.setAuteur(zola);
            livre8.setNombrePages(544);
            livre8.setAnneePublication(1877);
            livre8.setQuantiteDisponible(2);
            livre8.setDescription("Roman d'Émile Zola publié en 1877, septième volume de la série Les Rougon-Macquart.");
            livreRepository.save(livre8);
            
            System.out.println("✓ 8 livres créés");
            
            System.out.println("\n========================================");
            System.out.println("Initialisation terminée avec succès !");
            System.out.println("========================================");
            System.out.println("Compte administrateur:");
            System.out.println("  Email: admin@bibliotheque.com");
            System.out.println("  Mot de passe: admin123");
            System.out.println("\nLes utilisateurs peuvent s'inscrire via:");
            System.out.println("  http://localhost:8080/register");
            System.out.println("========================================\n");
        };
    }
}

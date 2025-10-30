package com.bibliotheque.service;

import com.bibliotheque.model.Utilisateur;
import com.bibliotheque.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email);
        if (utilisateur == null) {
            throw new UsernameNotFoundException("Utilisateur non trouvé : " + email);
        }

        // Vérifier si l'utilisateur est actif
        if (utilisateur.getActif() == null || !utilisateur.getActif()) {
            throw new UsernameNotFoundException("Compte désactivé : " + email);
        }

        // Extraire le rôle sans le préfixe ROLE_ si présent
        String role = utilisateur.getRole();
        if (role.startsWith("ROLE_")) {
            role = role.substring(5); // Enlever "ROLE_"
        }

        return User.builder()
                .username(utilisateur.getEmail())
                .password(utilisateur.getPassword())
                .roles(role) // ADMIN ou USER (sans le préfixe ROLE_)
                .disabled(utilisateur.getActif() == null || !utilisateur.getActif())
                .build();
    }
}

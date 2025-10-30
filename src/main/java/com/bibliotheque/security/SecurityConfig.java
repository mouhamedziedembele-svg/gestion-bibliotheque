package com.bibliotheque.security;

import com.bibliotheque.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Désactiver CSRF pour les API REST (à activer en production avec tokens)
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")
                )
                .authorizeHttpRequests(auth -> auth
                        // Pages publiques (accessibles sans connexion)
                        .requestMatchers("/", "/index", "/login", "/register", "/recherche").permitAll()
                        
                        // Ressources statiques
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/h2-console/**").permitAll()
                        
                        // Pages admin web - ADMIN uniquement
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        
                        // API Admin - ADMIN uniquement
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        
                        // Pages utilisateur authentifié
                        .requestMatchers("/faire-emprunt", "/mes-emprunts").authenticated()
                        
                        // API Utilisateur - authentification requise
                        .requestMatchers("/api/user/**").authenticated()
                        
                        // API Publique
                        .requestMatchers("/api/public/**").permitAll()
                        
                        // Tout le reste est accessible (pour permettre l'accès au catalogue)
                        .anyRequest().permitAll()
                )
                // Désactiver la protection des frames pour H2 Console
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .formLogin(login -> login
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            // Rediriger vers le dashboard admin si l'utilisateur est admin
                            if (authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                                response.sendRedirect("/admin/dashboard");
                            } else {
                                // Sinon rediriger vers la page d'accueil
                                response.sendRedirect("/");
                            }
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                // Configuration pour les API REST
                .httpBasic(httpBasic -> {});

        return http.build();
    }
}

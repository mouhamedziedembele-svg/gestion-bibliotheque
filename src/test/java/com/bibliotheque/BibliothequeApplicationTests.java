package com.bibliotheque;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Tests de base pour vérifier que le contexte Spring Boot se charge correctement.
 * Utilise une configuration de test pour éviter les dépendances à la base de données.
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class BibliothequeApplicationTests {

	@Test
	void contextLoads() {
		// Ce test vérifie simplement que le contexte Spring se charge sans erreur
	}

}

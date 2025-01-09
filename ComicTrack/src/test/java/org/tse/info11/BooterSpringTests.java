package org.tse.info11;

import backend.BooterSpring;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = BooterSpring.class)  // Indique la classe principale Spring Boot
class BooterSpringTests {

    @Test
    void contextLoads() {
        // Test de vérification du contexte
    }

}

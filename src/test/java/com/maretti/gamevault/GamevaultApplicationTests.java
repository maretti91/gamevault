package com.maretti.gamevault;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest // Carga el contexto completo de Spring Boot
@ActiveProfiles("test") // Carga application-test.yml (secreto JWT y contraseña de prueba)
@Testcontainers // Gestiona el ciclo de vida de los @Container
class GamevaultApplicationTests {

    // Contenedor de PostgreSQL desechable: el contexto necesita una base de datos real
    @Container
    @ServiceConnection // Spring configura el datasource apuntando a este contenedor
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Test // Ejecuta la prueba con JUnit 5
    void contextLoads() {
        // La prueba supera la comprobación si Spring inicia sin errores.
    }
}

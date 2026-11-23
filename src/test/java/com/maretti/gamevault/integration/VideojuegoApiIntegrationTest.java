package com.maretti.gamevault.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest         // Arranca la aplicación completa
@AutoConfigureMockMvc   // Peticiones HTTP simuladas que pasan por todos los filtros (JWT incluido)
@ActiveProfiles("test") // Carga application-test.yml
@Testcontainers         // Gestiona el ciclo de vida de los @Container
class VideojuegoApiIntegrationTest {

    // static: un único contenedor compartido por todos los tests de la clase
    @Container
    @ServiceConnection // Spring configura el datasource apuntando a este contenedor
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18-alpine");

    @Autowired
    private MockMvc mockMvc;

    // Devuelve el token JWT del admin creado por UsuariosSeed
    private String loginComoAdmin() throws Exception {
        String respuesta = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin",
                                  "password": "admintest123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(respuesta, "$.accessToken");
    }

    // Crea un estudio y devuelve su id
    private Long crearEstudio(String adminToken, String nombre) throws Exception {
        String respuesta = mockMvc.perform(post("/api/v1/estudios")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "%s",
                                  "pais": "España"
                                }
                                """.formatted(nombre)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // JsonPath devuelve Integer; se convierte a Long
        return ((Number) JsonPath.read(respuesta, "$.id")).longValue();
    }

    @Test
    void filtrarPorPlataforma_DebeDevolverElVideojuego_CuandoLaTiene() throws Exception {
        String token = loginComoAdmin();
        Long estudioId = crearEstudio(token, "Supergiant Games");
        String titulo = "Hades " + UUID.randomUUID(); // Único para aislar este test del resto

        // Crea el videojuego con Steam en detallesPlataforma (columna jsonb)
        String respuesta = mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "%s",
                                  "precio": 24.99,
                                  "fechaLanzamiento": "2020-09-17",
                                  "estudioId": %d,
                                  "detallesPlataforma": { "steam": { "idApp": 123 } }
                                }
                                """.formatted(titulo, estudioId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long videojuegoId = ((Number) JsonPath.read(respuesta, "$.id")).longValue();

        // GET público: el filtro plataforma usa jsonb_exists en PostgreSQL
        mockMvc.perform(get("/api/v1/videojuegos")
                        .param("plataforma", "steam")
                        .param("titulo", titulo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(videojuegoId))
                .andExpect(jsonPath("$.content[0].detallesPlataforma.steam.idApp").value(123)); // El JSON se ha persistido
    }

    @Test
    void filtrarPorPlataforma_NoDebeDevolverElVideojuego_CuandoNoLaTiene() throws Exception {
        String token = loginComoAdmin();
        Long estudioId = crearEstudio(token, "Supergiant Games");
        String titulo = "Hades " + UUID.randomUUID();

        // El videojuego solo tiene Steam
        mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "%s",
                                  "precio": 24.99,
                                  "fechaLanzamiento": "2020-09-17",
                                  "estudioId": %d,
                                  "detallesPlataforma": { "steam": { "idApp": 123 } }
                                }
                                """.formatted(titulo, estudioId)))
                .andExpect(status().isCreated()); // Asegura que el dato existe antes de filtrar

        // Filtra por una plataforma que no tiene: no debe aparecer
        mockMvc.perform(get("/api/v1/videojuegos")
                        .param("plataforma", "xbox")
                        .param("titulo", titulo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void crearVideojuego_DebeDevolver404_CuandoElEstudioNoExiste() throws Exception {
        String token = loginComoAdmin();

        mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Juego sin estudio",
                                  "precio": 10.00,
                                  "fechaLanzamiento": "2020-01-01",
                                  "estudioId": 999999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Estudio no encontrado"))
                .andExpect(jsonPath("$.path").value("/api/v1/videojuegos"));
    }

    @Test
    void actualizarVideojuego_DebeDevolver400_CuandoElPrecioEsNegativo() throws Exception {
        String token = loginComoAdmin();
        Long estudioId = crearEstudio(token, "Supergiant Games");

        String respuesta = mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Hades",
                                  "precio": 24.99,
                                  "fechaLanzamiento": "2020-09-17",
                                  "estudioId": %d
                                }
                                """.formatted(estudioId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long videojuegoId = ((Number) JsonPath.read(respuesta, "$.id")).longValue();

        // Precio negativo: lo rechaza @PositiveOrZero del DTO
        mockMvc.perform(put("/api/v1/videojuegos/" + videojuegoId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Hades",
                                  "precio": -5.00,
                                  "fechaLanzamiento": "2020-09-17",
                                  "estudioId": %d
                                }
                                """.formatted(estudioId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fields.precio[0]").value("El precio no puede ser negativo"))
                .andExpect(jsonPath("$.path").value("/api/v1/videojuegos/" + videojuegoId));

        // El precio guardado no ha cambiado
        mockMvc.perform(get("/api/v1/videojuegos/" + videojuegoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(24.99));
    }

    @Test
    void actualizarVideojuego_DebeDevolver404_CuandoElVideojuegoNoExiste() throws Exception {
        String token = loginComoAdmin();
        Long estudioId = crearEstudio(token, "Supergiant Games");

        // Body válido para que el error sea solo por el id inexistente
        mockMvc.perform(put("/api/v1/videojuegos/999999")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Hades",
                                  "precio": 24.99,
                                  "fechaLanzamiento": "2020-09-17",
                                  "estudioId": %d
                                }
                                """.formatted(estudioId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Videojuego no encontrado"))
                .andExpect(jsonPath("$.path").value("/api/v1/videojuegos/999999"));
    }

    @Test
    void actualizarVideojuego_DebeDevolver403_CuandoElUsuarioNoEsAdmin() throws Exception {
        String adminToken = loginComoAdmin();
        Long estudioId = crearEstudio(adminToken, "Supergiant Games");

        String respuesta = mockMvc.perform(post("/api/v1/videojuegos")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Hades",
                                  "precio": 24.99,
                                  "fechaLanzamiento": "2020-09-17",
                                  "estudioId": %d
                                }
                                """.formatted(estudioId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long videojuegoId = ((Number) JsonPath.read(respuesta, "$.id")).longValue();

        // Registra un usuario normal (rol USER); nombre único porque username es UNIQUE
        String username = "usuario-" + UUID.randomUUID();
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "usuario123"
                                }
                                """.formatted(username)))
                .andExpect(status().isCreated());

        String userRespuesta = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "usuario123"
                                }
                                """.formatted(username)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String userToken = JsonPath.read(userRespuesta, "$.accessToken");

        // Autenticado pero sin rol ADMIN → 403 (no 401)
        mockMvc.perform(put("/api/v1/videojuegos/" + videojuegoId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Hades modificado",
                                  "precio": 0.99,
                                  "fechaLanzamiento": "2020-09-17",
                                  "estudioId": %d
                                }
                                """.formatted(estudioId)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.path").value("/api/v1/videojuegos/" + videojuegoId));

        // El videojuego no se ha modificado
        mockMvc.perform(get("/api/v1/videojuegos/" + videojuegoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Hades"))
                .andExpect(jsonPath("$.precio").value(24.99));
    }
}
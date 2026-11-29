
package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.VideojuegoResponseDTO;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map; // Permite crear el mapa de plataformas con Map.of()

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VideojuegoController.class) // Prueba la capa web
@AutoConfigureMockMvc(addFilters = false) // Desactiva los filtros de Spring Security en este test
class VideojuegoControllerTest {

    @Autowired
    private MockMvc mockMvc; // Simula peticiones HTTP

    @MockitoBean
    private VideojuegoService videojuegoService; // Servicio simulado

    // TEST 1: GET - Listar videojuegos paginados (200)
    @Test
    void getAll_DebeDevolverVideojuegosPaginados() throws Exception {

        var dto = new VideojuegoResponseDTO(
                1L, "Hades", new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17), "Supergiant Games",
                Map.of() // Mapa vacío de plataformas
        );

        // Crea una página con un videojuego.
        Page<VideojuegoResponseDTO> pagina =
                new PageImpl<>(List.of(dto));

        // Simula la respuesta paginada del servicio.
        when(videojuegoService.findAllPaginated(any(), any()))
                .thenReturn(pagina);

        // Comprueba el código HTTP y el contenido de la página.
        mockMvc.perform(get("/api/v1/videojuegos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Hades"));
    }

    // TEST 2: GET - Buscar videojuego por ID (200)
    @Test
    void getById_DebeDevolver200() throws Exception {

        var dto = new VideojuegoResponseDTO(
                1L, "Hades", new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17), "Supergiant Games",
                Map.of() // Mapa vacío de plataformas
        );

        when(videojuegoService.findById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/videojuegos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Hades"));
    }

    // TEST 3: POST - Crear videojuego (201)
    @Test
    void create_DebeDevolver201() throws Exception {

        var dto = new VideojuegoResponseDTO(
                1L, "Hades", new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17), "Supergiant Games",
                Map.of() // Mapa vacío de plataformas
        );

        when(videojuegoService.create(any())).thenReturn(dto);

        String json = """
                {
                    "titulo": "Hades",
                    "precio": 24.99,
                    "fechaLanzamiento": "2020-09-17",
                    "estudioId": 1
                }
                """;

        mockMvc.perform(post("/api/v1/videojuegos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    // TEST 4: PUT - Actualizar videojuego (200)
    @Test
    void update_DebeDevolver200() throws Exception {

        var dto = new VideojuegoResponseDTO(
                1L, "Hades", new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17), "Supergiant Games",
                Map.of() // Mapa vacío de plataformas
        );

        when(videojuegoService.update(eq(1L), any()))
                .thenReturn(dto);

        String json = """
                {
                    "titulo": "Hades",
                    "precio": 24.99,
                    "fechaLanzamiento": "2020-09-17",
                    "estudioId": 1
                }
                """;

        mockMvc.perform(put("/api/v1/videojuegos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    // TEST 5: DELETE - Eliminar videojuego (204)
    @Test
    void delete_DebeDevolver204() throws Exception {

        mockMvc.perform(delete("/api/v1/videojuegos/1"))
                .andExpect(status().isNoContent());
    }

    // EJ1 · GET /baratos?max=10 debe responder 200 con la lista de videojuegos baratos.
    @Test
    void getBaratos_DebeDevolverVideojuegosBaratos() throws Exception {

        // Videojuego de ejemplo que devolverá el servicio simulado.
        var dto = new VideojuegoResponseDTO(
                1L, "Undertale", new BigDecimal("9.99"),
                LocalDate.of(2015, 9, 15), "Toby Fox",
                Map.of()
        );

        // El servicio simulado devuelve ese videojuego cuando el máximo es 10.
        when(videojuegoService.buscarBaratos(new BigDecimal("10")))
                .thenReturn(List.of(dto));

        // Llama al endpoint y comprueba estado 200, título y tamaño de la lista.
        mockMvc.perform(get("/api/v1/videojuegos/baratos?max=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Undertale"))
                .andExpect(jsonPath("$.length()").value(1));
    }

}


package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.VideojuegoResponseDTO;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VideojuegoController.class)
@AutoConfigureMockMvc(addFilters = false)
class VideojuegoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VideojuegoService videojuegoService;

    // TEST 1: GET - Fallo intencionado para comprobar GitHub Actions
    @Test
    void getAll_DebeDevolverListaDeVideojuegos() throws Exception {
        var dto = new VideojuegoResponseDTO(
                1L,
                "Hades",
                new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17),
                "Supergiant Games"
        );

        when(videojuegoService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/videojuegos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Otro título"));
    }

    // TEST 2: GET - Videojuego inexistente (404)
    @Test
    void getById_DebeDevolver404_CuandoNoExiste() throws Exception {
        when(videojuegoService.findById(999L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Videojuego no encontrado"
                ));

        mockMvc.perform(get("/api/v1/videojuegos/999"))
                .andExpect(status().isNotFound());
    }

    // TEST 3: POST - Crear videojuego (201)
    @Test
    void create_DebeDevolver201() throws Exception {
        var dto = new VideojuegoResponseDTO(
                1L,
                "Hades",
                new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17),
                "Supergiant Games"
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
                1L,
                "Hades",
                new BigDecimal("24.99"),
                LocalDate.of(2020, 9, 17),
                "Supergiant Games"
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
}



package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.EstudioResponseDTO;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Prueba únicamente la capa web del controlador de estudios.
@WebMvcTest(EstudioController.class)
@AutoConfigureMockMvc(addFilters = false)
class EstudioControllerTest {

    @Autowired
    private MockMvc mockMvc; // Simula peticiones HTTP

    @MockitoBean
    private EstudioService estudioService; // Servicio simulado con Mockito

    // TEST 1: GET /api/v1/estudios → HTTP 200
    @Test
    void getAll_DebeDevolverListaDeEstudios() throws Exception {

        var dto = new EstudioResponseDTO(
                1L,
                "Supergiant Games",
                "Estados Unidos"
        );

        when(estudioService.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/estudios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Supergiant Games"))
                .andExpect(jsonPath("$[0].pais").value("Estados Unidos"));
    }

    // TEST 2: GET de un estudio inexistente → HTTP 404
    @Test
    void getById_DebeDevolver404_CuandoNoExiste() throws Exception {

        when(estudioService.findById(999L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Estudio no encontrado"
                ));

        mockMvc.perform(get("/api/v1/estudios/999"))
                .andExpect(status().isNotFound());
    }

    // TEST 3: POST /api/v1/estudios → HTTP 201
    @Test
    void create_DebeDevolver201() throws Exception {

        var dto = new EstudioResponseDTO(
                1L,
                "Supergiant Games",
                "Estados Unidos"
        );

        when(estudioService.create(any())).thenReturn(dto);

        String json = """
                {
                    "nombre": "Supergiant Games",
                    "pais": "Estados Unidos"
                }
                """;

        mockMvc.perform(post("/api/v1/estudios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());
    }

    // TEST 4: PUT /api/v1/estudios/1 → HTTP 200
    @Test
    void update_DebeDevolver200() throws Exception {

        var dto = new EstudioResponseDTO(
                1L,
                "Supergiant Games",
                "Estados Unidos"
        );

        when(estudioService.update(eq(1L), any()))
                .thenReturn(dto);

        String json = """
                {
                    "nombre": "Supergiant Games",
                    "pais": "Estados Unidos"
                }
                """;

        mockMvc.perform(put("/api/v1/estudios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    // TEST 5: DELETE /api/v1/estudios/1 → HTTP 204
    @Test
    void delete_DebeDevolver204() throws Exception {

        mockMvc.perform(delete("/api/v1/estudios/1"))
                .andExpect(status().isNoContent());
    }
}


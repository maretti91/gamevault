package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.ResenaCreateDTO;
import com.maretti.gamevault.catalogo.dto.ResenaResponseDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// EJ9 · La ruta base lleva el {videojuegoId}; los dos endpoints cuelgan de ella (POST crea, GET lista).
@RestController
@RequestMapping("/api/v1/videojuegos/{videojuegoId}/resenas")
@Tag(name = "Reseñas") // Agrupa los endpoints de reseñas en Swagger
public class ResenaController {

    private final ResenaService resenaService;

    // Inyecta el servicio de reseñas.
    public ResenaController(ResenaService resenaService) {
        this.resenaService = resenaService;
    }

    // EJ9 · POST /api/v1/videojuegos/{videojuegoId}/resenas → crea una reseña (201). Exige estar autenticado.
    @Operation(summary = "Crear una reseña para un videojuego")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reseña creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Texto o puntuación no válidos"),
            @ApiResponse(responseCode = "404", description = "Videojuego no encontrado")
    })
    @PostMapping
    public ResponseEntity<ResenaResponseDTO> crear(
            @PathVariable Long videojuegoId,
            @Valid @RequestBody ResenaCreateDTO dto
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resenaService.crear(videojuegoId, dto));
    }

    // EJ9 · GET /api/v1/videojuegos/{videojuegoId}/resenas → reseñas de ese videojuego, ordenadas por id. Público.
    @Operation(summary = "Listar las reseñas de un videojuego")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reseñas del videojuego (lista vacía si no tiene ninguna)"),
            @ApiResponse(responseCode = "404", description = "Videojuego no encontrado")
    })
    @GetMapping
    public ResponseEntity<List<ResenaResponseDTO>> listar(
            @PathVariable Long videojuegoId
    ) {
        return ResponseEntity.ok(resenaService.listar(videojuegoId));
    }
}

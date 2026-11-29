package com.maretti.gamevault.catalogo.dto;

// EJ3 · DTO de respuesta con el número de videojuegos de un estudio: {"estudioId":5,"numeroVideojuegos":6}
public record EstudioConteoDTO(
        Long estudioId, // Identificador del estudio
        long numeroVideojuegos // Cuántos videojuegos tiene
) {
}

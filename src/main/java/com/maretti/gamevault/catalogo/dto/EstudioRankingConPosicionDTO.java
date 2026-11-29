
package com.maretti.gamevault.catalogo.dto;

// DTO que representa un estudio con su posición en el ranking
public record EstudioRankingConPosicionDTO(

        String nombreEstudio,    // Nombre del estudio
        int numeroDeVideojuegos, // Cantidad de videojuegos publicados
        int posicion             // Posición numérica: 1, 2, 3...

) {
}

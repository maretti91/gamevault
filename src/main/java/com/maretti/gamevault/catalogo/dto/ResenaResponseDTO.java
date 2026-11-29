package com.maretti.gamevault.catalogo.dto;

// EJ9 · Lo que se devuelve: {"id":1,"texto":"Muy bueno","puntuacion":5,"videojuego":"Hades"}
// "videojuego" es el TÍTULO del videojuego (un String), no el objeto entero.
public record ResenaResponseDTO(
        Long id,
        String texto,
        Integer puntuacion,
        String videojuego
) {
}

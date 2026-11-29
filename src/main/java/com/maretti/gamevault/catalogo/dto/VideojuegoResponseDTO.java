
package com.maretti.gamevault.catalogo.dto;

import java.math.BigDecimal; // Permite trabajar con precios decimales
import java.time.LocalDate;  // Representa fechas sin hora
import java.util.Map;        // Permite almacenar claves y valores

// DTO que devuelve los datos de un videojuego en las respuestas de la API
public record VideojuegoResponseDTO(

        Long id, // Identificador del videojuego
        String titulo, // Título del videojuego
        BigDecimal precio, // Precio del videojuego
        LocalDate fechaLanzamiento, // Fecha de lanzamiento
        String nombreEstudio, // Nombre del estudio desarrollador
        Map<String, Object> detallesPlataforma // Información JSON de las plataformas

) {
}



package com.maretti.gamevault.catalogo.dto;

import java.math.BigDecimal; // Precios decimales
import java.time.LocalDate;  // Fechas de lanzamiento

public record VideojuegoResponseDTO(
        Long id,                  // Identificador del videojuego
        String titulo,            // Título del videojuego
        BigDecimal precio,        // Precio del videojuego
        LocalDate fechaLanzamiento, // Fecha de lanzamiento
        String nombreEstudio      // Nombre del estudio desarrollador
) {
}

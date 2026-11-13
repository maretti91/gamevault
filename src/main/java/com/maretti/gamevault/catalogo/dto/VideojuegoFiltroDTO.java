
package com.maretti.gamevault.catalogo.dto;

import java.math.BigDecimal; // Permite representar precios decimales

public record VideojuegoFiltroDTO(
        String titulo,       // Filtro por título
        BigDecimal precioMin, // Precio mínimo
        BigDecimal precioMax, // Precio máximo
        Long estudioId       // Filtro por estudio
) {
}

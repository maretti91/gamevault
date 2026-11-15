
package com.maretti.gamevault.catalogo.dto;

import java.math.BigDecimal; // Permite trabajar con precios decimales

// DTO que recibe los filtros de búsqueda de videojuegos
public record VideojuegoFiltroDTO(

        String titulo, // Filtra por título
        BigDecimal precioMin, // Precio mínimo
        BigDecimal precioMax, // Precio máximo
        Long estudioId, // Filtra por estudio
        String plataforma, // Filtra por plataforma dentro del JSONB
        String idAppSwitch // NUEVO: filtra por el identificador de Switch

) {
}

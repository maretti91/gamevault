
package com.maretti.gamevault.catalogo.dto;

import org.springframework.format.annotation.DateTimeFormat; // Permite leer fechas escritas en la URL

import java.math.BigDecimal; // Permite trabajar con precios decimales
import java.time.LocalDate; // Fecha sin hora

// DTO que recibe los filtros de búsqueda de videojuegos
public record VideojuegoFiltroDTO(

        String titulo, // Filtra por título
        BigDecimal precioMin, // Precio mínimo
        BigDecimal precioMax, // Precio máximo
        Long estudioId, // Filtra por estudio
        String plataforma, // Filtra por plataforma dentro del JSONB
        String idAppSwitch, // Filtra por el identificador de Switch
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) // Acepta la fecha en la URL con formato 2020-01-01
        LocalDate fechaDesde // EJ4 · Filtra los videojuegos lanzados desde esta fecha

) {
}

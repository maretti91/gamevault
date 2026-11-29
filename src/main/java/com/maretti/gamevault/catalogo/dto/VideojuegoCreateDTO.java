

package com.maretti.gamevault.catalogo.dto;

import java.math.BigDecimal; // Permite trabajar con precios decimales
import java.time.LocalDate;  // Representa fechas sin hora
import java.util.Map;        // Permite almacenar claves y valores

// Anotaciones para validar los datos recibidos
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// DTO que recibe los datos para crear o actualizar videojuegos
public record VideojuegoCreateDTO(

        @NotBlank(message = "El título es obligatorio") // No permite títulos vacíos
        @Size(max = 150, message = "El título no puede superar los 150 caracteres") // Longitud máxima
        String titulo,

        @NotNull(message = "El precio es obligatorio") // El precio debe existir
        @PositiveOrZero(message = "El precio no puede ser negativo") // Permite cero o más
        BigDecimal precio,

        @NotNull(message = "La fecha de lanzamiento es obligatoria") // Fecha requerida
        @PastOrPresent(message = "La fecha de lanzamiento no puede ser futura") // Impide fechas futuras
        LocalDate fechaLanzamiento,

        @NotNull(message = "El identificador del estudio es obligatorio") // ID requerido
        @Positive(message = "El identificador del estudio debe ser mayor que cero") // ID positivo
        Long estudioId,

        Map<String, Object> detallesPlataforma // Información de las plataformas, campo opcional

) {
}


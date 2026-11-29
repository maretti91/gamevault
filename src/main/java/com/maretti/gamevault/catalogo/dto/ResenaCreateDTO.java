package com.maretti.gamevault.catalogo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// EJ9 · Lo que se recibe en el POST de reseñas: {"texto":"Muy bueno","puntuacion":5}
public record ResenaCreateDTO(

        @NotBlank(message = "El texto de la reseña es obligatorio")
        @Size(min = 5, max = 300, message = "El texto debe tener entre 5 y 300 caracteres")
        String texto,

        @NotNull(message = "La puntuación es obligatoria")
        @Min(value = 1, message = "La puntuación mínima es 1")
        @Max(value = 5, message = "La puntuación máxima es 5")
        Integer puntuacion

) {
}


package com.maretti.gamevault.catalogo.dto;

import jakarta.validation.constraints.NotBlank; // Valida campos de texto obligatorios
import jakarta.validation.constraints.Size; // Limita la longitud de un texto

// DTO que recibe los datos para crear o actualizar estudios
public record EstudioCreateDTO(

        @NotBlank(message = "El nombre del estudio es obligatorio") // No permite nombres vacíos
        String nombre,

        @NotBlank(message = "El país del estudio es obligatorio") // No permite países vacíos
        @Size(min = 3, max = 40, message = "El país debe tener entre 3 y 40 caracteres") // EJ7 · Entre 3 y 40 caracteres
        String pais

) {
}

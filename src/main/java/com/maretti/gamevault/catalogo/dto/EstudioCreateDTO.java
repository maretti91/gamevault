
package com.maretti.gamevault.catalogo.dto;

import jakarta.validation.constraints.NotBlank; // Valida campos de texto obligatorios

// DTO que recibe los datos para crear o actualizar estudios
public record EstudioCreateDTO(

        @NotBlank(message = "El nombre del estudio es obligatorio") // No permite nombres vacíos
        String nombre,

        @NotBlank(message = "El país del estudio es obligatorio") // No permite países vacíos
        String pais

) {
}

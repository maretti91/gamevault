package com.maretti.gamevault.seguridad;

import jakarta.validation.constraints.NotBlank; // Valida que el texto no esté vacío

// DTO que recibe los datos de registro de un usuario
public record RegisterRequestDTO(

        @NotBlank(message = "El nombre de usuario no puede estar vacío") // Nombre obligatorio
        String username,

        @NotBlank(message = "La contraseña no puede estar vacía") // Contraseña obligatoria
        String password

) {
}

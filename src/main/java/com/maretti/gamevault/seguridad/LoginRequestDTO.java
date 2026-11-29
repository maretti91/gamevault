
package com.maretti.gamevault.seguridad;

import jakarta.validation.constraints.NotBlank; // Valida que el texto no esté vacío

// DTO que recibe las credenciales del usuario para iniciar sesión
public record LoginRequestDTO(

        @NotBlank(message = "El nombre de usuario no puede estar vacío") // Usuario obligatorio
        String username,

        @NotBlank(message = "La contraseña no puede estar vacía") // Contraseña obligatoria
        String password

) {
}

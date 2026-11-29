package com.maretti.gamevault.seguridad;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// EJ13 · Lo que se recibe en POST /api/v1/auth/cambiar-password
public record CambiarPasswordRequestDTO(

        @NotBlank(message = "La contraseña actual no puede estar vacía")
        String passwordActual,

        @NotBlank(message = "La contraseña nueva no puede estar vacía")
        @Size(min = 8, message = "La contraseña nueva debe tener al menos 8 caracteres")
        String passwordNueva

) {
}

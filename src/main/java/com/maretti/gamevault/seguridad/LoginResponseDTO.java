
package com.maretti.gamevault.seguridad;

// DTO que devuelve el token JWT después de un login correcto
public record LoginResponseDTO(

        String accessToken, // Token JWT firmado
        String tokenType, // Tipo de autenticación: Bearer
        long expiresInSeconds // Duración del token en segundos

) {
}

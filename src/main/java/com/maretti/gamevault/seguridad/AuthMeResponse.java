package com.maretti.gamevault.seguridad;

import java.util.List; // Permite devolver varios roles

// DTO que devuelve la identidad del usuario autenticado
public record AuthMeResponse(
        String username, // Nombre del usuario
        List<String> roles // Roles del usuario
) {
}

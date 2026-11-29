package com.maretti.gamevault.exception;

import java.util.List; // Lista de mensajes por campo
import java.util.Map;  // Relaciona campos con sus errores

// Estructura común de las respuestas de error de la API
public record ErrorResponse(
        String timestamp,                 // Fecha y hora del error
        int status,                       // Código HTTP: 400, 404, 500...
        String error,                     // Tipo de error
        String message,                   // Descripción del problema
        String path,                      // Ruta donde ocurrió el error
        Map<String, List<String>> fields  // Errores de validación por campo
) {

    // Constructor para errores sin detalles de validación.
    public ErrorResponse(
            String timestamp,
            int status,
            String error,
            String message,
            String path
    ) {
        this(timestamp, status, error, message, path, Map.of()); // Sin errores de campos
    }
}

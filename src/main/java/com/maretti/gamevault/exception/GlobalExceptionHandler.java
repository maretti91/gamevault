
package com.maretti.gamevault.exception;

import jakarta.servlet.http.HttpServletRequest; // Obtiene la ruta de la petición

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime; // Fecha y hora del error
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.core.AuthenticationException; // Excepciones de autenticación

@RestControllerAdvice // Gestiona las excepciones de todos los controllers
public class GlobalExceptionHandler {

    // HANDLER 1: Errores de validación de los DTOs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        // Agrupa los mensajes de validación por campo.
        Map<String, List<String>> fields = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.groupingBy(
                        FieldError::getField,
                        Collectors.mapping(
                                FieldError::getDefaultMessage,
                                Collectors.toList()
                        )
                ));

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(), // Fecha del error
                HttpStatus.BAD_REQUEST.value(), // HTTP 400
                "Error de validación",
                "La petición contiene campos inválidos",
                request.getRequestURI(),
                fields
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // HANDLER 2: Recursos inexistentes y errores HTTP explícitos
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(
            ResponseStatusException ex,
            HttpServletRequest request) {

        int statusCode = ex.getStatusCode().value(); // Código HTTP original

        HttpStatus status = HttpStatus.resolve(statusCode);

        String error = status != null
                ? status.getReasonPhrase()
                : "Error";

        String message = ex.getReason() != null
                ? ex.getReason()
                : error;

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                statusCode,
                error,
                message,
                request.getRequestURI()
        );

        return ResponseEntity.status(ex.getStatusCode()).body(response);
    }

    // HANDLER 3: Propiedades de consulta inexistentes
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlePropertyReferenceException(
            PropertyReferenceException ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                400, // HTTP 400
                "Parámetro inválido",
                "Uno de los parámetros de la consulta no es válido",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // HANDLER 4: Restricciones de integridad de la base de datos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                409, // HTTP 409
                "Conflicto de datos",
                "La operación viola una restricción de la base de datos (una referencia que no existe, un registro del que aún dependen otros, un valor duplicado, etc.)",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    // HANDLER 5: Cualquier otra excepción no prevista
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                500, // HTTP 500
                "Error interno",
                "Ha ocurrido un error inesperado",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }


    // Gestiona los errores de autenticación producidos durante el login
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {

        // Crea un error con el formato habitual de GameVault
        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(), // Fecha y hora del error
                401, // Código HTTP
                "No autenticado", // Tipo de error
                "Usuario o contraseña incorrectos", // Mensaje personalizado
                request.getRequestURI() // Ruta donde se produjo el error
        );

        // Devuelve HTTP 401 con el cuerpo JSON
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

}

package com.maretti.gamevault.exception;

import jakarta.servlet.http.HttpServletRequest; // Obtiene la ruta de la petición

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException; // Excepciones de autenticación
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime; // Fecha y hora del error
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    // HANDLER 6: Errores de autenticación producidos durante el login
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(), // Fecha y hora del error
                401, // Código HTTP
                "No autenticado", // Tipo de error
                "Usuario o contraseña incorrectos", // Mensaje personalizado
                request.getRequestURI() // Ruta donde se produjo el error
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    // HANDLER 7: Ruta sin controller asociado (antes caía en el genérico como 500)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(
            NoResourceFoundException ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                404, // HTTP 404
                "No encontrado",
                "La ruta solicitada no existe",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // HANDLER 8: Parámetro con tipo incorrecto, p. ej. texto donde se espera un id numérico
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                400, // HTTP 400
                "Parámetro inválido",
                "El valor '" + ex.getValue() + "' no es válido para el parámetro '" + ex.getName() + "'",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // HANDLER 9: Cuerpo de la petición que no es un JSON válido (sin él caería en el genérico como 500)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                400, // HTTP 400
                "Petición inválida",
                "El cuerpo de la petición no es un JSON válido",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    // HANDLER 10: Verbo HTTP no permitido en la ruta (sin él caería en el genérico como 500)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now().toString(),
                405, // HTTP 405
                "Método no permitido",
                "El método HTTP no está permitido en esta ruta",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }
}

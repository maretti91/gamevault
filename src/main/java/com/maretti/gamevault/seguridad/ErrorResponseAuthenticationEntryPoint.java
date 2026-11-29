
package com.maretti.gamevault.seguridad;

import com.maretti.gamevault.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.LocalDateTime;

@Component // Registra esta clase como componente de Spring
@RequiredArgsConstructor // Genera el constructor para inyectar JsonMapper
public class ErrorResponseAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final JsonMapper jsonMapper; // Convierte objetos Java a JSON

    // Responde con un ErrorResponse JSON y código 401 cuando no hay token válido.
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {

        // Crea un error con el mismo formato que GlobalExceptionHandler
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now().toString(),
                HttpStatus.UNAUTHORIZED.value(),
                "No autenticado",
                "Se requieren credenciales válidas para acceder a este recurso",
                request.getRequestURI()
        );

        response.setStatus(HttpStatus.UNAUTHORIZED.value()); // HTTP 401
        response.setContentType(MediaType.APPLICATION_JSON_VALUE); // Respuesta JSON
        response.setCharacterEncoding("UTF-8"); // Codificación de caracteres

        // Convierte ErrorResponse a JSON y lo envía al cliente
        response.getWriter().write(jsonMapper.writeValueAsString(error));
    }
}

package com.maretti.gamevault.seguridad;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration // Clase de configuración de Spring Security
public class SecurityConfig {

    @Value("${gamevault.jwt.secret}") // Lee el secreto JWT desde la configuración local
    private String jwtSecret;

    @Bean // Codifica las contraseñas utilizando BCrypt por defecto
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean // Genera y firma tokens JWT
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSecret.getBytes(StandardCharsets.UTF_8))
        );
    }

    @Bean // Verifica los tokens JWT recibidos
    public JwtDecoder jwtDecoder() {

        // Prepara la clave secreta para HS256
        SecretKeySpec secretKey = new SecretKeySpec(
                jwtSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        // Configura el decodificador con el algoritmo HS256
        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean // Permite validar las credenciales del usuario contra PostgreSQL
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean // Configura las rutas y la autenticación JWT
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationEntryPoint authenticationEntryPoint,
            AccessDeniedHandler accessDeniedHandler) throws Exception {

        return http
                // No utiliza sesiones HTTP para mantener la autenticación
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Política cerrada por defecto: gana la primera regla que encaje
                .authorizeHttpRequests(auth -> auth

                        // Autenticación
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/me").authenticated()

                        // VideojuegoController
                        .requestMatchers(HttpMethod.GET, "/api/v1/videojuegos/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/videojuegos/descuento/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/videojuegos").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/videojuegos/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/videojuegos/*").hasRole("ADMIN")

                        // EstudioController
                        .requestMatchers(HttpMethod.GET, "/api/v1/estudios/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/estudios/*/ajustar-precio").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/estudios").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/estudios/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/estudios/*").hasRole("ADMIN")

                        // Monitorización: pública para healthchecks sin token (solo health, no /actuator/**)
                        .requestMatchers(HttpMethod.GET, "/actuator/health").permitAll()

                        // Página de error interna de Spring Boot y documentación
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/documentacion").permitAll()

                        // Cualquier ruta no listada se rechaza
                        .anyRequest().denyAll()
                )

                // Respuestas con formato ErrorResponse: 401 (sin token o inválido) y 403 (sin permisos)
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .csrf(AbstractHttpConfigurer::disable) // Desactiva CSRF en esta práctica

                // Activa la autenticación mediante JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())
                        )
                )

                .httpBasic(AbstractHttpConfigurer::disable) // Desactiva HTTP Basic
                .build();
    }

    @Bean // Convierte los roles del JWT en autoridades de Spring Security
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        // Lee los roles desde el claim "roles" del JWT
        authoritiesConverter.setAuthoritiesClaimName("roles");

        // Añade el prefijo ROLE_ que utiliza Spring Security
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        // Asigna el conversor de autoridades
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return authenticationConverter;
    }
}
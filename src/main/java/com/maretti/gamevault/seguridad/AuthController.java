package com.maretti.gamevault.seguridad;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.List;

@RestController // Controlador REST de autenticación
@RequestMapping("/api/v1/auth") // Ruta base del controlador
@RequiredArgsConstructor // Inyecta las dependencias
public class AuthController {

    private final UsuarioRepository usuarioRepository; // Acceso a PostgreSQL
    private final PasswordEncoder passwordEncoder; // Codifica las contraseñas
    private final AuthenticationManager authenticationManager; // Valida las credenciales
    private final JwtService jwtService; // Genera los tokens JWT

    // POST: registra un usuario nuevo con la contraseña cifrada (409 si el nombre ya existe).
    @Operation(summary = "Registrar un nuevo usuario") // Documentación Swagger
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
            @ApiResponse(responseCode = "409", description = "Ya existe un usuario con ese nombre")
    })
    @PostMapping("/register") // POST /api/v1/auth/register
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequestDTO dto) {

        Usuario usuario = new Usuario(); // Crea un nuevo usuario
        usuario.setUsername(dto.username()); // Establece el nombre
        usuario.setPassword(passwordEncoder.encode(dto.password())); // Guarda el hash BCrypt
        usuario.setRol(RolUsuario.USER); // Asigna siempre el rol USER

        usuarioRepository.save(usuario); // Guarda el usuario en PostgreSQL

        return ResponseEntity.status(HttpStatus.CREATED).build(); // Devuelve HTTP 201
    }


    // Autentica al usuario y devuelve un token JWT
    @Operation(summary = "Autenticarse y obtener un token JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login correcto, token generado"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
            @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {

        // Comprueba el usuario y la contraseña utilizando Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.username(),
                        dto.password()
                )
        );

        // Genera un JWT para el usuario autenticado
        String token = jwtService.generarToken(authentication);

        // Devuelve el token, su tipo y su duración en segundos
        return ResponseEntity.ok(
                new LoginResponseDTO(
                        token,
                        "Bearer",
                        jwtService.getExpiresInSeconds()
                )
        );
    }


    // Devuelve la identidad del usuario autenticado mediante JWT
    @Operation(summary = "Consultar la identidad del usuario autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Identidad obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado (token ausente o inválido)")
    })
    @GetMapping("/me")
    public ResponseEntity<AuthMeResponse> me() {

        // Obtiene la autenticación del contexto de Spring Security
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Extrae los roles y elimina el prefijo ROLE_
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.replace("ROLE_", ""))
                .toList();

        // Devuelve el nombre del usuario y sus roles
        return ResponseEntity.ok(
                new AuthMeResponse(authentication.getName(), roles)
        );
    }

    // EJ13 · Cambia la contraseña del usuario que ha enviado el token.
    @Operation(summary = "Cambiar la contraseña del usuario autenticado")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contraseña cambiada correctamente"),
            @ApiResponse(responseCode = "400", description = "Contraseña actual incorrecta o contraseña nueva no válida"),
            @ApiResponse(responseCode = "401", description = "No autenticado (token ausente o inválido)")
    })
    @PostMapping("/cambiar-password") // POST /api/v1/auth/cambiar-password
    public ResponseEntity<Void> cambiarPassword(@Valid @RequestBody CambiarPasswordRequestDTO dto) {

        // 1. Quién llama: el nombre de usuario sale del token.
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // 2. Su usuario en la base de datos.
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        // 3. Comprueba la contraseña actual con matches (la guardada está cifrada, no vale equals).
        if (!passwordEncoder.matches(dto.passwordActual(), usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La contraseña actual no es correcta");
        }

        // 4. Guarda la nueva contraseña cifrada con BCrypt.
        usuario.setPassword(passwordEncoder.encode(dto.passwordNueva()));
        usuarioRepository.save(usuario);

        // 5. Responde 204 sin cuerpo.
        return ResponseEntity.noContent().build();
    }

}

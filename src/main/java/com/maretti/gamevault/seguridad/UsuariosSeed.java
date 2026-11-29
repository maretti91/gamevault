
package com.maretti.gamevault.seguridad;

import lombok.RequiredArgsConstructor; // Genera el constructor de las dependencias
import org.springframework.beans.factory.annotation.Value; // Lee propiedades de configuración
import org.springframework.boot.ApplicationArguments; // Argumentos de arranque
import org.springframework.boot.ApplicationRunner; // Ejecuta código al iniciar Spring Boot
import org.springframework.security.crypto.password.PasswordEncoder; // Codifica contraseñas
import org.springframework.stereotype.Component; // Registra la clase como componente

@Component // Spring ejecutará este componente al arrancar
@RequiredArgsConstructor // Inyecta las dependencias mediante constructor
public class UsuariosSeed implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository; // Acceso a los usuarios de PostgreSQL
    private final PasswordEncoder passwordEncoder; // Codificador BCrypt

    @Value("${gamevault.admin.password}") // Lee la contraseña del archivo local
    private String adminPassword;

    // Se ejecuta al arrancar la aplicación y crea los datos iniciales si todavía no existen.
    @Override
    public void run(ApplicationArguments args) {

        // Crea el administrador únicamente si todavía no existe
        if (usuarioRepository.findByUsername("admin").isEmpty()) {

            Usuario a = new Usuario(); // Crea el usuario administrador
            a.setUsername("admin"); // Establece su nombre
            a.setPassword(passwordEncoder.encode(adminPassword)); // Guarda el hash BCrypt
            a.setRol(RolUsuario.ADMIN); // Asigna el rol ADMIN

            usuarioRepository.save(a); // Persiste el administrador en PostgreSQL
        }

        // EJ11 · Crea el moderador únicamente si todavía no existe
        if (usuarioRepository.findByUsername("moderador").isEmpty()) {

            Usuario m = new Usuario(); // Crea el usuario moderador
            m.setUsername("moderador"); // Establece su nombre
            m.setPassword(passwordEncoder.encode("mod12345")); // Guarda el hash BCrypt (nunca en texto plano)
            m.setRol(RolUsuario.MODERADOR); // Asigna el rol MODERADOR

            usuarioRepository.save(m); // Persiste el moderador en PostgreSQL
        }
    }
}

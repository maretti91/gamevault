
package com.maretti.gamevault.seguridad;

import lombok.RequiredArgsConstructor; // Genera el constructor de las dependencias
import org.springframework.security.core.userdetails.*; // Clases de autenticación
import org.springframework.stereotype.Service; // Registra el servicio en Spring

@Service // Spring utilizará este servicio para buscar usuarios
@RequiredArgsConstructor // Inyecta el repositorio mediante constructor
public class BdUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository; // Acceso a los usuarios de PostgreSQL

    // Carga el usuario de PostgreSQL por su nombre para que Spring Security valide el login.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Busca el usuario en PostgreSQL o lanza una excepción si no existe
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        return User.withUsername(usuario.getUsername()) // Nombre del usuario
                .password(usuario.getPassword()) // Hash BCrypt almacenado
                .roles(usuario.getRol().name()) // Rol ADMIN o USER
                .disabled(!usuario.isActivo()) // Deshabilita usuarios inactivos
                .build();
    }
}

package com.maretti.gamevault.seguridad;

import org.springframework.data.jpa.repository.JpaRepository; // Operaciones CRUD de JPA
import java.util.Optional; // Permite representar un resultado que puede no existir

// Repositorio para acceder a los usuarios almacenados en PostgreSQL
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username); // Busca un usuario por su nombre
}

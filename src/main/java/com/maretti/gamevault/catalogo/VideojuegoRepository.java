
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VideojuegoRepository extends
        JpaRepository<Videojuego, Long>,        // Operaciones CRUD y paginación
        JpaSpecificationExecutor<Videojuego> { // Consultas con filtros dinámicos
}

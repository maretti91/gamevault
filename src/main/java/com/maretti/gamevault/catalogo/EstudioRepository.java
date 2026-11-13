
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository; // Operaciones JPA

public interface EstudioRepository extends JpaRepository<Estudio, Long> {
    // Spring Data JPA proporciona los métodos CRUD automáticamente.
}


package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResenaRepository extends JpaRepository<Resena, Long> {

    // EJ9 · Método derivado: reseñas de un videojuego (por su id), ordenadas por id.
    List<Resena> findByVideojuegoIdOrderById(Long videojuegoId);
}

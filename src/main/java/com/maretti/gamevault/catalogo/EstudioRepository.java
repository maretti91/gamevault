
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List; // Permite devolver varios resultados

public interface EstudioRepository extends JpaRepository<Estudio, Long> {

    // Ranking JPQL: ordena por cantidad y desempata por nombre.
    @Query("SELECT e FROM Estudio e JOIN e.videojuegos v GROUP BY e ORDER BY COUNT(v) DESC, e.nombre ASC")
    List<Estudio> rankingPorNumeroDeVideojuegos();

    // Ranking SQL nativo: calcula también la posición de cada estudio.
    @Query(value = """
            SELECT
                e.nombre,
                COUNT(v.id) AS numero_videojuegos,
                ROW_NUMBER() OVER (
                    ORDER BY COUNT(v.id) DESC, e.nombre ASC
                ) AS posicion
            FROM estudio e
            JOIN videojuego v ON v.estudio_id = e.id
            GROUP BY e.id, e.nombre
            ORDER BY numero_videojuegos DESC, e.nombre ASC
            """, nativeQuery = true)
    List<Object[]> rankingConPosicion(); // Devuelve nombre, cantidad y posición
}


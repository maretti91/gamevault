
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List; // Permite devolver varios resultados

// Repositorio de estudios: CRUD heredado y consultas de ranking.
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

    // EJ2 · Busca los estudios de un país, ordenados por nombre (JPQL).
    @Query("SELECT e FROM Estudio e WHERE e.pais = :pais ORDER BY e.nombre ASC")
    List<Estudio> buscarPorPais(@Param("pais") String pais); // :pais se rellena con este parámetro

    // EJ10 · Consulta derivada: indica si ya existe un estudio con ese nombre.
    boolean existsByNombre(String nombre);

}

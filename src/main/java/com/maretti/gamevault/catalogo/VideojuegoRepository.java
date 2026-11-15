
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List; // Permite devolver varios videojuegos

public interface VideojuegoRepository extends
        JpaRepository<Videojuego, Long>,        // Operaciones CRUD y paginación
        JpaSpecificationExecutor<Videojuego> { // Filtros dinámicos de la actividad 1.5

    // Busca videojuegos por el nombre exacto de su estudio.
    @Query("SELECT v FROM Videojuego v WHERE v.estudio.nombre = :nombreEstudio")
    List<Videojuego> buscarPorNombreDeEstudio(
            @Param("nombreEstudio") String nombreEstudio // Vincula el parámetro JPQL
    );


    // Aplica un descuento del 10 % a los videojuegos de un estudio.
    @Modifying // Indica que la consulta modifica datos
    @Query("""
            UPDATE Videojuego v
            SET v.precio = v.precio * 0.90
            WHERE v.estudio.id = :estudioId
            """)
    int aplicarDescuento(
            @Param("estudioId") Long estudioId // ID del estudio afectado
    );


    // Busca videojuegos que contienen una plataforma en su columna JSONB
    @Query(
            value = "SELECT * FROM videojuego WHERE jsonb_exists(detalles_plataforma, :plataforma)",
            nativeQuery = true // Ejecuta SQL nativo de PostgreSQL
    )
    List<Videojuego> buscarPorPlataformaNativo(@Param("plataforma") String plataforma);




    // Busca videojuegos por el identificador de aplicación de Nintendo Switch
    @Query(
            value = "SELECT * FROM videojuego WHERE detalles_plataforma -> 'switch' ->> 'idApp' = :idApp",
            nativeQuery = true // Ejecuta SQL nativo de PostgreSQL
    )
    List<Videojuego> buscarPorIdAppSwitchNativo(@Param("idApp") String idApp);

}


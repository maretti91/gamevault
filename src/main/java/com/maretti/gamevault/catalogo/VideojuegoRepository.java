
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal; // Permite recibir precios decimales
import java.util.List; // Permite devolver varios videojuegos

// Repositorio de videojuegos: CRUD, filtros dinámicos y consultas personalizadas.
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




    // Consulta derivada del nombre del método: videojuegos de un estudio, del más caro al más barato.
    List<Videojuego> findByEstudioIdOrderByPrecioDesc(Long estudioId);

    // Consulta derivada: videojuegos cuyo título contiene el texto, sin distinguir mayúsculas.
    List<Videojuego> findByTituloContainingIgnoreCase(String titulo);

    // Consulta derivada: los cinco videojuegos con la fecha de lanzamiento más reciente.
    List<Videojuego> findTop5ByOrderByFechaLanzamientoDesc();

    // Busca videojuegos por el identificador de aplicación de Nintendo Switch
    @Query(
            value = "SELECT * FROM videojuego WHERE detalles_plataforma -> 'switch' ->> 'idApp' = :idApp",
            nativeQuery = true // Ejecuta SQL nativo de PostgreSQL
    )
    List<Videojuego> buscarPorIdAppSwitchNativo(@Param("idApp") String idApp);

    // EJ1 · Consulta derivada: videojuegos con precio menor o igual que el máximo, del más barato al más caro.
    List<Videojuego> findByPrecioLessThanEqualOrderByPrecio(BigDecimal max);

    // EJ3 · Consulta derivada: cuenta cuántos videojuegos tiene un estudio (devuelve un número, no una lista).
    long countByEstudioId(Long estudioId);

    // EJ5 · Busca videojuegos por el identificador de aplicación de Steam (SQL nativo sobre el JSONB).
    // ->> devuelve texto, por eso el parámetro es String.
    @Query(
            value = "SELECT * FROM videojuego WHERE detalles_plataforma -> 'steam' ->> 'idApp' = :idApp",
            nativeQuery = true // Ejecuta SQL nativo de PostgreSQL
    )
    List<Videojuego> buscarPorIdAppSteamNativo(@Param("idApp") String idApp);

    // EJ6 · Sube un 10 % el precio de todos los videojuegos de un estudio. Devuelve cuántos se modificaron.
    @Modifying // Indica que la consulta modifica datos
    @Query("""
            UPDATE Videojuego v
            SET v.precio = v.precio * 1.10
            WHERE v.estudio.id = :estudioId
            """)
    int aplicarAumento(
            @Param("estudioId") Long estudioId // ID del estudio afectado
    );

    // EJ8 · Consulta derivada: indica si ya existe un videojuego con ese título, sin distinguir mayúsculas.
    boolean existsByTituloIgnoreCase(String titulo);

}

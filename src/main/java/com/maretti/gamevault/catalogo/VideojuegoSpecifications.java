
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;
import java.time.LocalDate; // Permite filtrar por fechas

public final class VideojuegoSpecifications {

    // Impide crear objetos de esta clase.
    private VideojuegoSpecifications() {
    }

    // Filtra videojuegos por título.
    public static Specification<Videojuego> tituloContiene(String titulo) {

        if (titulo == null || titulo.isBlank()) {
            return Specification.unrestricted(); // No aplica filtro
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("titulo")), // Ignora mayúsculas
                        "%" + titulo.toLowerCase() + "%" // Coincidencia parcial
                );
    }

    // Filtra videojuegos por precio mínimo.
    public static Specification<Videojuego> precioMayorOIgualA(
            BigDecimal precioMin
    ) {

        if (precioMin == null) {
            return Specification.unrestricted(); // No aplica filtro
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("precio"),
                        precioMin // Precio igual o superior al mínimo
                );
    }

    // Filtra videojuegos por precio máximo.
    public static Specification<Videojuego> precioMenorOIgualA(
            BigDecimal precioMax
    ) {

        if (precioMax == null) {
            return Specification.unrestricted(); // No aplica filtro
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("precio"),
                        precioMax // Precio igual o inferior al máximo
                );
    }

    // Filtra videojuegos por estudio.
    public static Specification<Videojuego> perteneceAlEstudio(
            Long estudioId
    ) {

        if (estudioId == null) {
            return Specification.unrestricted(); // No aplica filtro
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("estudio").get("id"), // ID del estudio asociado
                        estudioId
                );
    }


    // Filtra videojuegos que contienen una plataforma en su JSONB
    public static Specification<Videojuego> disponibleEnPlataforma(String plataforma) {

        // Si no se indica plataforma, no aplica ningún filtro
        if (plataforma == null || plataforma.isBlank()) {
            return Specification.unrestricted();
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isTrue(
                        criteriaBuilder.function(
                                "jsonb_exists", // Función nativa de PostgreSQL
                                Boolean.class, // La función devuelve true o false
                                root.get("detallesPlataforma"), // Campo JSONB de Videojuego
                                criteriaBuilder.literal(plataforma.toLowerCase()) // Plataforma buscada
                        )
                );
    }



    // Filtra videojuegos cuyo idApp de Switch coincide con el indicado
    public static Specification<Videojuego> conIdAppSwitch(String idApp) {

        // Si no se proporciona un identificador, no aplica el filtro
        if (idApp == null || idApp.isBlank()) {
            return Specification.unrestricted();
        }

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        criteriaBuilder.function(
                                "jsonb_extract_path_text", // Extrae un valor del JSONB
                                String.class, // Devuelve el valor como texto
                                root.get("detallesPlataforma"), // Columna JSONB
                                criteriaBuilder.literal("switch"), // Primera clave
                                criteriaBuilder.literal("idApp") // Clave anidada
                        ),
                        idApp // Compara el valor extraído con el solicitado
                );
    }

    // EJ4 · Filtro nuevo: videojuegos lanzados desde esa fecha (>=). Si es null, no filtra.
    public static Specification<Videojuego> fechaDesdeLanzamiento(LocalDate fechaDesde) {

        // Sin fecha no se aplica ningún filtro
        if (fechaDesde == null) {
            return Specification.unrestricted();
        }

        // fechaLanzamiento >= fechaDesde
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("fechaLanzamiento"),
                        fechaDesde
                );
    }

}

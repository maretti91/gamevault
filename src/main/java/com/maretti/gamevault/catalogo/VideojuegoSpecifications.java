
package com.maretti.gamevault.catalogo;

import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;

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
}

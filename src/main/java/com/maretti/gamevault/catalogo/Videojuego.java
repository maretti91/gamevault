
package com.maretti.gamevault.catalogo;

import jakarta.persistence.*; // Anotaciones JPA
import lombok.Getter;        // Genera los getters
import lombok.Setter;        // Genera los setters
import java.math.BigDecimal;  // Precios decimales
import java.time.LocalDate;   // Fechas sin hora

@Entity // Entidad gestionada por JPA
@Table(name = "videojuego") // Tabla de PostgreSQL
@Getter
@Setter
public class Videojuego {

    @Id // Clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID autogenerado
    private Long id;

    private String titulo; // Título del videojuego
    private BigDecimal precio; // Precio del videojuego
    private LocalDate fechaLanzamiento; // Fecha de lanzamiento

    @ManyToOne(fetch = FetchType.LAZY) // Muchos videojuegos pueden pertenecer a un estudio
    @JoinColumn(name = "estudio_id") // Clave foránea en PostgreSQL
    private Estudio estudio; // Estudio desarrollador
}


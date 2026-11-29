package com.maretti.gamevault.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// EJ9 · Entidad nueva: una reseña pertenece a UN videojuego (muchas reseñas por videojuego).
@Entity
@Table(name = "resena")
@Getter
@Setter
public class Resena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // length = 300 porque la validación permite hasta 300 caracteres (el valor por defecto es 255).
    @Column(length = 300)
    private String texto;

    private Integer puntuacion;

    // Muchas reseñas -> un videojuego. La columna resena.videojuego_id es la clave foránea.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "videojuego_id")
    private Videojuego videojuego;
}

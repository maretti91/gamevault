
package com.maretti.gamevault.catalogo;

import jakarta.persistence.*; // Anotaciones JPA
import lombok.Getter;        // Genera los getters
import lombok.Setter;        // Genera los setters
import java.util.ArrayList;
import java.util.List;

@Entity // Entidad gestionada por JPA
@Table(name = "estudio") // Tabla de PostgreSQL
@Getter
@Setter
public class Estudio {

    @Id // Clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID autogenerado
    private Long id;

    private String nombre; // Nombre del estudio
    private String pais;   // País del estudio

    @OneToMany(mappedBy = "estudio", cascade = CascadeType.ALL, orphanRemoval = true) // Elimina también los videojuegos asociados
    private List<Videojuego> videojuegos = new ArrayList<>(); // Videojuegos del estudio


}

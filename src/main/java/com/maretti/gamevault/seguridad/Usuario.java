
package com.maretti.gamevault.seguridad;

import jakarta.persistence.*; // Anotaciones para trabajar con JPA
import lombok.Getter; // Genera los getters
import lombok.NoArgsConstructor; // Genera el constructor vacío
import lombok.Setter; // Genera los setters

@Entity // Indica que la clase se almacena en PostgreSQL
@Table(name = "usuarios") // Nombre de la tabla
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id // Clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID autogenerado
    private Long id;

    @Column(nullable = false, unique = true) // Obligatorio y único
    private String username; // Nombre del usuario

    @Column(nullable = false) // Campo obligatorio
    private String password; // Almacenará el hash de la contraseña

    @Enumerated(EnumType.STRING) // Guarda el rol como texto
    @Column(nullable = false)
    private RolUsuario rol; // ADMIN o USER

    @Column(nullable = false)
    private boolean activo = true; // Usuario habilitado por defecto
}

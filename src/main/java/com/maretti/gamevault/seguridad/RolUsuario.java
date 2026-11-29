
package com.maretti.gamevault.seguridad;

// Define los roles disponibles para los usuarios
public enum RolUsuario {
    ADMIN, // Administrador: puede crear videojuegos
    USER,  // Usuario normal: no puede crear videojuegos
    MODERADOR // EJ11 · Puede crear y modificar videojuegos, pero no borrarlos
}

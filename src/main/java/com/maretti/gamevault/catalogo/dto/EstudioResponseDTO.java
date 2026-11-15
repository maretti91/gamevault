package com.maretti.gamevault.catalogo.dto;

import java.util.Map; // Permite almacenar claves y valores

public record EstudioResponseDTO(
        Long id,       // Identificador del estudio
        String nombre, // Nombre del estudio
        String pais    // País del estudio

) {
}

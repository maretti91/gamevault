
package com.maretti.gamevault.catalogo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;

public record AjustePrecioDTO(
        @NotNull // El porcentaje es obligatorio
        @Digits(integer = 8, fraction = 2) // Máximo 8 enteros y 2 decimales
        BigDecimal porcentaje
) {
}

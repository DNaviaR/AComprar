package com.acomprar.product;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Datos para crear o editar un producto. */
public record ProductRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "Máximo 100 caracteres")
        String name,

        @NotNull(message = "La categoría es obligatoria") Long categoryId,
        @NotNull(message = "La unidad es obligatoria") Unit unit,

        @PositiveOrZero(message = "El precio no puede ser negativo")
        @Digits(integer = 8, fraction = 2, message = "Máximo 2 decimales")
        BigDecimal defaultPrice) {}

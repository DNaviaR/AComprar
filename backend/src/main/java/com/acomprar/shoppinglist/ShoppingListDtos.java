package com.acomprar.shoppinglist;

import com.acomprar.product.Unit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.List;

/** DTOs de entrada y salida de la API de listas. Agrupados en un fichero porque solo los usa este paquete. */
final class ShoppingListDtos {

    private ShoppingListDtos() {}

    record CreateListRequest(
            @NotNull(message = "El año es obligatorio")
            @Min(value = 2000, message = "Año no válido")
            @Max(value = 2100, message = "Año no válido")
            Integer year,

            @NotNull(message = "El mes es obligatorio")
            @Min(value = 1, message = "Mes no válido")
            @Max(value = 12, message = "Mes no válido")
            Integer month,

            @PositiveOrZero(message = "El presupuesto no puede ser negativo")
            @Digits(integer = 8, fraction = 2, message = "Máximo 2 decimales")
            BigDecimal budget) {}

    record CopyListRequest(
            @NotNull(message = "El año es obligatorio")
            @Min(value = 2000, message = "Año no válido")
            @Max(value = 2100, message = "Año no válido")
            Integer year,

            @NotNull(message = "El mes es obligatorio")
            @Min(value = 1, message = "Mes no válido")
            @Max(value = 12, message = "Mes no válido")
            Integer month) {}

    record UpdateListRequest(
            @PositiveOrZero(message = "El presupuesto no puede ser negativo")
            @Digits(integer = 8, fraction = 2, message = "Máximo 2 decimales")
            BigDecimal budget) {}

    record AddItemRequest(
            @NotNull(message = "El producto es obligatorio") Long productId,

            @NotNull(message = "La cantidad es obligatoria")
            @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero")
            @Digits(integer = 7, fraction = 3, message = "Máximo 3 decimales")
            BigDecimal quantity,

            @PositiveOrZero(message = "El precio no puede ser negativo")
            @Digits(integer = 8, fraction = 2, message = "Máximo 2 decimales")
            BigDecimal estimatedUnitPrice) {}

    record UpdateItemRequest(
            @NotNull(message = "La cantidad es obligatoria")
            @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero")
            @Digits(integer = 7, fraction = 3, message = "Máximo 3 decimales")
            BigDecimal quantity,

            @PositiveOrZero(message = "El precio no puede ser negativo")
            @Digits(integer = 8, fraction = 2, message = "Máximo 2 decimales")
            BigDecimal estimatedUnitPrice,

            @PositiveOrZero(message = "El importe no puede ser negativo")
            @Digits(integer = 8, fraction = 2, message = "Máximo 2 decimales")
            BigDecimal paidAmount,

            boolean purchased) {}

    record ListItemResponse(
            Long id,
            Long productId,
            String productName,
            String categoryName,
            Unit unit,
            BigDecimal quantity,
            BigDecimal estimatedUnitPrice,
            BigDecimal estimatedTotal,
            BigDecimal paidAmount,
            boolean purchased) {

        static ListItemResponse from(ListItem item) {
            return new ListItemResponse(
                    item.getId(),
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getProduct().getCategory().getName(),
                    item.getProduct().getUnit(),
                    item.getQuantity(),
                    item.getEstimatedUnitPrice(),
                    item.estimatedTotal(),
                    item.getPaidAmount(),
                    item.isPurchased());
        }
    }

    record ShoppingListResponse(
            Long id,
            int year,
            int month,
            BigDecimal budget,
            BigDecimal estimatedTotal,
            BigDecimal spentTotal,
            int itemCount,
            long purchasedCount,
            List<ListItemResponse> items) {

        static ShoppingListResponse from(ShoppingList list) {
            return new ShoppingListResponse(
                    list.getId(),
                    list.getYear(),
                    list.getMonth(),
                    list.getBudget(),
                    list.estimatedTotal(),
                    list.spentTotal(),
                    list.getItems().size(),
                    list.purchasedCount(),
                    list.getItems().stream().map(ListItemResponse::from).toList());
        }
    }

    record ShoppingListSummary(
            Long id,
            int year,
            int month,
            BigDecimal budget,
            BigDecimal estimatedTotal,
            BigDecimal spentTotal,
            int itemCount,
            long purchasedCount) {

        static ShoppingListSummary from(ShoppingList list) {
            return new ShoppingListSummary(
                    list.getId(),
                    list.getYear(),
                    list.getMonth(),
                    list.getBudget(),
                    list.estimatedTotal(),
                    list.spentTotal(),
                    list.getItems().size(),
                    list.purchasedCount());
        }
    }
}

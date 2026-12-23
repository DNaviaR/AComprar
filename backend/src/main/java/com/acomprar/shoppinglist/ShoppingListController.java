package com.acomprar.shoppinglist;

import com.acomprar.shoppinglist.ShoppingListDtos.AddItemRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.CopyListRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.CreateListRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.ShoppingListResponse;
import com.acomprar.shoppinglist.ShoppingListDtos.ShoppingListSummary;
import com.acomprar.shoppinglist.ShoppingListDtos.UpdateItemRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.UpdateListRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/lists")
@Tag(name = "Listas de la compra")
class ShoppingListController {

    private final ShoppingListService service;

    ShoppingListController(ShoppingListService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Resumen de las listas de un año")
    List<ShoppingListSummary> findByYear(@RequestParam int year) {
        return service.findByYear(year);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea la lista de un mes")
    ShoppingListResponse create(@Valid @RequestBody CreateListRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una lista con sus líneas y totales")
    ShoppingListResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Cambia el presupuesto de una lista")
    ShoppingListResponse update(@PathVariable Long id, @Valid @RequestBody UpdateListRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borra una lista")
    void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/copy")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Copia una lista a otro mes")
    ShoppingListResponse copy(@PathVariable Long id, @Valid @RequestBody CopyListRequest request) {
        return service.copy(id, request);
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Añade un producto a la lista. Devuelve la lista actualizada")
    ShoppingListResponse addItem(@PathVariable Long id, @Valid @RequestBody AddItemRequest request) {
        return service.addItem(id, request);
    }

    @PutMapping("/{id}/items/{itemId}")
    @Operation(summary = "Cambia cantidad, precios o estado de una línea. Devuelve la lista actualizada")
    ShoppingListResponse updateItem(
            @PathVariable Long id, @PathVariable Long itemId, @Valid @RequestBody UpdateItemRequest request) {
        return service.updateItem(id, itemId, request);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    @Operation(summary = "Quita una línea de la lista. Devuelve la lista actualizada")
    ShoppingListResponse removeItem(@PathVariable Long id, @PathVariable Long itemId) {
        return service.removeItem(id, itemId);
    }
}

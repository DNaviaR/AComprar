package com.acomprar.shoppinglist;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {

    /** Carga las listas del año con sus líneas y productos en una sola consulta (evita el problema N+1). */
    @EntityGraph(attributePaths = {"items", "items.product"})
    List<ShoppingList> findByYearOrderByMonthAsc(int year);

    @EntityGraph(attributePaths = {"items", "items.product", "items.product.category"})
    Optional<ShoppingList> findWithItemsById(Long id);

    boolean existsByYearAndMonth(int year, int month);
}

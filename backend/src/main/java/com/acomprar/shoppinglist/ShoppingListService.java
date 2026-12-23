package com.acomprar.shoppinglist;

import com.acomprar.auth.CurrentUser;
import com.acomprar.common.ConflictException;
import com.acomprar.common.NotFoundException;
import com.acomprar.product.Product;
import com.acomprar.product.ProductRepository;
import com.acomprar.shoppinglist.ShoppingListDtos.AddItemRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.CopyListRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.CreateListRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.ShoppingListResponse;
import com.acomprar.shoppinglist.ShoppingListDtos.ShoppingListSummary;
import com.acomprar.shoppinglist.ShoppingListDtos.UpdateItemRequest;
import com.acomprar.shoppinglist.ShoppingListDtos.UpdateListRequest;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class ShoppingListService {

    private final ShoppingListRepository lists;
    private final ProductRepository products;
    private final CurrentUser currentUser;

    ShoppingListService(ShoppingListRepository lists, ProductRepository products, CurrentUser currentUser) {
        this.lists = lists;
        this.products = products;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    List<ShoppingListSummary> findByYear(int year) {
        return lists.findByOwnerIdAndYearOrderByMonthAsc(currentUser.id(), year).stream()
                .map(ShoppingListSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    ShoppingListResponse get(Long id) {
        return ShoppingListResponse.from(find(id));
    }

    ShoppingListResponse create(CreateListRequest request) {
        ensureMonthIsFree(request.year(), request.month());
        return ShoppingListResponse.from(lists.save(
                new ShoppingList(currentUser.reference(), request.year(), request.month(), request.budget())));
    }

    ShoppingListResponse copy(Long id, CopyListRequest request) {
        ShoppingList source = find(id);
        ensureMonthIsFree(request.year(), request.month());
        return ShoppingListResponse.from(lists.save(source.copyTo(request.year(), request.month())));
    }

    ShoppingListResponse update(Long id, UpdateListRequest request) {
        ShoppingList list = find(id);
        list.setBudget(request.budget());
        return ShoppingListResponse.from(list);
    }

    void delete(Long id) {
        lists.delete(find(id));
    }

    ShoppingListResponse addItem(Long listId, AddItemRequest request) {
        ShoppingList list = find(listId);
        Product product = products.findByIdAndOwnerId(request.productId(), currentUser.id())
                .orElseThrow(() -> new NotFoundException("Producto", request.productId()));
        list.addItem(product, request.quantity(), request.estimatedUnitPrice());
        // flush para que la línea nueva reciba su id antes de construir la respuesta
        lists.flush();
        return ShoppingListResponse.from(list);
    }

    ShoppingListResponse updateItem(Long listId, Long itemId, UpdateItemRequest request) {
        ShoppingList list = find(listId);
        list.updateItem(
                itemId, request.quantity(), request.estimatedUnitPrice(), request.paidAmount(), request.purchased());
        return ShoppingListResponse.from(list);
    }

    ShoppingListResponse removeItem(Long listId, Long itemId) {
        ShoppingList list = find(listId);
        list.removeItem(itemId);
        return ShoppingListResponse.from(list);
    }

    private ShoppingList find(Long id) {
        return lists.findWithItemsByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new NotFoundException("Lista", id));
    }

    private void ensureMonthIsFree(int year, int month) {
        if (lists.existsByOwnerIdAndYearAndMonth(currentUser.id(), year, month)) {
            throw new ConflictException("Ya tienes una lista para %02d/%d".formatted(month, year));
        }
    }
}

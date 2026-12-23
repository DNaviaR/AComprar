package com.acomprar.shoppinglist;

import com.acomprar.auth.AppUser;
import com.acomprar.common.ConflictException;
import com.acomprar.common.NotFoundException;
import com.acomprar.product.Product;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * La lista de la compra de un mes. Es la raíz del agregado: las líneas solo se crean, cambian o borran a través de
 * ella, así las reglas (no repetir producto, totales) viven en un único sitio.
 */
@Entity
@Table(name = "shopping_list")
public class ShoppingList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser owner;

    @Column(nullable = false)
    private int year;

    @Column(nullable = false)
    private int month;

    @Column(precision = 10, scale = 2)
    private BigDecimal budget;

    @OneToMany(mappedBy = "list", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ListItem> items = new ArrayList<>();

    protected ShoppingList() {
        // requerido por JPA
    }

    public ShoppingList(AppUser owner, int year, int month, BigDecimal budget) {
        this.owner = owner;
        this.year = year;
        this.month = month;
        this.budget = budget;
    }

    public ListItem addItem(Product product, BigDecimal quantity, BigDecimal estimatedUnitPrice) {
        boolean alreadyInList =
                items.stream().anyMatch(i -> Objects.equals(i.getProduct().getId(), product.getId()));
        if (alreadyInList) {
            throw new ConflictException("\"%s\" ya está en la lista".formatted(product.getName()));
        }
        BigDecimal price = estimatedUnitPrice != null ? estimatedUnitPrice : product.getDefaultPrice();
        ListItem item = new ListItem(this, product, quantity, price);
        items.add(item);
        return item;
    }

    public void updateItem(
            Long itemId, BigDecimal quantity, BigDecimal estimatedUnitPrice, BigDecimal paidAmount, boolean purchased) {
        item(itemId).update(quantity, estimatedUnitPrice, paidAmount, purchased);
    }

    public void removeItem(Long itemId) {
        items.remove(item(itemId));
    }

    /** Crea la lista de otro mes con los mismos productos y cantidades, sin marcar nada como comprado. */
    public ShoppingList copyTo(int year, int month) {
        ShoppingList copy = new ShoppingList(owner, year, month, budget);
        items.forEach(i -> copy.addItem(i.getProduct(), i.getQuantity(), i.getEstimatedUnitPrice()));
        return copy;
    }

    public BigDecimal estimatedTotal() {
        return items.stream().map(ListItem::estimatedTotal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public BigDecimal spentTotal() {
        return items.stream().map(ListItem::spent).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public long purchasedCount() {
        return items.stream().filter(ListItem::isPurchased).count();
    }

    private ListItem item(Long itemId) {
        return items.stream()
                .filter(i -> Objects.equals(i.getId(), itemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Línea de la lista", itemId));
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public Long getId() {
        return id;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public List<ListItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}

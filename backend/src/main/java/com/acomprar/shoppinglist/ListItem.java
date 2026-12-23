package com.acomprar.shoppinglist;

import com.acomprar.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Una línea de la lista: qué producto, cuánto, cuánto se espera gastar y cuánto se pagó. */
@Entity
@Table(name = "list_item")
public class ListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "list_id")
    private ShoppingList list;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity;

    /** Precio previsto por unidad. Al añadir el producto se copia su precio habitual. */
    @Column(precision = 10, scale = 2)
    private BigDecimal estimatedUnitPrice;

    /** Lo que se pagó en total por esta línea. */
    @Column(precision = 10, scale = 2)
    private BigDecimal paidAmount;

    @Column(nullable = false)
    private boolean purchased;

    protected ListItem() {
        // requerido por JPA
    }

    ListItem(ShoppingList list, Product product, BigDecimal quantity, BigDecimal estimatedUnitPrice) {
        this.list = list;
        this.product = product;
        this.quantity = quantity;
        this.estimatedUnitPrice = estimatedUnitPrice;
    }

    void update(BigDecimal quantity, BigDecimal estimatedUnitPrice, BigDecimal paidAmount, boolean purchased) {
        this.quantity = quantity;
        this.estimatedUnitPrice = estimatedUnitPrice;
        this.paidAmount = paidAmount;
        this.purchased = purchased;
    }

    /** Cantidad x precio previsto, redondeado a céntimos. Cero si no hay precio. */
    public BigDecimal estimatedTotal() {
        if (estimatedUnitPrice == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        return quantity.multiply(estimatedUnitPrice).setScale(2, RoundingMode.HALF_UP);
    }

    /** Lo gastado en esta línea: solo cuenta si está comprada y tiene importe. */
    public BigDecimal spent() {
        return purchased && paidAmount != null ? paidAmount : BigDecimal.ZERO.setScale(2);
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getEstimatedUnitPrice() {
        return estimatedUnitPrice;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public boolean isPurchased() {
        return purchased;
    }
}

package com.acomprar.product;

import com.acomprar.auth.AppUser;
import com.acomprar.category.Category;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Un producto del catálogo personal: lo que se suele comprar, con su precio habitual. */
@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Unit unit;

    /** Precio habitual por unidad. Opcional. */
    @Column(precision = 10, scale = 2)
    private BigDecimal defaultPrice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    /** Dueño del producto: cada usuario tiene su propio catálogo. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser owner;

    protected Product() {
        // requerido por JPA
    }

    public Product(AppUser owner, String name, Unit unit, BigDecimal defaultPrice, Category category) {
        this.owner = owner;
        this.name = name;
        this.unit = unit;
        this.defaultPrice = defaultPrice;
        this.category = category;
    }

    public void update(String name, Unit unit, BigDecimal defaultPrice, Category category) {
        this.name = name;
        this.unit = unit;
        this.defaultPrice = defaultPrice;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Unit getUnit() {
        return unit;
    }

    public BigDecimal getDefaultPrice() {
        return defaultPrice;
    }

    public Category getCategory() {
        return category;
    }
}

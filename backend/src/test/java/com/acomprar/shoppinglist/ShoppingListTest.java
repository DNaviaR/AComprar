package com.acomprar.shoppinglist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.acomprar.common.ConflictException;
import com.acomprar.product.Product;
import com.acomprar.product.Unit;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Tests unitarios del agregado: no necesitan Spring ni base de datos. */
class ShoppingListTest {

    private static Product product(long id, String name, String defaultPrice) {
        Product product =
                new Product(null, name, Unit.UNIT, defaultPrice == null ? null : new BigDecimal(defaultPrice), null);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    @Test
    void usesTheProductDefaultPriceWhenNoneIsGiven() {
        ShoppingList list = new ShoppingList(null, 2027, 1, null);

        ListItem item = list.addItem(product(1, "Leche", "0.95"), amount("6"), null);

        assertThat(item.getEstimatedUnitPrice()).isEqualByComparingTo("0.95");
        assertThat(item.estimatedTotal()).isEqualByComparingTo("5.70");
    }

    @Test
    void doesNotAllowTheSameProductTwice() {
        ShoppingList list = new ShoppingList(null, 2027, 1, null);
        list.addItem(product(1, "Pan", "1.20"), amount("1"), null);

        assertThatThrownBy(() -> list.addItem(product(1, "Pan", "1.20"), amount("2"), null))
                .isInstanceOf(ConflictException.class)
                .hasMessage("\"Pan\" ya está en la lista");
    }

    @Test
    void estimatedTotalAddsEveryLineAndIgnoresMissingPrices() {
        ShoppingList list = new ShoppingList(null, 2027, 1, null);
        list.addItem(product(1, "Manzanas", "2.49"), amount("1.5"), null); // 3.735 -> 3.74
        list.addItem(product(2, "Agua", "0.30"), amount("12"), null); // 3.60
        list.addItem(product(3, "Regalo", null), amount("1"), null); // sin precio

        assertThat(list.estimatedTotal()).isEqualByComparingTo("7.34");
    }

    @Test
    void spentTotalOnlyCountsPurchasedLinesWithAnAmount() {
        ShoppingList list = new ShoppingList(null, 2027, 1, null);
        ListItem bread = list.addItem(product(1, "Pan", "1.20"), amount("1"), null);
        ListItem milk = list.addItem(product(2, "Leche", "0.95"), amount("6"), null);
        list.addItem(product(3, "Café", "4.00"), amount("1"), null);

        bread.update(amount("1"), amount("1.20"), amount("1.25"), true);
        milk.update(amount("6"), amount("0.95"), amount("5.40"), false); // importe pero sin comprar

        assertThat(list.spentTotal()).isEqualByComparingTo("1.25");
        assertThat(list.purchasedCount()).isEqualTo(1);
    }

    @Test
    void copyKeepsProductsAndQuantitiesButResetsPurchases() {
        ShoppingList december = new ShoppingList(null, 2026, 12, amount("300"));
        ListItem bread = december.addItem(product(1, "Pan", "1.20"), amount("2"), null);
        bread.update(amount("2"), amount("1.20"), amount("2.40"), true);

        ShoppingList january = december.copyTo(2027, 1);

        assertThat(january.getYear()).isEqualTo(2027);
        assertThat(january.getMonth()).isEqualTo(1);
        assertThat(january.getBudget()).isEqualByComparingTo("300");
        assertThat(january.getItems()).singleElement().satisfies(item -> {
            assertThat(item.getProduct().getName()).isEqualTo("Pan");
            assertThat(item.getQuantity()).isEqualByComparingTo("2");
            assertThat(item.isPurchased()).isFalse();
            assertThat(item.getPaidAmount()).isNull();
        });
    }
}

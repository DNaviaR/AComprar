package com.acomprar.shoppinglist;

import static org.assertj.core.api.Assertions.assertThat;

import com.acomprar.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

class ShoppingListApiIT extends AbstractIntegrationTest {

    private long bread;
    private long milk;

    @BeforeEach
    void createProducts() {
        bread = insertProduct("Pan", 4, "1.20");
        milk = insertProduct("Leche", 3, "0.95");
    }

    private long insertProduct(String name, long categoryId, String price) {
        return jdbc.queryForObject("""
                INSERT INTO product (name, unit, default_price, category_id, user_id)
                VALUES (?, 'UNIT', ?::numeric, ?, ?) RETURNING id
                """, Long.class, name, price, categoryId, userId("diego@example.com"));
    }

    private long createList(int year, int month) {
        MvcTestResult result = post("/api/v1/lists", """
                {"year": %d, "month": %d, "budget": 250}
                """.formatted(year, month));
        assertThat(result).hasStatus(HttpStatus.CREATED);
        return jdbc.queryForObject(
                "SELECT id FROM shopping_list WHERE year = ? AND month = ?", Long.class, year, month);
    }

    private long itemId(long listId, long productId) {
        return jdbc.queryForObject(
                "SELECT id FROM list_item WHERE list_id = ? AND product_id = ?", Long.class, listId, productId);
    }

    @Test
    void createsAnEmptyListForAMonth() {
        assertThat(post("/api/v1/lists", """
                        {"year": 2027, "month": 1, "budget": 250.00}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .hasPathSatisfying("$.month", v -> v.assertThat().isEqualTo(1))
                .hasPathSatisfying("$.budget", v -> v.assertThat().isEqualTo(250.0))
                .hasPathSatisfying("$.estimatedTotal", v -> v.assertThat().isEqualTo(0.0))
                .extractingPath("$.items")
                .asArray()
                .isEmpty();
    }

    @Test
    void onlyAllowsOneListPerMonth() {
        createList(2027, 1);

        assertThat(post("/api/v1/lists", """
                        {"year": 2027, "month": 1}
                        """))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("Ya tienes una lista para 01/2027");
    }

    @Test
    void validatesTheMonth() {
        assertThat(post("/api/v1/lists", """
                        {"year": 2027, "month": 13}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .extractingPath("$.errors.month")
                .isEqualTo("Mes no válido");
    }

    @Test
    void addsItemsAndCalculatesTotals() {
        long list = createList(2027, 1);
        post("/api/v1/lists/{id}/items", """
                {"productId": %d, "quantity": 2}
                """.formatted(bread), list);

        assertThat(post("/api/v1/lists/{id}/items", """
                        {"productId": %d, "quantity": 6, "estimatedUnitPrice": 1.00}
                        """.formatted(milk), list))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .hasPathSatisfying("$.itemCount", v -> v.assertThat().isEqualTo(2))
                .hasPathSatisfying("$.items[0].productName", v -> v.assertThat().isEqualTo("Pan"))
                .hasPathSatisfying(
                        "$.items[0].estimatedUnitPrice", v -> v.assertThat().isEqualTo(1.2))
                .hasPathSatisfying(
                        "$.items[0].categoryName", v -> v.assertThat().isEqualTo("Despensa"))
                .extractingPath("$.estimatedTotal")
                .isEqualTo(8.4);
    }

    @Test
    void marksItemsAsPurchased() {
        long list = createList(2027, 1);
        post("/api/v1/lists/{id}/items", """
                {"productId": %d, "quantity": 2}
                """.formatted(bread), list);
        long item = itemId(list, bread);

        assertThat(put("/api/v1/lists/{id}/items/{itemId}", """
                                {"quantity": 2, "estimatedUnitPrice": 1.20, "paidAmount": 2.50, "purchased": true}
                                """, list, item))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.purchasedCount", v -> v.assertThat().isEqualTo(1))
                .extractingPath("$.spentTotal")
                .isEqualTo(2.5);
    }

    @Test
    void removesItems() {
        long list = createList(2027, 1);
        post("/api/v1/lists/{id}/items", """
                {"productId": %d, "quantity": 2}
                """.formatted(bread), list);

        assertThat(delete("/api/v1/lists/{id}/items/{itemId}", list, itemId(list, bread)))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.itemCount")
                .isEqualTo(0);
    }

    @Test
    void copiesAListToAnotherMonth() {
        long december = createList(2026, 12);
        post("/api/v1/lists/{id}/items", """
                {"productId": %d, "quantity": 3}
                """.formatted(milk), december);

        assertThat(post("/api/v1/lists/{id}/copy", """
                        {"year": 2027, "month": 1}
                        """, december))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .hasPathSatisfying("$.year", v -> v.assertThat().isEqualTo(2027))
                .hasPathSatisfying("$.items[0].productName", v -> v.assertThat().isEqualTo("Leche"))
                .extractingPath("$.items[0].purchased")
                .isEqualTo(false);
    }

    @Test
    void summarisesTheListsOfAYear() {
        long january = createList(2027, 1);
        createList(2027, 3);
        createList(2026, 12);
        post("/api/v1/lists/{id}/items", """
                {"productId": %d, "quantity": 1}
                """.formatted(bread), january);

        assertThat(get("/api/v1/lists?year=2027"))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.length()", v -> v.assertThat().isEqualTo(2))
                .hasPathSatisfying("$[0].itemCount", v -> v.assertThat().isEqualTo(1))
                .extractingPath("$[1].month")
                .isEqualTo(3);
    }

    @Test
    void doesNotDeleteAProductThatIsInAList() {
        long list = createList(2027, 1);
        post("/api/v1/lists/{id}/items", """
                {"productId": %d, "quantity": 1}
                """.formatted(bread), list);

        assertThat(delete("/api/v1/products/{id}", bread))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("\"Pan\" está en alguna lista y no se puede borrar");
    }

    @Test
    void deletesAList() {
        long list = createList(2027, 1);

        assertThat(delete("/api/v1/lists/{id}", list)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(get("/api/v1/lists/{id}", list)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void eachUserHasTheirOwnListsAndCanReuseMonths() {
        long list = createList(2027, 1);
        token = register("otra@example.com");

        assertThat(get("/api/v1/lists?year=2027"))
                .bodyJson()
                .extractingPath("$.length()")
                .isEqualTo(0);
        assertThat(get("/api/v1/lists/{id}", list)).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(post("/api/v1/lists", """
                        {"year": 2027, "month": 1}
                        """)).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void cannotAddAnotherUsersProduct() {
        token = register("otra@example.com");
        assertThat(post("/api/v1/lists", """
                        {"year": 2027, "month": 1}
                        """)).hasStatus(HttpStatus.CREATED);
        long list = jdbc.queryForObject(
                "SELECT id FROM shopping_list WHERE user_id = ?", Long.class, userId("otra@example.com"));

        assertThat(post("/api/v1/lists/{id}/items", """
                        {"productId": %d, "quantity": 1}
                        """.formatted(bread), list)).hasStatus(HttpStatus.NOT_FOUND);
    }
}

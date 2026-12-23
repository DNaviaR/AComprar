package com.acomprar.product;

import static org.assertj.core.api.Assertions.assertThat;

import com.acomprar.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

class ProductApiIT extends AbstractIntegrationTest {

    private MvcTestResult create(String json) {
        return post("/api/v1/products", json);
    }

    private long createProduct(String name, long categoryId) {
        MvcTestResult result = create("""
                {"name": "%s", "categoryId": %d, "unit": "UNIT", "defaultPrice": 1.50}
                """.formatted(name, categoryId));
        assertThat(result).hasStatus(HttpStatus.CREATED);
        return jdbc.queryForObject("SELECT id FROM product WHERE name = ?", Long.class, name);
    }

    @Test
    void createsAProduct() {
        assertThat(create("""
                        {"name": "  Leche entera ", "categoryId": 3, "unit": "LITER", "defaultPrice": 0.95}
                        """))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .hasPathSatisfying("$.name", v -> v.assertThat().isEqualTo("Leche entera"))
                .hasPathSatisfying("$.unit", v -> v.assertThat().isEqualTo("LITER"))
                .hasPathSatisfying("$.defaultPrice", v -> v.assertThat().isEqualTo(0.95))
                .extractingPath("$.category.name")
                .isEqualTo("Lácteos y huevos");
    }

    @Test
    void rejectsInvalidData() {
        assertThat(create("""
                        {"name": "", "unit": "UNIT", "defaultPrice": -1}
                        """))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson()
                .hasPathSatisfying("$.errors.name", v -> v.assertThat().isEqualTo("El nombre es obligatorio"))
                .hasPathSatisfying("$.errors.categoryId", v -> v.assertThat().isEqualTo("La categoría es obligatoria"))
                .hasPathSatisfying(
                        "$.errors.defaultPrice", v -> v.assertThat().isEqualTo("El precio no puede ser negativo"));
    }

    @Test
    void rejectsDuplicatedNamesIgnoringCase() {
        createProduct("Pan", 4);

        assertThat(create("""
                        {"name": "PAN", "categoryId": 4, "unit": "UNIT"}
                        """))
                .hasStatus(HttpStatus.CONFLICT)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("Ya existe un producto llamado \"PAN\"");
    }

    @Test
    void returns404ForUnknownCategory() {
        assertThat(create("""
                        {"name": "Pan", "categoryId": 999, "unit": "UNIT"}
                        """)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void searchesByNameAndCategoryWithPagination() {
        createProduct("Manzanas", 1);
        createProduct("Mandarinas", 1);
        createProduct("Manzanilla", 4);
        createProduct("Lejía", 6);

        assertThat(get("/api/v1/products?search=man&categoryId=1&size=1"))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.totalElements", v -> v.assertThat().isEqualTo(2))
                .hasPathSatisfying("$.totalPages", v -> v.assertThat().isEqualTo(2))
                .extractingPath("$.content[0].name")
                .isEqualTo("Mandarinas");

        assertThat(get("/api/v1/products"))
                .bodyJson()
                .extractingPath("$.totalElements")
                .isEqualTo(4);
    }

    @Test
    void updatesAProduct() {
        long id = createProduct("Yogur", 3);

        assertThat(put("/api/v1/products/{id}", """
                                {"name": "Yogur natural", "categoryId": 3, "unit": "PACK", "defaultPrice": 2.10}
                                """, id))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.name", v -> v.assertThat().isEqualTo("Yogur natural"))
                .extractingPath("$.unit")
                .isEqualTo("PACK");
    }

    @Test
    void deletesAProduct() {
        long id = createProduct("Atún", 2);

        assertThat(delete("/api/v1/products/{id}", id)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(get("/api/v1/products/{id}", id)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void eachUserOnlySeesTheirOwnProducts() {
        long id = createProduct("Pan", 4);
        token = register("otra@example.com");

        assertThat(get("/api/v1/products"))
                .bodyJson()
                .extractingPath("$.totalElements")
                .isEqualTo(0);
        assertThat(get("/api/v1/products/{id}", id)).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(delete("/api/v1/products/{id}", id)).hasStatus(HttpStatus.NOT_FOUND);
        // Otro usuario sí puede tener un producto con el mismo nombre
        assertThat(create("""
                        {"name": "Pan", "categoryId": 4, "unit": "UNIT"}
                        """)).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void requiresAuthentication() {
        assertThat(mvc.get().uri("/api/v1/products")).hasStatus(HttpStatus.UNAUTHORIZED);
    }
}

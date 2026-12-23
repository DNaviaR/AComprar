package com.acomprar;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Base de los tests de integración: arranca la aplicación completa contra un PostgreSQL real (Testcontainers) y
 * deja la base de datos vacía antes de cada test. Spring reutiliza el contexto entre clases, así que el contenedor
 * solo se arranca una vez.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class AbstractIntegrationTest {

    @Autowired
    protected MockMvcTester mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void cleanDatabase() {
        // Las categorías son datos de referencia de la migración V1: no se borran.
        jdbc.execute("TRUNCATE TABLE list_item, shopping_list, product RESTART IDENTITY CASCADE");
    }
}

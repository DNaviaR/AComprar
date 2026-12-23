package com.acomprar;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/**
 * Base de los tests de integración: arranca la aplicación completa contra un PostgreSQL real (Testcontainers), deja
 * la base de datos vacía antes de cada test y registra un usuario cuyo token usan los métodos get/post/put/delete.
 * Spring reutiliza el contexto entre clases, así que el contenedor solo se arranca una vez.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class AbstractIntegrationTest {

    protected static final String PASSWORD = "contraseña-segura";

    @Autowired
    protected MockMvcTester mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    /** Token del usuario por defecto de cada test. */
    protected String token;

    @BeforeEach
    void cleanDatabaseAndLogIn() {
        // Las categorías son datos de referencia de la migración V1: no se borran.
        jdbc.execute("TRUNCATE TABLE list_item, shopping_list, product, app_user RESTART IDENTITY CASCADE");
        token = register("diego@example.com");
    }

    /** Registra un usuario y devuelve su token. */
    protected String register(String email) {
        MvcTestResult result = mvc.post()
                .uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email": "%s", "password": "%s"}
                        """.formatted(email, PASSWORD))
                .exchange();
        assertThat(result).hasStatus(HttpStatus.CREATED);
        return JsonPath.read(
                new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8), "$.token");
    }

    protected long userId(String email) {
        return jdbc.queryForObject("SELECT id FROM app_user WHERE email = ?", Long.class, email);
    }

    protected MvcTestResult get(String uri, Object... vars) {
        return mvc.get()
                .uri(uri, vars)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange();
    }

    protected MvcTestResult post(String uri, String json, Object... vars) {
        return mvc.post()
                .uri(uri, vars)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    protected MvcTestResult put(String uri, String json, Object... vars) {
        return mvc.put()
                .uri(uri, vars)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    protected MvcTestResult delete(String uri, Object... vars) {
        return mvc.delete()
                .uri(uri, vars)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange();
    }
}

# 2. Stack técnico y estructura del repositorio

Fecha: 2026-12-21 · Estado: aceptada

## Contexto

AComprar es una aplicación web para planificar la compra mensual. Es un proyecto de aprendizaje que debe seguir las prácticas de una empresa.

## Decisión

- **Monorepo** con `backend/` y `frontend/`: un único sitio para issues, PR y CI.
- **Backend**: Java 25 + Spring Boot 4.2, Maven, PostgreSQL 17, Flyway para migraciones, springdoc-openapi para documentar la API. Paquetes organizados por funcionalidad (`product`, `shoppinglist`…), no por capa.
- **Frontend**: Vue 3 + TypeScript + Vite, Pinia, Vue Router y PrimeVue.
- **Tests**: JUnit 5 + Testcontainers (PostgreSQL real) en el backend; Vitest en el frontend; Playwright para E2E más adelante.
- **Flujo**: GitHub Flow con `main` protegida, PR obligatorio y Conventional Commits.
- **Seguridad** (JWT con Spring Security) se añade en la fase 3, no desde el principio.

## Consecuencias

- Hace falta Docker para ejecutar los tests de integración del backend.
- El esquema de base de datos solo cambia con nuevas migraciones de Flyway; Hibernate únicamente valida.

# AComprar

Aplicación web para planificar y registrar la lista de la compra mensual: qué vas a comprar cada mes, cuánto prevés gastar y cuánto gastas de verdad.

Es un proyecto de aprendizaje construido como un proyecto de empresa: tests automáticos, integración continua, Docker y revisiones por pull request.

## Stack

| Parte | Tecnología |
| --- | --- |
| Backend | Java 25, Spring Boot 4.2, Spring Data JPA, Flyway, springdoc-openapi |
| Base de datos | PostgreSQL 17 |
| Frontend | Vue 3, TypeScript, Vite, Pinia, Vue Router, PrimeVue |
| Tests | JUnit 5, Testcontainers, Vitest, Playwright |
| Infraestructura | Docker Compose, GitHub Actions |

Las decisiones de arquitectura están en [`docs/adr`](docs/adr).

## Estructura

```
backend/    API REST (Spring Boot, Maven)
frontend/   SPA (Vue 3 + Vite)
docs/adr/   Decisiones de arquitectura
.github/    CI y plantillas de issues y PR
```

## Requisitos

- Java 25 (por ejemplo [Temurin](https://adoptium.net/))
- Node.js 24 (o 22.18+)
- Docker (para la base de datos y los tests de integración)

## Arrancar todo con Docker

```bash
docker compose up --build
```

- Web: http://localhost:8081
- API: http://localhost:8080 · Swagger UI: http://localhost:8080/swagger-ui.html

## Desarrollo en local

```bash
# 1. Base de datos
docker compose up -d db

# 2. Backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run

# 3. Frontend (http://localhost:5173, reenvía /api al backend)
cd frontend
npm install
npm run dev
```

## Tests y calidad

```bash
# Backend: tests unitarios, de integración (Testcontainers), formato y cobertura
cd backend && ./mvnw verify
./mvnw spotless:apply          # corrige el formato

# Frontend
cd frontend
npm run test:unit              # Vitest en modo watch
npm run lint                   # ESLint + oxlint (corrige lo que puede)
npm run format                 # Prettier
npm run build                  # type-check + build
```

## Cómo trabajamos

1. Cada tarea es un issue con criterios de aceptación.
2. Se crea una rama desde `main`: `feature/<n-issue>-descripcion-corta` o `fix/...`.
3. Commits con [Conventional Commits](https://www.conventionalcommits.org/es/): `feat:`, `fix:`, `test:`, `docs:`, `chore:`…
4. Pull request con la plantilla rellena. La CI tiene que estar en verde para hacer merge.
5. Merge a `main` con squash.

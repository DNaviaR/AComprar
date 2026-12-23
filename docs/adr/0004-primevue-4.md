# 4. Usar PrimeVue 4 en lugar de PrimeVue 5

Fecha: 2026-12-23 · Estado: aceptada

## Contexto

PrimeVue 5 (y `primeicons` 8, `@primeuix/themes` 3) cambiaron a la licencia comercial "PrimeUI": son gratis para particulares, pero exigen registrarse y configurar una clave de licencia. Sin clave, la aplicación muestra el aviso "Invalid PrimeUI License".

## Decisión

Fijamos las últimas versiones con licencia MIT: `primevue` 4.5, `@primeuix/themes` 2 y `primeicons` 7.

## Consecuencias

- No hace falta cuenta ni clave, y el proyecto se puede compartir sin restricciones.
- No recibiremos las novedades de PrimeVue 5. Si en el futuro se quiere migrar, basta con solicitar la licencia Community y seguir la guía de migración.

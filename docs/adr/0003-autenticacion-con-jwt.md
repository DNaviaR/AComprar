# 3. Autenticación con JWT sin estado

Fecha: 2026-12-23 · Estado: aceptada

## Contexto

Cada usuario debe ver solo sus productos y listas. El frontend es una SPA que habla con la API por HTTP.

## Decisión

- Registro y login propios (`/api/v1/auth/register` y `/login`). Las contraseñas se guardan con BCrypt.
- El login devuelve un token JWT firmado con HS256 que caduca a las 8 horas. El frontend lo envía en la cabecera `Authorization: Bearer ...`.
- La API no guarda sesiones: Spring Security valida la firma del token en cada petición (`oauth2ResourceServer().jwt()`), sin librerías de terceros.
- El id del usuario va en el claim `sub`. Todos los repositorios filtran por dueño, y un recurso de otro usuario responde 404 en lugar de 403 para no revelar que existe.
- La clave de firma se pasa por la variable de entorno `JWT_SECRET`.

## Consecuencias

- No se puede invalidar un token antes de que caduque. Si hiciera falta (por ejemplo, "cerrar sesión en todos los dispositivos"), habría que añadir tokens de refresco o una lista de revocación.
- El token se guarda en `localStorage`, que es vulnerable si la web sufre un ataque XSS. Es un compromiso aceptable para este proyecto; la alternativa más segura es una cookie `HttpOnly`.

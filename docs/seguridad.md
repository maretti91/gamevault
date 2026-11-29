# Política de seguridad de GameVault

Política **cerrada por defecto**: toda ruta no listada se rechaza con `anyRequest().denyAll()`.

## AuthController

| Método | Ruta | Permiso |
|---|---|---|
| POST | `/api/v1/auth/register` | Público |
| POST | `/api/v1/auth/login` | Público |
| GET | `/api/v1/auth/me` | Autenticado |
| POST | `/api/v1/auth/cambiar-password` | Autenticado |

## VideojuegoController

| Método | Ruta | Permiso |
|---|---|---|
| GET | `/api/v1/videojuegos/**` | Público |
| POST | `/api/v1/videojuegos` | ADMIN o MODERADOR |
| PUT | `/api/v1/videojuegos/{id}` | ADMIN o MODERADOR |
| DELETE | `/api/v1/videojuegos/{id}` | ADMIN |
| POST | `/api/v1/videojuegos/descuento/{estudioId}` | ADMIN |
| POST | `/api/v1/videojuegos/incremento/{estudioId}` | ADMIN |
| POST | `/api/v1/videojuegos/{id}/resenas` | Autenticado |

## EstudioController

| Método | Ruta | Permiso | Justificación |
|---|---|---|---|
| GET | `/api/v1/estudios/por-pais` | Autenticado | Va antes de la regla general: gana la primera regla que encaja. |
| GET | `/api/v1/estudios/**` | Público | Consultar el catálogo no expone datos sensibles; mismo criterio que videojuegos. |
| POST | `/api/v1/estudios` | ADMIN | Dar de alta un estudio modifica el catálogo común de todos los usuarios. |
| PUT | `/api/v1/estudios/{id}` | ADMIN | Un USER no debe alterar datos compartidos que ve todo el mundo. |
| DELETE | `/api/v1/estudios/{id}` | ADMIN | Además de borrar el estudio, borra en cascada todos sus videojuegos. |
| POST | `/api/v1/estudios/{id}/ajustar-precio` | ADMIN | Cambia el precio de todos los videojuegos del estudio de una vez. |

## Otras rutas

| Método | Ruta | Permiso | Justificación |
|---|---|---|---|
| GET | `/actuator/info` | Público | Datos de la aplicación (nombre y versión) definidos en `application.yml`. |
| GET | `/actuator/health` | Público | Lo consultan herramientas de monitorización sin token; devuelve el estado (`UP`/`DOWN`) y, con `show-details: always` (configurado en `application.yml`), el estado de cada componente. |
| Todos | `/error` | Público | Despacho interno de errores de Spring Boot. |
| Todos | `/v3/api-docs/**`, `/swagger-ui/**`, `/documentacion` | Público | Documentación de la API. |
| Todos | Cualquier otra ruta | Denegado (`denyAll`) | Política cerrada por defecto. | |
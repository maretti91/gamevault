# GameVault

API REST de un catálogo de videojuegos (estudios, videojuegos y reseñas) hecha con Spring Boot para los módulos
de Acceso a Datos y Programación de Servicios y Procesos de 2.º DAM.

## Tecnologías

- Java 21, Maven (wrapper `./mvnw`), Spring Boot 4.1
- Spring Data JPA con Hibernate y PostgreSQL 18 (columna `jsonb` para las plataformas)
- Consultas derivadas, JPQL con `@Query`, SQL nativo, `UPDATE` con `@Modifying`, Specifications y paginación
- Bean Validation, Lombok, springdoc OpenAPI (Swagger UI, endpoints agrupados con `@Tag`)
- Spring Security con JWT (HS256), usuarios en base de datos, contraseñas con BCrypt y tres roles: `ADMIN`, `MODERADOR` y `USER`
- Actuator (`/actuator/health` y `/actuator/info`)
- Pruebas con JUnit, MockMvc, Mockito y Testcontainers; CI con GitHub Actions

## Configuración

La aplicación se ejecuta con el perfil `dev` (`application-dev.yml`). La URL de la base de datos apunta al
servicio `postgres` del Dev Container.

Los secretos no se suben a Git. Copia `src/main/resources/application-dev-local.yml.example` como
`src/main/resources/application-dev-local.yml` y rellena:

- `gamevault.admin.password`: contraseña del usuario `admin`, que se crea al arrancar si no existe.
- `gamevault.jwt.secret`: secreto para firmar los tokens (32 caracteres o más).

Si ejecutas la aplicación fuera del Dev Container, descomenta en ese fichero la URL con `localhost`.

### Datos que se crean al arrancar

Dos clases `ApplicationRunner` comprueban en cada arranque si existen y, si no, los crean (así no se duplican):

| Clase | Crea |
|---|---|
| `UsuariosSeed` | Usuario `admin` (rol `ADMIN`, contraseña de `gamevault.admin.password`) y usuario `moderador` (rol `MODERADOR`, contraseña `mod12345`) |
| `EstudioSeed` | Estudio `Nintendo` (Japón) |

## Arranque

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

- Swagger UI: `http://localhost:8080/documentacion` (título «GameVault API», versión `v2`; endpoints agrupados en *Videojuegos*, *Estudios* y *Reseñas*)
- Salud: `http://localhost:8080/actuator/health`
- Información: `http://localhost:8080/actuator/info` → `{"app":{"nombre":"GameVault","version":"2.0"}}`

### Datos de ejemplo y procedimiento almacenado

`src/main/resources/data.sql` vacía las tablas y carga 7 estudios y 18 videojuegos. No se ejecuta solo:
lánzalo a mano contra `gamevault_db` (o pon `spring.sql.init.mode: always` un arranque y vuelve a `never`).
Tras cargarlo, reinicia la aplicación para que `EstudioSeed` recree Nintendo.

El endpoint `ajustar-precio` llama a un procedimiento de PostgreSQL que no crea la aplicación. Ejecuta una vez
`docs/ajustar_precio_estudio.sql` en la misma base de datos.

## Endpoints

Todas las rutas empiezan por `/api/v1`.

### Autenticación

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| POST | `/auth/register` | Registra un usuario con rol `USER` | Público |
| POST | `/auth/login` | Devuelve un token JWT (`accessToken`) | Público |
| GET | `/auth/me` | Usuario autenticado y sus roles | Autenticado |
| POST | `/auth/cambiar-password` | Cambia la contraseña del usuario del token (`passwordActual`, `passwordNueva`); 204, o 400 si la actual no coincide | Autenticado |

### Videojuegos

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| GET | `/videojuegos` | Lista paginada con filtros opcionales: `titulo`, `precioMin`, `precioMax`, `estudioId`, `plataforma`, `idAppSwitch`, `fechaDesde` (`2020-01-01`), más `page`, `size` y `sort` | Público |
| GET | `/videojuegos/{id}` | Un videojuego por id | Público |
| GET | `/videojuegos/top` | Los cinco lanzamientos más recientes | Público |
| GET | `/videojuegos/baratos?max=` | Videojuegos con precio menor o igual al máximo, del más barato al más caro | Público |
| GET | `/videojuegos/por-estudio/{estudioId}` | Videojuegos de un estudio por id, del más caro al más barato | Público |
| GET | `/videojuegos/buscar?titulo=` | Búsqueda por parte del título | Público |
| GET | `/videojuegos/por-nombre-de-estudio/{nombre}` | Videojuegos de un estudio por su nombre exacto (JPQL) | Público |
| GET | `/videojuegos/por-plataforma-nativa?plataforma=` | Filtro por plataforma con SQL nativo | Público |
| GET | `/videojuegos/por-idapp-switch-nativo?idApp=` | Filtro por idApp de Switch con SQL nativo | Público |
| GET | `/videojuegos/steam/{idApp}` | Filtro por idApp de Steam con SQL nativo (`->` / `->>` sobre el JSONB) | Público |
| GET | `/videojuegos/{id}/resenas` | Reseñas de un videojuego | Público |
| POST | `/videojuegos` | Crea un videojuego; **409** si ya existe el título (sin distinguir mayúsculas) | ADMIN o MODERADOR |
| PUT | `/videojuegos/{id}` | Actualiza un videojuego | ADMIN o MODERADOR |
| DELETE | `/videojuegos/{id}` | Elimina un videojuego (409 si tiene reseñas) | ADMIN |
| POST | `/videojuegos/descuento/{estudioId}` | Descuento del 10 % a los videojuegos de un estudio | ADMIN |
| POST | `/videojuegos/incremento/{estudioId}` | Aumento del 10 % (`* 1.10`); responde `{"actualizados": n}` | ADMIN |
| POST | `/videojuegos/{id}/resenas` | Crea una reseña (`texto` de 5 a 300 caracteres, `puntuacion` de 1 a 5) | Autenticado |

### Estudios

| Método | Ruta | Descripción | Acceso |
|---|---|---|---|
| GET | `/estudios` | Lista de estudios | Público |
| GET | `/estudios/{id}` | Un estudio por id | Público |
| GET | `/estudios/por-pais?pais=` | Estudios de un país, ordenados por nombre (JPQL) | Autenticado |
| GET | `/estudios/{id}/numero-videojuegos` | `{"estudioId":5,"numeroVideojuegos":6}`; 404 si no existe | Público |
| GET | `/estudios/ranking` | Ranking por número de videojuegos | Público |
| GET | `/estudios/ranking-con-posicion` | Ranking con la posición calculada en SQL nativo | Público |
| POST | `/estudios` | Crea un estudio (el país: 3 a 40 caracteres) | ADMIN |
| PUT | `/estudios/{id}` | Actualiza un estudio | ADMIN |
| DELETE | `/estudios/{id}` | Elimina un estudio y sus videojuegos; responde 204 | ADMIN |
| POST | `/estudios/{id}/ajustar-precio` | Aplica un porcentaje a los precios del estudio (procedimiento almacenado) | ADMIN |

## Errores y seguridad

Todos los errores (validación, recursos inexistentes, 401 y 403) usan el mismo formato `ErrorResponse`
(`timestamp`, `status`, `error`, `message`, `path` y `fields` en las validaciones). La política de acceso
es cerrada por defecto: cualquier ruta no listada se rechaza (`denyAll()`). Está detallada en
[`docs/seguridad.md`](docs/seguridad.md).

Roles: `ADMIN` (todo), `MODERADOR` (crear y modificar videojuegos, no borrar) y `USER` (consultar, reseñar y cambiar su contraseña).

Para llamar a una ruta protegida: haz `POST /auth/login`, copia el `accessToken` y envíalo en la cabecera
`Authorization: Bearer <token>`. En Swagger UI se puede pegar el token en el botón *Authorize*.

## Pruebas

```bash
./mvnw test
```

- `EstudioControllerTest` y `VideojuegoControllerTest`: pruebas de controller con MockMvc y el servicio simulado (`@MockitoBean`, `@WebMvcTest`).
- `VideojuegoApiIntegrationTest` y `GamevaultApplicationTests`: usan Testcontainers y necesitan Docker en marcha.
- El workflow de GitHub Actions (`.github/workflows/ci.yml`) ejecuta solo los `*ControllerTest`.

## Estructura

```
src/main/java/com/maretti/gamevault
├── catalogo     entidades (Estudio, Videojuego, Resena), repositorios, services, controllers,
│                Specifications, EstudioSeed y DTOs
├── config       documentación OpenAPI
├── exception    ErrorResponse y GlobalExceptionHandler
└── seguridad    usuarios, roles, JWT, SecurityConfig, UsuariosSeed y manejadores de 401 y 403
```

Cada método lleva encima un comentario de una línea que explica qué hace; el código de los ejercicios de práctica
lleva el prefijo `EJn ·`.

## Qué se ha añadido en la práctica de repaso

| Ejercicio | Qué es | Dónde está |
|---|---|---|
| EJ1 | Videojuegos baratos (método derivado) | `VideojuegoRepository.findByPrecioLessThanEqualOrderByPrecio` |
| EJ2 | Estudios por país (`@Query` JPQL) | `EstudioRepository.buscarPorPais` |
| EJ3 | Número de videojuegos de un estudio + DTO | `countByEstudioId`, `EstudioConteoDTO` |
| EJ4 | Filtro `fechaDesde` en el listado paginado | `VideojuegoSpecifications.fechaDesdeLanzamiento` |
| EJ5 | Filtro por idApp de Steam (SQL nativo) | `VideojuegoRepository.buscarPorIdAppSteamNativo` |
| EJ6 | Aumento del 10 % (`@Modifying`) | `VideojuegoRepository.aplicarAumento` |
| EJ7 | Validación del país (`@Size`) | `EstudioCreateDTO` |
| EJ8 | 409 si el título ya existe | `existsByTituloIgnoreCase` + `VideojuegoService.create` |
| EJ9 | Entidad `Resena` con su CRUD | `Resena*` |
| EJ10 | Estudio Nintendo al arrancar | `EstudioSeed` |
| EJ11 | Rol `MODERADOR` | `RolUsuario`, `UsuariosSeed`, `SecurityConfig` |
| EJ12 | `/estudios/por-pais` solo con token | `SecurityConfig` (regla antes de la general) |
| EJ13 | Cambiar contraseña | `AuthController.cambiarPassword` |
| EJ14–15 | Tests de controller corregidos y nuevo (`isNoContent`, `getBaratos`) | `src/test/.../catalogo` |
| EJ16 | Título/versión de Swagger y `@Tag` | `OpenApiConfig` y los controllers |
| EJ17 | `/actuator/info` público | `application.yml` + `SecurityConfig` |

---

## Chuleta de examen: «si te piden esto → haz esto»

**Antes de nada:** la ruta se copia **literal** del enunciado · el repository lo decide la **entidad que devuelves** · el 404/409 se lanza en el **service** · cada ruta nueva necesita **su línea** en `SecurityConfig` (si no, cae en `denyAll()`) · lo que sale del service va en **DTO**, nunca la entidad · al terminar, prueba en Swagger.

### Endpoints de consulta

| Si te piden… | Repository | Service | Controller |
|---|---|---|---|
| **Filtrar/ordenar por un campo (método derivado)** | `List<X> findByCampoCondicionOrderByCampo(Tipo v);` | llama al repo + `.stream().map(this::mapToDTO).toList()` | `@GetMapping("/ruta")` + `@RequestParam Tipo v` (mismo nombre que en la URL) |
| **"Con `@Query`" / JOIN / GROUP BY** | `@Query("SELECT e FROM Entidad e WHERE e.campo = :campo ORDER BY e.otro ASC")` + `@Param("campo")` (JPQL: clases y campos de Java) | igual | igual |
| **Contar / datos sueltos (ej. `{estudioId, numero}`)** | `long countByEstudioId(Long id);` | `findById(id).orElseThrow(404)` y `new XDTO(a, b)` | `@GetMapping("/{id}/ruta")` + `@PathVariable Long id` |
| **Valor dentro del JSON (JSONB), SQL nativo** | `@Query(value = "SELECT * FROM videojuego WHERE detalles_plataforma -> 'steam' ->> 'idApp' = :idApp", nativeQuery = true)` | igual | `@GetMapping("/steam/{idApp}")` + `@PathVariable String idApp` |
| **Un filtro nuevo en el listado paginado** | — | una línea `.and(VideojuegoSpecifications.nuevo(filtro.campo()))` (el `;` solo en la última) | no se toca |

Para el filtro nuevo también: **campo en `VideojuegoFiltroDTO`** (si es fecha: `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)`) y **método en `VideojuegoSpecifications`** con guarda `null` → `Specification.unrestricted()`.

**¿Derivado o `@Query`?** Si el enunciado lo dice, eso. Si no: un campo + orden → derivado; JOIN, COUNT o GROUP BY → `@Query`; tocar un JSON → SQL nativo (`nativeQuery = true`).

**Palabras de los métodos derivados (fijas):** `findBy` (lista) · `countBy` (número) · `existsBy` (true/false) · `LessThanEqual` · `GreaterThanEqual` · `Containing` · `IgnoreCase` · `OrderByCampoDesc` · `Top5By…`.

**JSONB:** `->` entra en una clave y devuelve JSON · `->>` devuelve **texto** (por eso el parámetro es `String`). Los nombres de las claves salen del enunciado o de `data.sql`. En JPQL el campo es `detallesPlataforma`; en SQL nativo, `detalles_plataforma`.

### Escribir datos

| Si te piden… | Haz |
|---|---|
| **Subir/bajar precios en masa** | Repository: `@Modifying` + `@Query("UPDATE Videojuego v SET v.precio = v.precio * 1.10 WHERE v.estudio.id = :estudioId")` devolviendo `int`. Service: `@Transactional` (**sin** `readOnly`). Controller: `@PostMapping` + `Map.of("actualizados", n)`. Subir 10 % = `* 1.10`; bajar 10 % = `* 0.90` |
| **Validar un campo** | Anotación en el **DTO** (`@Size(min = 3, max = 40, message = "…")`, `@Min`, `@Max`, `@NotBlank`, `@NotNull`) con el mensaje **literal** del enunciado. El `@Valid` del controller ya la activa |
| **409 si ya existe** | Repository: `boolean existsByTituloIgnoreCase(String t);` · Service, **al principio** de `create`: `if (repo.existsBy…(dto.titulo())) throw new ResponseStatusException(HttpStatus.CONFLICT, "mensaje");` |
| **Entidad nueva con relación** | `@Entity @Table @Getter @Setter` + `@ManyToOne(fetch = LAZY) @JoinColumn(name = "padre_id")` → Repository (`findByPadreIdOrderById`) → `CreateDTO` + `ResponseDTO` → Service (busca el padre, 404 si no) → Controller (`@RequestMapping` con `{padreId}` en la clase) → **una línea** en `SecurityConfig`. Texto largo: `@Column(length = 300)`. **No** pongas `cascade` si no te lo piden (borrar un padre con hijos da 409) |
| **Crear datos al arrancar** | Clase `@Component` que `implements ApplicationRunner` con `run(...)`: `if (!repo.existsByNombre("X")) { crear y save }`. Es el mismo patrón que `UsuariosSeed` |

### Seguridad

| Si te piden… | Haz |
|---|---|
| **Un rol nuevo** | Añadirlo al `enum RolUsuario` · `hasAnyRole("ADMIN", "NUEVO")` en las líneas que correspondan · crear su usuario en `UsuariosSeed` con `passwordEncoder.encode("…")` (nunca en texto plano) |
| **Una ruta solo para ADMIN** | `.requestMatchers(HttpMethod.POST, "/ruta/*").hasRole("ADMIN")` — el `*` sustituye a `{id}` |
| **Una ruta para cualquiera con token** | `.authenticated()` |
| **Una ruta pública** | `.permitAll()` |
| **Hacer privada una ruta que cae dentro de una pública** (`/estudios/**`) | La línea **concreta va ARRIBA** de la general: gana la primera que encaja |
| **Cambiar la contraseña** | `getAuthentication().getName()` → `findByUsername` → `passwordEncoder.matches(actual, guardada)` (no `equals`); si no coincide, 400 · `setPassword(encode(nueva))` · `save` · `ResponseEntity.noContent().build()` (204) |

**401 = no sé quién eres** (sin token o token malo) · **403 = sé quién eres, pero tu rol no puede** · `denyAll()` va **siempre la última**.

### Códigos HTTP

| Código | Constante | Cuándo se usa | Test |
|---|---|---|---|
| 200 | `HttpStatus.OK` | Consulta o actualización correcta | `isOk()` |
| 201 | `HttpStatus.CREATED` | Recurso creado (POST) | `isCreated()` |
| 204 | `HttpStatus.NO_CONTENT` | Correcto y sin cuerpo (DELETE, cambiar contraseña) | `isNoContent()` |
| 400 | `HttpStatus.BAD_REQUEST` | Datos que no pasan la validación o contraseña actual incorrecta | `isBadRequest()` |
| 401 | `HttpStatus.UNAUTHORIZED` | Sin token o token inválido («no sé quién eres») | `isUnauthorized()` |
| 403 | `HttpStatus.FORBIDDEN` | Con token pero sin el rol necesario | `isForbidden()` |
| 404 | `HttpStatus.NOT_FOUND` | El recurso no existe | `isNotFound()` |
| 409 | `HttpStatus.CONFLICT` | Ya existe (título duplicado) o tiene hijos que lo impiden | `isConflict()` |

Lanzar uno: `throw new ResponseStatusException(HttpStatus.CONFLICT, "mensaje");` — el `GlobalExceptionHandler` lo convierte en un `ErrorResponse`.

### Tests, Swagger y Actuator

| Si te piden… | Haz |
|---|---|
| **Arreglar un test que falla** | `.\mvnw.cmd test "-Dtest=NombreTest"` → mira qué esperaba el test y qué documenta y hace la API (`@ApiResponse` y el `return`). Cambia **el que contradice** a la documentación (normalmente el test) |
| **Escribir un test de un endpoint** | 5 partes: `var dto = new …DTO(…)` · `when(service.metodo(…)).thenReturn(…)` · `mockMvc.perform(get("/ruta"))` · `status().isOk()` · `jsonPath("$[0].campo").value("…")` (una **lista** empieza por `$[0]`; un objeto, por `$.`) |
| **Título/versión de Swagger** | `OpenApiConfig`: `.title("…")` y `.version("…")` |
| **Agrupar endpoints en Swagger** | `@Tag(name = "Videojuegos")` encima de la clase del controller |
| **`/actuator/info` público con datos** | `application.yml`: `management.endpoints.web.exposure.include: health,info` · `management.info.env.enabled: true` · bloque `info: app: nombre: …  version: "…"` · `SecurityConfig`: `.requestMatchers(HttpMethod.GET, "/actuator/info").permitAll()` |

### Si algo falla

| Síntoma | Casi seguro |
|---|---|
| Rojo en una llamada a un método | El nombre no coincide con el que escribiste en la otra clase (Ctrl + clic para saltar a él) |
| La app no arranca y menciona un método del repository | Método sin `@Query` y con un nombre que no es derivado, o un campo mal escrito en un derivado |
| Mi endpoint nuevo da 403 con `admin` | Falta su línea en `SecurityConfig` (cae en `denyAll()`) o la ruta no coincide letra por letra |
| `@RequestParam` o `@PathVariable` falla | Llaves en la ruta → `@PathVariable`; después del `?` → `@RequestParam`; el nombre debe coincidir |
| `Project JDK is misconfigured` y todo en rojo | *File → Project Structure → SDKs*: quitar el SDK roto y añadirlo de nuevo |
| Los precios han cambiado tras probar el `UPDATE` | Recargar `data.sql` (`spring.sql.init.mode: never → always → never`) |

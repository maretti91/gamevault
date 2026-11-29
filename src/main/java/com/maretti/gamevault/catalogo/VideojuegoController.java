
package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.VideojuegoCreateDTO;
import com.maretti.gamevault.catalogo.dto.VideojuegoResponseDTO;
import com.maretti.gamevault.catalogo.dto.VideojuegoFiltroDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag; // Agrupa los endpoints en Swagger

import org.springdoc.core.annotations.ParameterObject; // Parámetros en Swagger

import jakarta.validation.Valid; // Valida los DTOs de entrada

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController // Controlador REST
@RequestMapping("/api/v1/videojuegos") // Ruta principal
@Tag(name = "Videojuegos") // EJ16 · Agrupa los endpoints de este controller bajo «Videojuegos» en Swagger
public class VideojuegoController {

    private final VideojuegoService videojuegoService;

    // Inyecta el servicio.
    public VideojuegoController(VideojuegoService videojuegoService) {
        this.videojuegoService = videojuegoService;
    }

    // Lista videojuegos con filtros y paginación.
    @Operation(summary = "Listar videojuegos, con filtros opcionales y paginación")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Página de videojuegos que cumplen los filtros indicados (puede estar vacía)"
            )
    })
    @GetMapping
    public ResponseEntity<Page<VideojuegoResponseDTO>> getAll(
            @ParameterObject @ModelAttribute VideojuegoFiltroDTO filtro,
            @ParameterObject @PageableDefault(size = 5) Pageable pageable
    ) {
        Page<VideojuegoResponseDTO> pagina =
                videojuegoService.findAllPaginated(filtro, pageable);

        return ResponseEntity.ok(pagina); // HTTP 200
    }

    // GET: busca un videojuego por su id (404 si no existe).
    @Operation(summary = "Obtener un videojuego por su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuego encontrado"),
            @ApiResponse(responseCode = "404", description = "Videojuego no encontrado")
    })
    @GetMapping("/{id}") // Busca un videojuego por su identificador
    public ResponseEntity<VideojuegoResponseDTO> getById(
            @PathVariable Long id // Identificador recibido desde la URL
    ) {
        return ResponseEntity.ok(videojuegoService.findById(id)); // Devuelve HTTP 200 y el videojuego
    }





    // Crea un videojuego.
    @Operation(summary = "Crear un videojuego")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Videojuego creado"),
            @ApiResponse(responseCode = "400", description = "Datos no válidos")
    })
    @PostMapping
    public ResponseEntity<VideojuegoResponseDTO> create(
            @Valid @RequestBody VideojuegoCreateDTO dto
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(videojuegoService.create(dto));
    }

    // Actualiza un videojuego.
    @Operation(summary = "Actualizar un videojuego")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuego actualizado"),
            @ApiResponse(responseCode = "404", description = "Videojuego no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VideojuegoResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody VideojuegoCreateDTO dto
    ) {
        return ResponseEntity.ok(videojuegoService.update(id, dto));
    }

    // Elimina un videojuego.
    @Operation(summary = "Eliminar un videojuego")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Videojuego eliminado"),
            @ApiResponse(responseCode = "404", description = "Videojuego no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {
        videojuegoService.delete(id);
        return ResponseEntity.noContent().build(); // HTTP 204
    }



    // GET: busca videojuegos por el nombre exacto de su estudio.
    @Operation(summary = "Listar los videojuegos publicados por un estudio, buscando por su nombre exacto")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Videojuegos del estudio indicado (vacía si no tiene ninguno, o si el nombre no existe)"
            )
    })
    @GetMapping("/por-nombre-de-estudio/{nombre}") // Ruta de búsqueda
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorEstudio(
            @PathVariable String nombre // Nombre recibido desde la URL
    ) {
        return ResponseEntity.ok(videojuegoService.buscarPorEstudio(nombre)); // HTTP 200
    }



    // POST: aplica un descuento del 10 % a los videojuegos de un estudio.
    @Operation(summary = "Aplicar un descuento del 10% a todos los videojuegos de un estudio")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Descuento aplicado; el cuerpo indica cuántos videojuegos se han visto afectados"
            )
    })
    @PostMapping("/descuento/{estudioId}") // Ruta del descuento
    public ResponseEntity<Map<String, Integer>> aplicarDescuento(
            @PathVariable Long estudioId // Identificador del estudio
    ) {

        int actualizados = videojuegoService.aplicarDescuento(estudioId); // Ejecuta el descuento

        return ResponseEntity.ok(
                Map.of("videojuegosActualizados", actualizados) // Devuelve HTTP 200 y la cantidad
        );
    }



    // Filtra videojuegos por plataforma utilizando SQL nativo
    @Operation(summary = "Filtrar videojuegos por plataforma, con SQL nativo (jsonb_exists)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos que tienen esa plataforma en detallesPlataforma")
    })
    @GetMapping("/por-plataforma-nativa")
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorPlataformaNativa(
            @RequestParam String plataforma) {

        return ResponseEntity.ok(
                videojuegoService.buscarPorPlataformaNativo(plataforma)
        ); // Devuelve los videojuegos encontrados
    }


    // Busca videojuegos por el idApp de Switch utilizando SQL nativo
    @Operation(summary = "Filtrar videojuegos por idApp de Switch, con SQL nativo (ruta anidada)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos cuyo detallesPlataforma.switch.idApp coincide exactamente")
    })
    @GetMapping("/por-idapp-switch-nativo") // Endpoint para la búsqueda nativa
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorIdAppSwitchNativo(
            @RequestParam String idApp) {

        return ResponseEntity.ok(
                videojuegoService.buscarPorIdAppSwitchNativo(idApp)
        ); // Devuelve los videojuegos encontrados
    }

    // GET: devuelve los cinco últimos lanzamientos.
    @Operation(summary = "Los cinco videojuegos lanzados más recientemente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Los cinco videojuegos con la fecha de lanzamiento más reciente, del más nuevo al más antiguo")
    })
    @GetMapping("/top") // Ruta: GET /api/v1/videojuegos/top
    public ResponseEntity<List<VideojuegoResponseDTO>> getTopNovedades() {
        return ResponseEntity.ok(videojuegoService.getTopNovedades()); // HTTP 200
    }

    // GET: lista los videojuegos de un estudio, buscando por su id.
    @Operation(summary = "Listar los videojuegos de un estudio por su id, del más caro al más barato")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos del estudio (lista vacía si no tiene ninguno o el id no existe)")
    })
    @GetMapping("/por-estudio/{estudioId}") // Ruta: GET /api/v1/videojuegos/por-estudio/1
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorEstudioId(
            @PathVariable Long estudioId // Identificador del estudio recibido desde la URL
    ) {
        return ResponseEntity.ok(videojuegoService.buscarPorEstudioId(estudioId)); // HTTP 200
    }

    // GET: busca videojuegos por una parte del título.
    @Operation(summary = "Buscar videojuegos cuyo título contiene un texto, sin distinguir mayúsculas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos cuyo título contiene el texto (lista vacía si no hay coincidencias)")
    })
    @GetMapping("/buscar") // Ruta: GET /api/v1/videojuegos/buscar?titulo=hades
    public ResponseEntity<List<VideojuegoResponseDTO>> buscarPorTitulo(
            @RequestParam String titulo // Texto que debe contener el título
    ) {
        return ResponseEntity.ok(videojuegoService.buscarPorTitulo(titulo)); // HTTP 200
    }

    // EJ1 · GET: lista los videojuegos con precio menor o igual que el máximo, del más barato al más caro.
    @Operation(summary = "Listar los videojuegos con precio menor o igual al máximo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos cuyo precio es igual o menor al máximo")
    })
    @GetMapping("/baratos") // Ruta: GET /api/v1/videojuegos/baratos?max=10
    public ResponseEntity<List<VideojuegoResponseDTO>> getBaratos(
            @RequestParam BigDecimal max // Precio máximo recibido en la URL (después del ?)
    ) {
        return ResponseEntity.ok(videojuegoService.buscarBaratos(max)); // HTTP 200
    }

    // EJ5 · GET: busca videojuegos por el idApp de Steam, con SQL nativo.
    @Operation(summary = "Filtrar videojuegos por idApp de Steam, con SQL nativo (ruta anidada)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Videojuegos cuyo detallesPlataforma.steam.idApp coincide exactamente")
    })
    @GetMapping("/steam/{idApp}") // Ruta: GET /api/v1/videojuegos/steam/1145360
    public ResponseEntity<List<VideojuegoResponseDTO>> getPorIdAppSteamNativo(
            @PathVariable String idApp // idApp recibido dentro de la ruta
    ) {
        return ResponseEntity.ok(videojuegoService.buscarPorIdAppSteamNativo(idApp)); // HTTP 200
    }

    // EJ6 · POST: sube un 10 % el precio de los videojuegos de un estudio. Solo ADMIN.
    @Operation(summary = "Aplicar un aumento del 10% a todos los videojuegos de un estudio")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Aumento aplicado; el cuerpo indica cuántos videojuegos se han visto afectados"
            )
    })
    @PostMapping("/incremento/{estudioId}") // Ruta: POST /api/v1/videojuegos/incremento/4
    public ResponseEntity<Map<String, Integer>> aplicarAumento(
            @PathVariable Long estudioId // Identificador del estudio recibido desde la URL
    ) {
        int actualizados = videojuegoService.aplicarAumento(estudioId); // Videojuegos modificados

        return ResponseEntity.ok(
                Map.of("actualizados", actualizados) // Devuelve {"actualizados": n}
        );
    }

}

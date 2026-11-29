

package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag; // Agrupa los endpoints en Swagger

import jakarta.validation.Valid; // Activa las validaciones

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Controlador REST
@RequestMapping("/api/v1/estudios") // Ruta principal
@Tag(name = "Estudios") // EJ16 · Agrupa los endpoints de este controller bajo «Estudios» en Swagger
public class EstudioController {

    private final EstudioService estudioService;

    // Inyecta el servicio.
    public EstudioController(EstudioService estudioService) {
        this.estudioService = estudioService;
    }

    // GET: lista todos los estudios.
    @Operation(summary = "Listar todos los estudios")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de estudios (puede estar vacía)")
    })
    @GetMapping
    public ResponseEntity<List<EstudioResponseDTO>> getAll() {
        return ResponseEntity.ok(estudioService.findAll());
    }

    // GET: busca un estudio por su id.
    @Operation(summary = "Obtener un estudio por su id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudio encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe ningún estudio con ese id")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EstudioResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(estudioService.findById(id));
    }

    // POST: crea un estudio.
    @Operation(summary = "Crear un estudio nuevo")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Estudio creado correctamente"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones")
    })
    @PostMapping
    public ResponseEntity<EstudioResponseDTO> create(
            @Valid @RequestBody EstudioCreateDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(estudioService.create(dto));
    }

    // PUT: actualiza un estudio existente.
    @Operation(summary = "Actualizar un estudio existente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudio actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "El cuerpo de la petición no supera las validaciones"),
            @ApiResponse(responseCode = "404", description = "No existe ningún estudio con ese id")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EstudioResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EstudioCreateDTO dto) {

        return ResponseEntity.ok(estudioService.update(id, dto));
    }

    // DELETE: elimina un estudio.
    @Operation(summary = "Borrar un estudio")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Estudio borrado correctamente"),
            @ApiResponse(responseCode = "404", description = "No existe ningún estudio con ese id")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        estudioService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // Ajusta los precios de los videojuegos de un estudio.
    @Operation(summary = "Ajustar el precio de los videojuegos de un estudio")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Precios ajustados correctamente"),
            @ApiResponse(responseCode = "400", description = "Porcentaje inválido"),
            @ApiResponse(responseCode = "404", description = "Estudio no encontrado")
    })
    @PostMapping("/{id}/ajustar-precio")
    public ResponseEntity<Void> ajustarPrecio(
            @PathVariable Long id,
            @Valid @RequestBody AjustePrecioDTO dto) {

        estudioService.ajustarPrecio(id, dto.porcentaje()); // Ejecuta el ajuste
        return ResponseEntity.noContent().build(); // HTTP 204
    }


    // GET: devuelve el ranking de estudios por número de videojuegos
    @Operation(summary = "Ranking de estudios por número de videojuegos publicados")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Ranking completo, ordenado de más a menos videojuegos"
            )
    })
    @GetMapping("/ranking") // Ruta: GET /api/v1/estudios/ranking
    public ResponseEntity<List<EstudioRankingDTO>> getRanking() {

        return ResponseEntity.ok(estudioService.obtenerRanking()); // Devuelve HTTP 200
    }



    // GET: devuelve el ranking de estudios con su posición numérica.
    @Operation(summary = "Ranking de estudios con su posición numérica")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Ranking completo, con la posición de cada estudio ya calculada"
            )
    })
    @GetMapping("/ranking-con-posicion") // Ruta del nuevo endpoint
    public ResponseEntity<List<EstudioRankingConPosicionDTO>> getRankingConPosicion() {

        // Obtiene el ranking desde el Service y devuelve HTTP 200.
        return ResponseEntity.ok(estudioService.obtenerRankingConPosicion());
    }

    // EJ2 · GET: lista los estudios de un país, ordenados por nombre. Exige estar autenticado (EJ12).
    @Operation(summary = "Listar los estudios de un país, ordenados por nombre")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudios del país (lista vacía si no hay ninguno)"),
            @ApiResponse(responseCode = "401", description = "No autenticado (token ausente o inválido)")
    })
    @GetMapping("/por-pais") // Ruta: GET /api/v1/estudios/por-pais?pais=Estados Unidos
    public ResponseEntity<List<EstudioResponseDTO>> getBuscarPorPais(
            @RequestParam String pais // País recibido en la URL (después del ?)
    ) {
        return ResponseEntity.ok(estudioService.buscarPorPais(pais)); // HTTP 200
    }

    // EJ3 · GET: devuelve cuántos videojuegos tiene un estudio.
    @Operation(summary = "Número de videojuegos de un estudio")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estudio encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe ningún estudio con ese id")
    })
    @GetMapping("/{id}/numero-videojuegos") // Ruta: GET /api/v1/estudios/5/numero-videojuegos
    public ResponseEntity<EstudioConteoDTO> getNumeroVideojuegos(
            @PathVariable Long id // Identificador del estudio recibido desde la URL
    ) {
        return ResponseEntity.ok(estudioService.obtenerConteoPorEstudio(id)); // HTTP 200
    }

}



package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.EstudioConteoDTO;
import com.maretti.gamevault.catalogo.dto.EstudioCreateDTO;
import com.maretti.gamevault.catalogo.dto.EstudioRankingConPosicionDTO;
import com.maretti.gamevault.catalogo.dto.EstudioRankingDTO;
import com.maretti.gamevault.catalogo.dto.EstudioResponseDTO;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate; // Ejecuta SQL desde Java
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal; // Porcentajes decimales
import java.util.List;

@Service // Servicio de Spring
public class EstudioService {

    private final EstudioRepository estudioRepository;
    private final JdbcTemplate jdbcTemplate; // Acceso SQL directo
    private final VideojuegoRepository videojuegoRepository; // EJ3 · Cuenta los videojuegos de un estudio

    // Inyecta las dependencias del servicio.
    public EstudioService(
            EstudioRepository estudioRepository,
            JdbcTemplate jdbcTemplate,
            VideojuegoRepository videojuegoRepository
    ) {
        this.estudioRepository = estudioRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.videojuegoRepository = videojuegoRepository;
    }

    // Consulta todos los estudios.
    @Transactional(readOnly = true)
    public List<EstudioResponseDTO> findAll() {
        return estudioRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // Consulta un estudio por su identificador.
    @Transactional(readOnly = true)
    public EstudioResponseDTO findById(Long id) {
        return estudioRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));
    }

    // Crea un estudio.
    @Transactional
    public EstudioResponseDTO create(EstudioCreateDTO dto) {

        Estudio estudio = new Estudio();

        estudio.setNombre(dto.nombre());
        estudio.setPais(dto.pais());

        Estudio guardado = estudioRepository.save(estudio);

        return mapToDTO(guardado);
    }

    // Actualiza un estudio existente.
    @Transactional
    public EstudioResponseDTO update(Long id, EstudioCreateDTO dto) {

        Estudio estudio = estudioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        estudio.setNombre(dto.nombre());
        estudio.setPais(dto.pais());

        Estudio guardado = estudioRepository.save(estudio);

        return mapToDTO(guardado);
    }

    // Elimina un estudio existente.
    @Transactional
    public void delete(Long id) {

        Estudio estudio = estudioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        estudioRepository.delete(estudio);
    }

    // Ajusta el precio de los videojuegos de un estudio.
    @Transactional
    public void ajustarPrecio(Long estudioId, BigDecimal porcentaje) {

        // Comprueba que el estudio existe.
        if (!estudioRepository.existsById(estudioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Estudio no encontrado");
        }

        // Ejecuta el procedimiento almacenado de PostgreSQL.
        jdbcTemplate.update(
                "CALL ajustar_precio_estudio(?, ?)",
                estudioId,
                porcentaje
        );
    }

    // Convierte la entidad Estudio en un DTO de respuesta.
    private EstudioResponseDTO mapToDTO(Estudio e) {
        return new EstudioResponseDTO(
                e.getId(),
                e.getNombre(),
                e.getPais()
        );
    }


    // Obtiene los estudios ordenados por número de videojuegos.
    @Transactional(readOnly = true)
    public List<EstudioRankingDTO> obtenerRanking() {

        return estudioRepository.rankingPorNumeroDeVideojuegos()
                .stream() // Recorre los estudios obtenidos
                .map(e -> new EstudioRankingDTO(
                        e.getNombre(),             // Nombre del estudio
                        e.getVideojuegos().size()   // Cantidad de videojuegos
                ))
                .toList(); // Devuelve el ranking como una lista
    }


    // Obtiene el ranking de estudios con su posición numérica.
    @Transactional(readOnly = true)
    public List<EstudioRankingConPosicionDTO> obtenerRankingConPosicion() {

        return estudioRepository.rankingConPosicion()
                .stream() // Recorre las filas devueltas por PostgreSQL
                .map(fila -> new EstudioRankingConPosicionDTO(
                        (String) fila[0],                    // Nombre del estudio
                        ((Number) fila[1]).intValue(),      // Número de videojuegos
                        ((Number) fila[2]).intValue()       // Posición en el ranking
                ))
                .toList(); // Devuelve la lista de DTOs
    }

    // EJ2 · Busca los estudios de un país, ordenados por nombre, y los convierte a DTO.
    @Transactional(readOnly = true)
    public List<EstudioResponseDTO> buscarPorPais(String pais) {

        return estudioRepository.buscarPorPais(pais)
                .stream()           // Recorre los estudios encontrados
                .map(this::mapToDTO) // Convierte cada entidad en su DTO de respuesta
                .toList();          // Devuelve la lista de resultados
    }

    // EJ3 · Devuelve cuántos videojuegos tiene un estudio; lanza 404 si el estudio no existe.
    @Transactional(readOnly = true)
    public EstudioConteoDTO obtenerConteoPorEstudio(Long id) {

        // Comprueba que el estudio existe.
        estudioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        // Devuelve el id del estudio y su número de videojuegos.
        return new EstudioConteoDTO(id, videojuegoRepository.countByEstudioId(id));
    }

}

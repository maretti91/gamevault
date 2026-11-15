
package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.VideojuegoCreateDTO;
import com.maretti.gamevault.catalogo.dto.VideojuegoResponseDTO;
import com.maretti.gamevault.catalogo.dto.VideojuegoFiltroDTO;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

@Service // Servicio que contiene la lógica de negocio
public class VideojuegoService {

    private final VideojuegoRepository videojuegoRepository;
    private final EstudioRepository estudioRepository;

    // Inyecta los repositorios.
    public VideojuegoService(
            VideojuegoRepository videojuegoRepository,
            EstudioRepository estudioRepository
    ) {
        this.videojuegoRepository = videojuegoRepository;
        this.estudioRepository = estudioRepository;
    }

    // Busca un videojuego por su ID.
    @Transactional(readOnly = true)
    public VideojuegoResponseDTO findById(Long id) {
        return videojuegoRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Videojuego no encontrado"));
    }

    // Crea un videojuego.
    @Transactional
    public VideojuegoResponseDTO create(VideojuegoCreateDTO dto) {

        Estudio estudio = estudioRepository.findById(dto.estudioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        Videojuego videojuego = new Videojuego();

        videojuego.setTitulo(dto.titulo());
        videojuego.setPrecio(dto.precio());
        videojuego.setFechaLanzamiento(dto.fechaLanzamiento());
        videojuego.setEstudio(estudio);
        videojuego.setDetallesPlataforma(dto.detallesPlataforma()); // NUEVO: guarda el JSON de las plataformas

        Videojuego guardado = videojuegoRepository.save(videojuego);

        return mapToDTO(guardado);
    }

    // Actualiza un videojuego existente.
    @Transactional
    public VideojuegoResponseDTO update(Long id, VideojuegoCreateDTO dto) {

        Videojuego videojuego = videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Videojuego no encontrado"));

        Estudio estudio = estudioRepository.findById(dto.estudioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        videojuego.setTitulo(dto.titulo());
        videojuego.setPrecio(dto.precio());
        videojuego.setFechaLanzamiento(dto.fechaLanzamiento());
        videojuego.setEstudio(estudio);
        videojuego.setDetallesPlataforma(dto.detallesPlataforma()); // NUEVO: reemplaza el JSON anterior

        Videojuego guardado = videojuegoRepository.save(videojuego);

        return mapToDTO(guardado);
    }

    // Elimina un videojuego.
    @Transactional
    public void delete(Long id) {

        Videojuego videojuego = videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Videojuego no encontrado"));

        videojuegoRepository.delete(videojuego);
    }

    // Convierte una entidad Videojuego en su DTO de respuesta.
    private VideojuegoResponseDTO mapToDTO(Videojuego v) {
        return new VideojuegoResponseDTO(
                v.getId(),
                v.getTitulo(),
                v.getPrecio(),
                v.getFechaLanzamiento(),
                v.getEstudio().getNombre(),
                v.getDetallesPlataforma() // NUEVO: incluye las plataformas en la respuesta
        );
    }

    // Busca videojuegos aplicando filtros y paginación.
    @Transactional(readOnly = true)
    public Page<VideojuegoResponseDTO> findAllPaginated(
            VideojuegoFiltroDTO filtro,
            Pageable pageable
    ) {


// Combina los seis filtros con AND.
        Specification<Videojuego> specification =
                VideojuegoSpecifications.tituloContiene(filtro.titulo())
                        .and(VideojuegoSpecifications.precioMayorOIgualA(filtro.precioMin()))
                        .and(VideojuegoSpecifications.precioMenorOIgualA(filtro.precioMax()))
                        .and(VideojuegoSpecifications.perteneceAlEstudio(filtro.estudioId()))
                        .and(VideojuegoSpecifications.disponibleEnPlataforma(filtro.plataforma()))
                        .and(VideojuegoSpecifications.conIdAppSwitch(filtro.idAppSwitch())); // NUEVO: filtro por idApp de Switch


        // Ejecuta la consulta filtrada y paginada.
        Page<Videojuego> pagina =
                videojuegoRepository.findAll(specification, pageable);

        // Convierte los resultados a DTO conservando la paginación.
        return pagina.map(this::mapToDTO);
    }

    // Busca videojuegos por el nombre exacto de su estudio.
    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorEstudio(String nombreEstudio) {

        return videojuegoRepository.buscarPorNombreDeEstudio(nombreEstudio)
                .stream()              // Recorre los videojuegos encontrados
                .map(this::mapToDTO)    // Convierte cada entidad en un DTO
                .toList();             // Devuelve la lista de resultados
    }

    // Aplica un descuento del 10 % a todos los videojuegos de un estudio.
    @Transactional // Permite modificar los datos dentro de una transacción
    public int aplicarDescuento(Long estudioId) {

        // Ejecuta el UPDATE y devuelve la cantidad de videojuegos modificados.
        return videojuegoRepository.aplicarDescuento(estudioId);
    }



    // Busca videojuegos por plataforma mediante una consulta SQL nativa
    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorPlataformaNativo(String plataforma) {

        return videojuegoRepository.buscarPorPlataformaNativo(plataforma)
                .stream()           // Recorre los videojuegos encontrados
                .map(this::mapToDTO) // Convierte cada entidad en un DTO
                .toList();          // Devuelve la lista de resultados
    }


    // Busca videojuegos por el idApp de Switch mediante SQL nativo
    @Transactional(readOnly = true)
    public List<VideojuegoResponseDTO> buscarPorIdAppSwitchNativo(String idApp) {

        return videojuegoRepository.buscarPorIdAppSwitchNativo(idApp)
                .stream()           // Recorre los videojuegos encontrados
                .map(this::mapToDTO) // Convierte cada entidad en su DTO de respuesta
                .toList();          // Devuelve la lista de resultados
    }

}

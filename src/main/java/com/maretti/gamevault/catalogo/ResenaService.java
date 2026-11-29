package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.ResenaCreateDTO;
import com.maretti.gamevault.catalogo.dto.ResenaResponseDTO;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ResenaService {

    private final ResenaRepository resenaRepository;
    private final VideojuegoRepository videojuegoRepository;

    // Inyecta los repositorios que necesita el servicio de reseñas.
    public ResenaService(
            ResenaRepository resenaRepository,
            VideojuegoRepository videojuegoRepository
    ) {
        this.resenaRepository = resenaRepository;
        this.videojuegoRepository = videojuegoRepository;
    }

    // EJ9 · Crea una reseña para un videojuego: 404 si el videojuego no existe; si existe, guarda y devuelve el DTO.
    @Transactional
    public ResenaResponseDTO crear(Long videojuegoId, ResenaCreateDTO dto) {

        Videojuego videojuego = videojuegoRepository.findById(videojuegoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Videojuego no encontrado"));

        Resena resena = new Resena();

        resena.setTexto(dto.texto());
        resena.setPuntuacion(dto.puntuacion());
        resena.setVideojuego(videojuego);

        Resena guardada = resenaRepository.save(resena);

        return mapToDTO(guardada);
    }

    // EJ9 · Lista las reseñas de un videojuego ordenadas por id: 404 si el videojuego no existe.
    @Transactional(readOnly = true)
    public List<ResenaResponseDTO> listar(Long videojuegoId) {

        if (!videojuegoRepository.existsById(videojuegoId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Videojuego no encontrado");
        }

        return resenaRepository.findByVideojuegoIdOrderById(videojuegoId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // Convierte la entidad Resena en su DTO de respuesta (el videojuego sale como su título).
    private ResenaResponseDTO mapToDTO(Resena r) {
        return new ResenaResponseDTO(
                r.getId(),
                r.getTexto(),
                r.getPuntuacion(),
                r.getVideojuego().getTitulo()
        );
    }
}


package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.EstudioCreateDTO;
import com.maretti.gamevault.catalogo.dto.EstudioResponseDTO;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EstudioService {

    private final EstudioRepository estudioRepository;

    public EstudioService(EstudioRepository estudioRepository) {
        this.estudioRepository = estudioRepository;
    }

    @Transactional(readOnly = true)
    public List<EstudioResponseDTO> findAll() {
        return estudioRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EstudioResponseDTO findById(Long id) {
        return estudioRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));
    }

    @Transactional
    public EstudioResponseDTO create(EstudioCreateDTO dto) {

        Estudio estudio = new Estudio();

        estudio.setNombre(dto.nombre());
        estudio.setPais(dto.pais());

        Estudio guardado = estudioRepository.save(estudio);

        return mapToDTO(guardado);
    }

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

    @Transactional
    public void delete(Long id) {

        Estudio estudio = estudioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Estudio no encontrado"));

        estudioRepository.delete(estudio);
    }

    private EstudioResponseDTO mapToDTO(Estudio e) {
        return new EstudioResponseDTO(
                e.getId(),
                e.getNombre(),
                e.getPais()
        );
    }
}

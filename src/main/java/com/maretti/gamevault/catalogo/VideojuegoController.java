package com.maretti.gamevault.catalogo;

import com.maretti.gamevault.catalogo.dto.VideojuegoResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.maretti.gamevault.catalogo.dto.VideojuegoCreateDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/videojuegos")
@RequiredArgsConstructor
public class VideojuegoController {
    private final VideojuegoService videojuegoService;

    @DeleteMapping("/{id}")
public ResponseEntity<Void> delete(@PathVariable Long id) {
    videojuegoService.delete(id);
    return ResponseEntity.noContent().build();
}


    @PutMapping("/{id}")
public ResponseEntity<VideojuegoResponseDTO> update(
        @PathVariable Long id,
        @Valid @RequestBody VideojuegoCreateDTO dto) {

    return ResponseEntity.ok(videojuegoService.update(id, dto));
}

    @GetMapping("/{id}")
    public ResponseEntity<VideojuegoResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(videojuegoService.findById(id));
    }

    @GetMapping
public ResponseEntity<List<VideojuegoResponseDTO>> getAll() {
    return ResponseEntity.ok(videojuegoService.findAll());
}

@PostMapping
public ResponseEntity<VideojuegoResponseDTO> create(
        @Valid @RequestBody VideojuegoCreateDTO dto) {

    return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(videojuegoService.create(dto));
}
}
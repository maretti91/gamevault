package com.maretti.gamevault.catalogo;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// EJ10 · Se ejecuta sola al arrancar la aplicación: crea el estudio Nintendo (Japón) si todavía no existe.
@Component                                   // Spring la detecta y la crea
@RequiredArgsConstructor                     // genera el constructor que inyecta el repository
public class EstudioSeed implements ApplicationRunner {   // "ejecútame al arrancar"

    private final EstudioRepository estudioRepository;

    // Se ejecuta al arrancar la aplicación y crea los datos iniciales si todavía no existen.
    @Override
    public void run(ApplicationArguments args) {

        // Solo se crea si NO existe (el '!'), así al arrancar varias veces no se duplica.
        if (!estudioRepository.existsByNombre("Nintendo")) {

            Estudio estudio = new Estudio();
            estudio.setNombre("Nintendo");
            estudio.setPais("Japón");

            estudioRepository.save(estudio);
        }
    }
}

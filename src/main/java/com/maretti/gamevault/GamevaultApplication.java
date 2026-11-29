
package com.maretti.gamevault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // Activa la configuración automática de Spring Boot
public class GamevaultApplication {

	// Punto de entrada de la aplicación.
	public static void main(String[] args) {
		SpringApplication.run(GamevaultApplication.class, args); // Inicia Spring Boot
	}
}

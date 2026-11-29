package com.maretti.gamevault.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration // Configura la documentación OpenAPI
public class OpenApiConfig {

    @Bean // Define la información y la seguridad de Swagger
    public OpenAPI gamevaultOpenAPI() {

        final String esquema = "bearerAuth"; // Nombre del esquema JWT

        return new OpenAPI()
                .info(new Info()
                        .title("GameVault API") // Título de la API
                        .version("v2") // Versión
                        .description("API de mi propio GameVault, curso 2026/2027."))

                // Define la autenticación mediante JWT
                .components(new Components()
                        .addSecuritySchemes(esquema, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP) // Autenticación HTTP
                                .scheme("bearer") // Utiliza tokens Bearer
                                .bearerFormat("JWT"))) // Formato del token

                // Aplica el esquema de seguridad a la documentación
                .addSecurityItem(new SecurityRequirement().addList(esquema));
    }
}

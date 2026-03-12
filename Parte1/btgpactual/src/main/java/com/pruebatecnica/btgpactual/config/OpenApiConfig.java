package com.pruebatecnica.btgpactual.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BTG Pactual - Fondos de Inversión API")
                        .version("1.0.0")
                        .description("API REST para gestión de fondos de inversión. "
                                + "Permite a los clientes suscribirse, cancelar y consultar fondos "
                                + "con notificaciones por email o SMS.")
                        .contact(new Contact()
                                .name("BTG Pactual")
                                .email("soporte@btgpactual.com")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Ingrese el token JWT obtenido en /api/auth/login")));
    }
}

package com.tpi.logistica.flota.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flotaServiceAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flota Service API")
                        .description("API REST para gestión de camiones, estados y tarifas")
                        .version("v1.0")
                        .contact(new Contact()
                                .name("TPI Backend G87")
                                .email("support@tpi-logistica.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server().url("http://localhost:8084").description("Servidor Local"),
                        new Server().url("http://localhost:8088").description("Gateway")
                ));
    }
}

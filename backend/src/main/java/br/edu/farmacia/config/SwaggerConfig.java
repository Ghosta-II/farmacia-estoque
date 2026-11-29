package br.edu.farmacia.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// Põe o botão "Authorize" na página do Swagger: o token é colado uma vez
// e vai no cabeçalho Authorization de todos os pedidos feitos pela página.
@Configuration
@OpenAPIDefinition(
    info = @Info(title = "Farmácia hospitalar: controle de estoque", version = "1.0"),
    security = @SecurityRequirement(name = "token"))
@SecurityScheme(
    name = "token",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT")
public class SwaggerConfig {}

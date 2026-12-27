package tn.epi.ruchepro.visite.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Ajoute le bouton « Authorize » à Swagger, pour tester les routes protégées avec un JWT. */
@Configuration
@OpenAPIDefinition(info = @Info(title = "RuchePro : visite-service", version = "1.0.0"))
@SecurityScheme(name = "jwt", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}

package dev.francescovicidomini.npl_backend.api.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(info = @Info(title = "NPL Backend API", version = "0.0.1", description = "API documentation for the NPL Backend"))
public class OpenApiConfig {

}

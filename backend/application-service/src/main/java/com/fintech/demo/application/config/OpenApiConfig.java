package com.fintech.demo.application.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import io.swagger.v3.parser.core.models.ParseOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * OpenAPI configuration that loads API specification from YAML file
 */
@Configuration
public class OpenApiConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(OpenApiConfig.class);
    
    @Bean
    public OpenAPI customOpenAPI() {
        try {
            ClassPathResource resource = new ClassPathResource("openapi/application-service-api.yml");
            
            // Read YAML content from InputStream (works in JAR and IDE)
            String yamlContent;
            try (InputStream inputStream = resource.getInputStream()) {
                yamlContent = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
            
            ParseOptions parseOptions = new ParseOptions();
            parseOptions.setResolve(true);
            parseOptions.setResolveFully(true);
            
            OpenAPI openAPI = new OpenAPIV3Parser().readContents(yamlContent, null, parseOptions).getOpenAPI();
            
            if (openAPI != null) {
                logger.info("Successfully loaded OpenAPI specification from YAML file");
                logger.info("API Title: {}", openAPI.getInfo().getTitle());
                logger.info("API Version: {}", openAPI.getInfo().getVersion());
                logger.info("Number of paths: {}", openAPI.getPaths().size());
            } else {
                logger.error("Failed to parse OpenAPI YAML specification");
            }
            
            return openAPI;
            
        } catch (IOException e) {
            logger.error("Error loading OpenAPI specification file", e);
            throw new RuntimeException("Failed to load OpenAPI specification", e);
        }
    }
}

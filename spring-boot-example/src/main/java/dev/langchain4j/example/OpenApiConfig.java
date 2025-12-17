package dev.langchain4j.example;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI springBootExampleOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("LangChain4j Spring Boot Example API")
                        .description("Demo application for LangChain4j integration with Spring Boot")
                        .version("v1.0.0"));
    }
}


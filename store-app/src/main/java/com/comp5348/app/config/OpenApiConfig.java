package com.comp5348.app.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI storeAppOpenAPI() {
        Server localServer = new Server();
        localServer.setUrl("http://localhost:8080/store-app");
        localServer.setDescription("Local Development Server");

        Contact contact = new Contact();
        contact.setName("Tutorial 12 - Group 01 Team");

        Info info = new Info()
                .title("COMP5348 Store Application API")
                .version("1.0.0")
                .description("RESTful API documentation for the Enterprise Store Application group assignment.")
                .contact(contact);

        return new OpenAPI()
                .info(info)
                .servers(List.of(localServer));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("store-app-api")
                .pathsToMatch("/api/**")
                .build();
    }
}

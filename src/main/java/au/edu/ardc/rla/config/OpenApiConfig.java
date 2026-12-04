package au.edu.ardc.rla.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${app.name:RLA Portal Service}")
    private String apiTitle;

    @Value("${app.version:1.0}")
    private String apiVersion;

    @Value("${app.description:Research Link Australia - Portal (Development)}")
    private String apiDescription;

    @Value("${app.url:/}")
    private String serverURL;

    @Value("${app.environment:Local}")
    private String serverDescription;

    @Value("${app.contact-email:services@ardc.edu.au}")
    private String contactEmail;

    @Value("${app.contact-name:ARDC}")
    private String contactName;

    @Value("${app.contact-url:http://researchlink.ardc.edu.au}")
    private String contactUrl;

    @Value("${springdoc.packages-to-scan:au.edu.ardc.rla.controller}")
    private String packagesToScan;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title(apiTitle)
                        .version(apiVersion)
                        .description(apiDescription)
                        .contact(new Contact()
                                .name(contactName)
                                .email(contactEmail)
                                .url(contactUrl)))
                .addServersItem(new Server().url(serverURL).description(serverDescription))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("public")
                .packagesToScan(packagesToScan)
                .build();
    }
}

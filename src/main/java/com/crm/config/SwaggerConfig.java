package com.crm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;

@Configuration
public class SwaggerConfig {

//    @Bean
//    public OpenAPI customOpenAPI() {
//        final String securitySchemeName = "bearerAuth";
//
//        return new OpenAPI()
//                .info(new Info()
//                        .title("My API")
//                        .version("1.0")
//                        .description("Spring Boot JWT Swagger"))
//                
//                // 🔐 Add global security requirement
//                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
//
//                // 🔐 Define security scheme
//                .components(new io.swagger.v3.oas.models.Components()
//                        .addSecuritySchemes(securitySchemeName,
//                                new SecurityScheme()
//                                        .name(securitySchemeName)
//                                        .type(SecurityScheme.Type.HTTP)
//                                        .scheme("bearer")
//                                        .bearerFormat("JWT")
//                        )
//                );
//    }
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("My API")
                        .version("1.0")
                        .description("Spring Boot JWT Swagger"))

                // 🔥 ADD THIS (IMPORTANT)
//                .servers(List.of(
//                    new Server().url("https://uatdms.healncare.in/crm")
//                ))
                .servers(List.of(
//                        new Server()
//                                .url("http://localhost:9090")
//                                .description("Local Server"),

                        new Server()
                                .url("https://uatdms.healncare.in/crm-api")
                                .description("Production Server")
                ))

                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                );
    }
}
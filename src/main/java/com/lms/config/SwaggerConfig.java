package com.lms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String DESCRIPTION = """
            Learning Management System REST API with JWT authentication and role-based access \
            (ADMIN, TEACHER, STUDENT).

            **Try it out**
            1. `POST /api/auth/login` with a demo account:
               - Teacher: `teacher@learngrid.dev` / `demo1234`
               - Student: `student@learngrid.dev` / `demo1234`
            2. Copy the returned token, click **Authorize**, and paste it.
            3. Call the course and enrollment endpoints.

            You can also register your own STUDENT or TEACHER account with `POST /api/auth/register`.
            """;

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()
                .info(
                        new Info()
                                .title("LearnGrid API")
                                .version("1.0")
                                .description(DESCRIPTION)
                                .contact(new Contact()
                                        .name("Vipul Shukla")
                                        .url("https://github.com/vipul080/LearnGrid-API"))
                )
                .addSecurityItem(
                        new SecurityRequirement()
                                .addList("bearerAuth")
                )
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .name("bearerAuth")
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                );
    }
}

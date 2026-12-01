package com.workouthub.common.config;

import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;

/**
 * Swagger UI at {@code /swagger-ui.html}, raw spec at {@code /v3/api-docs}.
 * The definition dropdown (top right) switches between one group per module.
 */
@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

    static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    OpenAPI workoutHubOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("WorkoutHub API")
                        .version("v1")
                        .description("""
                                Backend for the WorkoutHub mobile app, web app and coach dashboard.

                                **Try it:** click *Authorize*, log in as a demo user (dev profile), then use \
                                *Try it out* on any endpoint. Errors use RFC 9457 Problem Details with a stable `code`."""))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Paste an access_token from /api/v1/auth/login.")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }

    /**
     * The app serialises JSON in snake_case (Jackson 3, see application.yml), but swagger-core
     * builds schemas with its own Jackson 2 mapper. Give it the same naming strategy so the
     * documented field names match the real ones.
     */
    @Bean
    ModelResolver snakeCaseModelResolver() {
        return new ModelResolver(Json.mapper().copy().setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE));
    }

    @Bean
    GroupedOpenApi allApi() {
        return GroupedOpenApi.builder().group("0-all").displayName("All endpoints").pathsToMatch("/api/**").build();
    }

    @Bean
    GroupedOpenApi authApi() {
        return GroupedOpenApi.builder().group("1-auth").displayName("Auth").pathsToMatch("/api/v1/auth/**").build();
    }

    @Bean
    GroupedOpenApi exercisesApi() {
        return GroupedOpenApi.builder().group("2-exercises").displayName("Exercise catalog")
                .pathsToMatch("/api/v1/exercises/**").build();
    }

    @Bean
    GroupedOpenApi workoutsApi() {
        return GroupedOpenApi.builder().group("3-workouts").displayName("Workouts & history")
                .pathsToMatch("/api/v1/workouts/**", "/api/v1/exercise-history/**").build();
    }
}

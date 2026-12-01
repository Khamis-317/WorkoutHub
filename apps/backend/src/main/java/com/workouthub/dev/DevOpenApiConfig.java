package com.workouthub.dev;

import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Dev-only Swagger convenience: adds a "demoLogin" option to the Authorize dialog where you
 * type a demo username and password, and Swagger fetches and attaches the token itself.
 */
@Profile("dev")
@Configuration(proxyBeanMethods = false)
class DevOpenApiConfig {

    private static final String DEMO_LOGIN_SCHEME = "demoLogin";

    @Bean
    GlobalOpenApiCustomizer demoLoginCustomizer() {
        return openApi -> {
            openApi.getComponents().addSecuritySchemes(DEMO_LOGIN_SCHEME, new SecurityScheme()
                    .type(SecurityScheme.Type.OAUTH2)
                    .description("Dev only. Username 'demo', 'newbie' or 'veteran'; password '"
                            + DemoAthletes.PASSWORD + "'. Leave client_id/secret empty.")
                    .flows(new OAuthFlows().password(new OAuthFlow()
                            .tokenUrl("/api/dev/token")
                            .scopes(new Scopes()))));
            // Either scheme is accepted: OpenAPI treats separate requirement entries as "OR".
            openApi.addSecurityItem(new SecurityRequirement().addList(DEMO_LOGIN_SCHEME));
        };
    }
}

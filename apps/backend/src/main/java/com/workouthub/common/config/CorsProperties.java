package com.workouthub.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Browser origins allowed to call the API (the web app and the coach dashboard).
 * The mobile app is not a browser, so CORS does not apply to it.
 */
@ConfigurationProperties("workouthub.cors")
public record CorsProperties(List<String> allowedOrigins) {

    public CorsProperties {
        allowedOrigins = allowedOrigins == null ? List.of() : List.copyOf(allowedOrigins);
    }
}

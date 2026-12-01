package com.workouthub.dev;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Bound from {@code workouthub.dev-data.*}.
 *
 * @param enabled       seed demo data on startup when the database has no users
 * @param randomSeed    same seed = same people and the same training history every time
 * @param extraAthletes how many generated athletes to add next to the fixed demo accounts
 */
@ConfigurationProperties("workouthub.dev-data")
public record DevDataProperties(
        @DefaultValue("false") boolean enabled,
        @DefaultValue("42") long randomSeed,
        @DefaultValue("20") int extraAthletes
) {
}

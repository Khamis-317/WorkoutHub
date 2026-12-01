package com.workouthub.common.config;

import com.scalar.maven.core.ScalarProperties;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Applies our own look to the Scalar API explorer. The stylesheet lives in
 * {@code resources/scalar/theme.css} so it can be edited as real CSS instead of a YAML string.
 *
 * <p>A {@link BeanPostProcessor} runs after Spring Boot has bound {@code scalar.*} properties
 * onto Scalar's properties bean, so our stylesheet is set last and is never overwritten.
 */
@Configuration(proxyBeanMethods = false)
class ScalarThemeConfig {

    private static final String THEME = "scalar/theme.css";

    // static: BeanPostProcessors must be created before regular beans
    @Bean
    static BeanPostProcessor scalarThemeApplier() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (bean instanceof ScalarProperties properties) {
                    properties.setCustomCss(read());
                }
                return bean;
            }
        };
    }

    private static String read() {
        try {
            return new ClassPathResource(THEME).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + THEME, e);
        }
    }
}

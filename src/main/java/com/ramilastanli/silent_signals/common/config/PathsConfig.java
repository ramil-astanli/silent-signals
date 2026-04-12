package com.ramilastanli.silent_signals.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class PathsConfig {

    @Bean(name = "publicPaths")
    public List<String> publicPaths() {
        return List.of(
                "/api/auth/login/public",
                "/api/auth/register/public",
                "/api/csrf-token/public",
                "/swagger-ui/**",
                "/v3/api-docs/**"
        );
    }

    @Bean(name = "securedPaths")
    public List<String> securedPaths() {
        return List.of(
                "/api/sos/**",
                "/api/contacts/**",
                "/api/history/**"
        );
    }

    @Bean(name = "adminPaths")
    public List<String> adminPaths() {
        return List.of(
                "/api/admin/**"
        );
    }
}
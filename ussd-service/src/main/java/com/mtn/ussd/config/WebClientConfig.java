package com.mtn.ussd.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * ============================================================
 * WEB CLIENT CONFIGURATION
 * ============================================================
 * WebClient is Spring's HTTP client for calling other services.
 * We use it in UssdMenuService to call the Payment Service.
 *
 * We register it as a Bean so Spring can inject it anywhere
 * in the application without creating a new instance every time.
 * ============================================================
 */
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}

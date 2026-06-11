package com.uberapp.tripservice.config;

import feign.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {

    /**
     * FULL logging prints request/response headers and body — useful during development.
     * Switch to BASIC or NONE in production to avoid logging sensitive data.
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }
}

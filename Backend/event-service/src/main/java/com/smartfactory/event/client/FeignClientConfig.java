package com.smartfactory.event.client;

import feign.Logger;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration partagée pour les clients Feign de event-service.
 * Niveau de log et décodeur d'erreur personnalisé.
 */
@Configuration
public class FeignClientConfig {

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.BASIC;
    }

    /**
     * Décodeur d'erreur standard : retourne les exceptions Feign natives
     * qui sont interceptées dans {@link FeignMachineServiceClient}.
     */
    @Bean
    public ErrorDecoder feignErrorDecoder() {
        return new ErrorDecoder.Default();
    }
}

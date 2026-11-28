package br.edu.unoesc.springboot.ocelotGames.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configura o cliente HTTP utilizado nas integrações externas.
 */
@Configuration
public class RestClientConfig {

    /**
     * Disponibiliza o construtor do cliente HTTP para as integrações.
     *
     * @return resultado da operação
     */
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}

package br.edu.unoesc.springboot.ocelotGames;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Classe principal que inicializa a aplicação Spring Boot.
 */
@EntityScan(basePackages = "br.edu.unoesc.springboot.ocelotGames.model")
@SpringBootApplication
@EnableScheduling
public class OcelotGamesApplication {

    /**
     * Inicia a aplicação Spring Boot.
     *
     * @param args argumentos de inicialização
     */
    public static void main(String[] args) {
        SpringApplication.run(OcelotGamesApplication.class, args);
    }
}
package br.edu.unoesc.springboot.ocelotGames;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@EntityScan(basePackages = "br.edu.unoesc.springboot.ocelotGames.model")
@SpringBootApplication
@EnableScheduling
public class OcelotGamesApplication {

    public static void main(String[] args) {
        SpringApplication.run(OcelotGamesApplication.class, args);
    }
}
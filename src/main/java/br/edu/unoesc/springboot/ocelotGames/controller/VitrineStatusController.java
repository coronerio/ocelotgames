
package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.scheduler.VitrineScheduler;

@RestController
@RequestMapping("/ofertas/vitrine")
public class VitrineStatusController {

    private final VitrineScheduler vitrineScheduler;

    public VitrineStatusController(
            VitrineScheduler vitrineScheduler) {

        this.vitrineScheduler = vitrineScheduler;
    }

    @GetMapping("/status")
    public Map<String, Boolean> consultarStatus() {

        return Map.of(
                "pronto",
                vitrineScheduler.isPrimeiraAtualizacaoConcluida(),
                "atualizando",
                vitrineScheduler.isAtualizando()
        );
    }
}

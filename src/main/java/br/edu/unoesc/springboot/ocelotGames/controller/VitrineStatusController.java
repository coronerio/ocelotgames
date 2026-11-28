
package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.scheduler.VitrineScheduler;

/**
 * Informa o estado de atualização das vitrines.
 */
@RestController
@RequestMapping("/ofertas/vitrine")
public class VitrineStatusController {

    private final VitrineScheduler vitrineScheduler;

    public VitrineStatusController(
            VitrineScheduler vitrineScheduler) {

        this.vitrineScheduler = vitrineScheduler;
    }

    /**
     * Informa o estado atual da atualização das vitrines.
     *
     * @return resultado da operação
     */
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

package br.edu.unoesc.springboot.ocelotGames.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import br.edu.unoesc.springboot.ocelotGames.service.MonitoramentoService;

/**
 * Agenda a execução periódica do monitoramento de ofertas.
 */
@Component
public class MonitoramentoScheduler {

    private final MonitoramentoService monitoramentoService;

    public MonitoramentoScheduler(MonitoramentoService monitoramentoService) {
        this.monitoramentoService = monitoramentoService;
    }

    /**
     * Executa o monitoramento periódico de ofertas.
     */
    @Scheduled(fixedDelay = 3600000)
    public void executarMonitoramento() {
        monitoramentoService.monitorarOfertas();
    }
}
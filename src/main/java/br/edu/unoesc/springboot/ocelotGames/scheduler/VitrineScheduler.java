
package br.edu.unoesc.springboot.ocelotGames.scheduler;

import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import br.edu.unoesc.springboot.ocelotGames.service.VitrineService;

/**
 * Coordena a atualização inicial e periódica das vitrines.
 */
@Component
public class VitrineScheduler {

    private final VitrineService vitrineService;

    private final AtomicBoolean primeiraAtualizacaoConcluida =
            new AtomicBoolean(false);

    private final AtomicBoolean atualizando =
            new AtomicBoolean(false);

    public VitrineScheduler(VitrineService vitrineService) {
        this.vitrineService = vitrineService;
    }

    /**
     * Inicia a primeira atualização das vitrines.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void iniciarAtualizacao() {

        Thread thread = new Thread(
                this::executarAtualizacao,
                "ocelot-vitrine-inicial"
        );

        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Executa a atualização periódica das vitrines.
     */
    @Scheduled(
            fixedDelay = 1800000,
            initialDelay = 1800000
    )
    public void atualizarPeriodicamente() {
        executarAtualizacao();
    }

    private void executarAtualizacao() {

        if (!atualizando.compareAndSet(false, true)) {
            return;
        }

        try {

            vitrineService.atualizarVitrines();

        } catch (Exception erro) {

            System.err.println(
                    "Erro na atualização das vitrines: "
                    + erro.getMessage()
            );

        } finally {

            primeiraAtualizacaoConcluida.set(true);
            atualizando.set(false);
        }
    }

    public boolean isPrimeiraAtualizacaoConcluida() {
        return primeiraAtualizacaoConcluida.get();
    }

    public boolean isAtualizando() {
        return atualizando.get();
    }
}

package br.edu.unoesc.springboot.ocelotGames.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import br.edu.unoesc.springboot.ocelotGames.service.BackupService;

/**
 * Aciona o backup na inicialização quando a configuração está habilitada.
 */
@Component
@ConditionalOnProperty(
    name = "backup.enabled",
    havingValue = "true"
)
public class BackupInicializador {

    private final BackupService backupService;

    public BackupInicializador(BackupService backupService) {
        this.backupService = backupService;
    }

    /**
     * Aciona o backup automatico apos a inicializacao
     * da aplicacao.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void executarBackup() {

        backupService.gerarBackup();
    }
}
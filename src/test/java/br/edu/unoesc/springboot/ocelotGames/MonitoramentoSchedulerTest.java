package br.edu.unoesc.springboot.ocelotGames;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.edu.unoesc.springboot.ocelotGames.scheduler.MonitoramentoScheduler;
import br.edu.unoesc.springboot.ocelotGames.service.MonitoramentoService;

@ExtendWith(MockitoExtension.class)
class MonitoramentoSchedulerTest {

    @Mock
    private MonitoramentoService monitoramentoService;

    @InjectMocks
    private MonitoramentoScheduler monitoramentoScheduler;

    @Test
    void deveExecutarMonitoramento() {

        monitoramentoScheduler.executarMonitoramento();

        verify(monitoramentoService, times(1)).monitorarOfertas();
    }
}

package br.edu.unoesc.springboot.ocelotGames.dto;

import java.util.Map;

/**
 * Transporta o estado de monitoramento e as referências de histórico de um jogo.
 */
public class MonitoramentoJogoDTO {

    private boolean monitorado;

    private Map<String, Long> ofertasComHistorico;

    public MonitoramentoJogoDTO() {
        super();
    }

    public MonitoramentoJogoDTO(
            boolean monitorado,
            Map<String, Long> ofertasComHistorico) {

        this.monitorado = monitorado;
        this.ofertasComHistorico = ofertasComHistorico;
    }

    public boolean isMonitorado() {
        return monitorado;
    }

    public void setMonitorado(boolean monitorado) {
        this.monitorado = monitorado;
    }

    public Map<String, Long> getOfertasComHistorico() {
        return ofertasComHistorico;
    }

    public void setOfertasComHistorico(
            Map<String, Long> ofertasComHistorico) {

        this.ofertasComHistorico = ofertasComHistorico;
    }
}
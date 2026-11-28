package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.HistoricoPrecoDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.MonitoramentoJogoDTO;
import br.edu.unoesc.springboot.ocelotGames.service.HistoricoPrecoService;

/**
 * Expõe consultas ao histórico de preços e ao estado de monitoramento.
 */
@RestController
@RequestMapping("/historico-precos")
public class HistoricoPrecoController {

    private final HistoricoPrecoService historicoPrecoService;

    public HistoricoPrecoController(
            HistoricoPrecoService historicoPrecoService) {

        this.historicoPrecoService = historicoPrecoService;
    }

    /**
     * Consulta os registros de histórico de uma oferta.
     *
     * @param ofertaId identificador interno da oferta
     * @return resposta HTTP da operação
     */
    @GetMapping("/oferta/{ofertaId}")
    public ResponseEntity<List<HistoricoPrecoDTO>> buscarHistorico(
            @PathVariable("ofertaId") Long ofertaId) {

        return ResponseEntity.ok(
                historicoPrecoService.buscarHistorico(ofertaId)
        );
    }

    /**
     * Consulta o estado de monitoramento e as referências de histórico do jogo.
     *
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resposta HTTP da operação
     */
    @GetMapping("/jogo/{identificadorIGDB}/monitoramento")
    public ResponseEntity<MonitoramentoJogoDTO> consultarMonitoramento(
            @PathVariable("identificadorIGDB") Long identificadorIGDB) {

        return ResponseEntity.ok(
                historicoPrecoService.consultarMonitoramento(
                        identificadorIGDB
                )
        );
    }
}
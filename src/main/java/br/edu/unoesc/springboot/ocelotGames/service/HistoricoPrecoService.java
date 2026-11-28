package br.edu.unoesc.springboot.ocelotGames.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.HistoricoPrecoDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.MonitoramentoJogoDTO;
import br.edu.unoesc.springboot.ocelotGames.model.HistoricoPreco;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.repository.HistoricoPrecoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;

/**
 * Consulta o histórico de preços e o estado de monitoramento dos jogos.
 */
@Service
public class HistoricoPrecoService {

    private final HistoricoPrecoRepository historicoPrecoRepository;
    private final JogoRepository jogoRepository;
    private final OfertaRepository ofertaRepository;
    private final ItemListaDesejosRepository itemListaDesejosRepository;

    public HistoricoPrecoService(
            HistoricoPrecoRepository historicoPrecoRepository,
            JogoRepository jogoRepository,
            OfertaRepository ofertaRepository,
            ItemListaDesejosRepository itemListaDesejosRepository) {

        this.historicoPrecoRepository = historicoPrecoRepository;
        this.jogoRepository = jogoRepository;
        this.ofertaRepository = ofertaRepository;
        this.itemListaDesejosRepository = itemListaDesejosRepository;
    }

    /**
     * Consulta os registros de histórico de uma oferta.
     *
     * @param ofertaId identificador interno da oferta
     * @return lista de resultados da consulta
     */
    @Transactional(readOnly = true)
    public List<HistoricoPrecoDTO> buscarHistorico(Long ofertaId) {

        List<HistoricoPreco> historicos =
                historicoPrecoRepository
                        .findByOfertaIdOrderByDataRegistroAsc(ofertaId);

        List<HistoricoPrecoDTO> historicosDTO = new ArrayList<>();

        for (HistoricoPreco historico : historicos) {

            HistoricoPrecoDTO dto = new HistoricoPrecoDTO(
                    historico.getPreco(),
                    historico.getPercentualDesconto(),
                    historico.getMoeda(),
                    historico.getDataRegistro()
            );

            historicosDTO.add(dto);
        }

        return historicosDTO;
    }

    /**
     * Consulta o menor preço registrado para a oferta.
     *
     * @param ofertaId identificador interno da oferta
     * @return menor preço registrado
     */
    @Transactional(readOnly = true)
    public BigDecimal obterMenorPrecoHistorico(Long ofertaId) {

        Optional<HistoricoPreco> historicoPrecoOptional =
                historicoPrecoRepository
                        .findFirstByOfertaIdOrderByPrecoAsc(ofertaId);

        if (historicoPrecoOptional.isEmpty()) {

            throw new RuntimeException(
                    "Nenhum histórico de preço encontrado para essa oferta."
            );
        }

        return historicoPrecoOptional.get().getPreco();
    }

    /**
     * Consulta o estado de monitoramento e as referências de histórico do jogo.
     *
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resultado da operação
     */
    @Transactional(readOnly = true)
    public MonitoramentoJogoDTO consultarMonitoramento(
            Long identificadorIGDB) {

        Optional<Jogo> jogoOptional =
                jogoRepository.findByIdentificadorIGDB(
                        identificadorIGDB
                );

        Map<String, Long> ofertasComHistorico = new HashMap<>();

        if (jogoOptional.isEmpty()) {

            return new MonitoramentoJogoDTO(
                    false,
                    ofertasComHistorico
            );
        }

        Jogo jogo = jogoOptional.get();

        boolean monitorado =
                itemListaDesejosRepository.existsByJogoId(
                        jogo.getId()
                );

        List<Oferta> ofertas =
                ofertaRepository.findByJogoId(
                        jogo.getId()
                );

        for (Oferta oferta : ofertas) {

            if (historicoPrecoRepository.existsByOfertaId(
                    oferta.getId())) {

                String identificadorLoja =
                        oferta.getLoja().getIdentificadorExterno();

                ofertasComHistorico.put(
                        identificadorLoja,
                        oferta.getId()
                );
            }
        }

        return new MonitoramentoJogoDTO(
                monitorado,
                ofertasComHistorico
        );
    }
}
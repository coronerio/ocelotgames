package br.edu.unoesc.springboot.ocelotGames.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;

/**
 * Pesquisa jogos de PC e coordena a validação entre os catálogos externos.
 */
@Service
public class PesquisaJogoService {

    private static final Logger logger =
            LoggerFactory.getLogger(PesquisaJogoService.class);

    private static final int LIMITE_PESQUISA = 30;

    private final IGDBProvider igdbProvider;
    private final CorrespondenciaJogoService correspondenciaJogoService;
    private final JogoRepository jogoRepository;

    public PesquisaJogoService(
            IGDBProvider igdbProvider,
            CorrespondenciaJogoService correspondenciaJogoService,
            JogoRepository jogoRepository) {

        this.igdbProvider = igdbProvider;
        this.correspondenciaJogoService = correspondenciaJogoService;
        this.jogoRepository = jogoRepository;
    }

    /**
     * Pesquisa jogos pelo nome informado.
     *
     * @param nome nome utilizado na consulta
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> pesquisarJogos(String nome) {

        if (nome == null || nome.isBlank()) {
            return List.of();
        }

        List<JogoPesquisaDTO> jogos =
                igdbProvider.pesquisarJogosPCPorNome(
                        nome.trim(), LIMITE_PESQUISA);

        return jogos == null ? List.of() : jogos;
    }

    /**
     * Valida a correspondência dos jogos informados.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return lista de resultados da consulta
     */
    public List<JogoResultadoPesquisaDTO> validarJogos(
            List<Long> identificadoresIGDB) {

        return validarEtapa(identificadoresIGDB, true, true);
    }

    /**
     * Executa a etapa rápida de validação dos jogos.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return lista de resultados da consulta
     */
    public List<JogoResultadoPesquisaDTO> validarJogosRapido(
            List<Long> identificadoresIGDB) {

        return validarEtapa(identificadoresIGDB, true, false);
    }

    /**
     * Executa a etapa complementar de validação dos jogos.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return lista de resultados da consulta
     */
    public List<JogoResultadoPesquisaDTO> validarJogosComplementar(
            List<Long> identificadoresIGDB) {

        return validarEtapa(identificadoresIGDB, false, true);
    }

    private List<JogoResultadoPesquisaDTO> validarEtapa(
            List<Long> identificadoresIGDB,
            boolean rapida,
            boolean complementar) {

        if (identificadoresIGDB == null
                || identificadoresIGDB.isEmpty()) {

            return List.of();
        }

        List<Long> identificadores = identificadoresIGDB.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();

        if (identificadores.isEmpty()) {
            return List.of();
        }

        if (identificadores.size() > LIMITE_PESQUISA) {

            throw new IllegalArgumentException(
                    "Quantidade de jogos superior ao limite permitido.");
        }

        List<JogoPesquisaDTO> jogos =
                igdbProvider.buscarJogosPorIdentificadores(
                        identificadores);

        if (jogos == null || jogos.isEmpty()) {
            return List.of();
        }

        Map<Long, JogoResultadoPesquisaDTO> resultados =
                new HashMap<>();

        Set<String> idsITADUtilizados = new HashSet<>();

        List<JogoPesquisaDTO> jogosPendentes =
                new ArrayList<>();

        // Prioriza correspondências já persistidas.

        for (JogoPesquisaDTO jogo : jogos) {

            if (jogo == null
                    || jogo.getIdentificadorIGDB() == null
                    || jogo.getNome() == null
                    || jogo.getNome().isBlank()) {

                continue;
            }

            Jogo jogoCadastrado = jogoRepository
                    .findByIdentificadorIGDB(
                            jogo.getIdentificadorIGDB())
                    .orElse(null);

            if (jogoCadastrado != null
                    && jogoCadastrado.getIdentificadorITAD() != null
                    && !jogoCadastrado.getIdentificadorITAD().isBlank()) {

                JogoResultadoPesquisaDTO resultado =
                        criarResultadoPersistido(
                                jogo, jogoCadastrado);

                adicionarResultado(
                        resultado,
                        resultados,
                        idsITADUtilizados);

            } else {

                jogosPendentes.add(jogo);
            }
        }

        // Primeira etapa: validação rápida em lote.

        if (rapida && !jogosPendentes.isEmpty()) {

            List<JogoResultadoPesquisaDTO> resultadosRapidos =
                    correspondenciaJogoService
                            .validarCorrespondenciasRapidas(
                                    jogosPendentes);

            for (JogoResultadoPesquisaDTO resultado
                    : resultadosRapidos) {

                adicionarResultado(
                        resultado,
                        resultados,
                        idsITADUtilizados);
            }
        }

        // Segunda etapa: validação complementar.

        if (complementar) {

            for (JogoPesquisaDTO jogo : jogosPendentes) {

                if (resultados.containsKey(
                        jogo.getIdentificadorIGDB())) {

                    continue;
                }

                try {

                    JogoResultadoPesquisaDTO resultado =
                            correspondenciaJogoService
                                    .validarCorrespondencia(jogo);

                    adicionarResultado(
                            resultado,
                            resultados,
                            idsITADUtilizados);

                } catch (RestClientException
                        | IllegalStateException erro) {

                    logger.warn(
                            "Validação complementar inconclusiva "
                            + "para IGDB {}: {}",
                            jogo.getIdentificadorIGDB(),
                            erro.getMessage());
                }
            }
        }

        // Preserva a ordem original dos resultados.

        List<JogoResultadoPesquisaDTO> ordenados =
                new ArrayList<>();

        for (Long id : identificadores) {

            if (resultados.containsKey(id)) {
                ordenados.add(resultados.get(id));
            }
        }

        return ordenados;
    }

    private JogoResultadoPesquisaDTO criarResultadoPersistido(
            JogoPesquisaDTO jogo,
            Jogo jogoCadastrado) {

        JogoResultadoPesquisaDTO resultado =
                new JogoResultadoPesquisaDTO();

        resultado.setIdentificadorIGDB(
                jogo.getIdentificadorIGDB());

        resultado.setIdentificadorITAD(
                jogoCadastrado.getIdentificadorITAD());

        resultado.setNome(jogo.getNome());

        resultado.setImagemUrl(jogo.getImagemUrl());

        resultado.setDataLancamento(
                jogo.getDataLancamento());

        resultado.setCorrespondenciaValidada(true);

        return resultado;
    }

    private void adicionarResultado(
            JogoResultadoPesquisaDTO resultado,
            Map<Long, JogoResultadoPesquisaDTO> resultados,
            Set<String> idsITADUtilizados) {

        if (resultado == null
                || !resultado.isCorrespondenciaValidada()
                || resultado.getIdentificadorIGDB() == null
                || resultado.getIdentificadorITAD() == null
                || resultado.getIdentificadorITAD().isBlank()
                || resultados.containsKey(
                        resultado.getIdentificadorIGDB())) {

            return;
        }

        if (idsITADUtilizados.add(
                resultado.getIdentificadorITAD())) {

            resultados.put(
                    resultado.getIdentificadorIGDB(),
                    resultado);
        }
    }
}
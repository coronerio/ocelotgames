package br.edu.unoesc.springboot.ocelotGames.service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;

/**
 * Valida a correspondência de jogos entre os catálogos IGDB e ITAD.
 */
@Service
public class CorrespondenciaJogoService {

    private static final Logger logger =
            LoggerFactory.getLogger(CorrespondenciaJogoService.class);

    private static final int LIMITE_PESQUISA = 100;

    private final IGDBProvider igdbProvider;
    private final IsThereAnyDealProvider isThereAnyDealProvider;

    private final Map<Long, String> cacheCorrespondencias =
            new ConcurrentHashMap<>();

    private final Map<String, LocalDate> cacheDatasLancamento =
            new ConcurrentHashMap<>();

    public CorrespondenciaJogoService(
            IGDBProvider igdbProvider,
            IsThereAnyDealProvider isThereAnyDealProvider) {

        this.igdbProvider = igdbProvider;
        this.isThereAnyDealProvider = isThereAnyDealProvider;
    }

    /**
     * Valida a correspondência do jogo utilizando as estratégias de pesquisa disponíveis.
     *
     * @param jogo dados do jogo a validar
     * @return resultado da operação
     */
    public JogoResultadoPesquisaDTO validarCorrespondencia(
            JogoPesquisaDTO jogo) {

        validarJogo(jogo);

        JogoResultadoPesquisaDTO resultado =
                validarCorrespondenciaRapida(jogo);

        if (resultado.isCorrespondenciaValidada()) {
            return resultado;
        }

        return validarCorrespondenciaComplementar(jogo);
    }

    /**
     * Verifica a correspondência por meio da estratégia rápida de pesquisa.
     *
     * @param jogo dados do jogo a validar
     * @return resultado da operação
     */
    public JogoResultadoPesquisaDTO validarCorrespondenciaRapida(
            JogoPesquisaDTO jogo) {

        validarJogo(jogo);

        return validarCorrespondenciasRapidas(List.of(jogo)).get(0);
    }

    /**
     * Valida rapidamente as correspondências de um conjunto de jogos.
     *
     * @param jogos jogos a validar
     * @return lista de resultados da consulta
     */
    public List<JogoResultadoPesquisaDTO> validarCorrespondenciasRapidas(
            List<JogoPesquisaDTO> jogos) {

        if (jogos == null || jogos.isEmpty()) {
            return List.of();
        }

        List<JogoPesquisaDTO> jogosValidos = jogos.stream()
                .filter(this::jogoValido)
                .toList();

        List<Long> identificadores = jogosValidos.stream()
                .map(JogoPesquisaDTO::getIdentificadorIGDB)
                .filter(id -> !cacheCorrespondencias.containsKey(id))
                .distinct()
                .toList();

        Map<Long, Set<Integer>> anosPC = identificadores.isEmpty()
                ? Map.of()
                : igdbProvider.buscarAnosLancamentoPC(identificadores);

        if (anosPC == null) {
            anosPC = Map.of();
        }

        List<JogoResultadoPesquisaDTO> resultados =
                new ArrayList<>();

        for (JogoPesquisaDTO jogo : jogosValidos) {

            Long idIGDB = jogo.getIdentificadorIGDB();

            String idITAD = cacheCorrespondencias.get(idIGDB);

            if (idITAD == null) {

                Set<Integer> anos =
                        anosPC.getOrDefault(idIGDB, Set.of());

                if (!anos.isEmpty()) {

                    idITAD = buscarCorrespondenciaExata(
                            jogo.getNome(), anos);
                }
            }

            resultados.add(criarResultado(jogo, idITAD));
        }

        return resultados;
    }

    private String buscarCorrespondenciaExata(
            String nome, Set<Integer> anosPC) {

        List<JogoPesquisaITADDTO> candidatos;

        try {

            candidatos = isThereAnyDealProvider
                    .pesquisarJogoPorNome(nome.trim());

        } catch (RuntimeException erro) {

            logger.warn(
                    "Falha na pesquisa rápida ITAD de {}: {}",
                    nome, erro.getMessage());

            return null;
        }

        if (candidatos == null || candidatos.isEmpty()) {
            return null;
        }

        Set<String> correspondencias = new LinkedHashSet<>();

        for (JogoPesquisaITADDTO candidato : candidatos) {

            if (candidato == null
                    || candidato.getTitle() == null
                    || candidato.getId() == null
                    || candidato.getId().isBlank()) {

                continue;
            }

            if (candidato.getTitle().trim()
                    .equalsIgnoreCase(nome.trim())) {

                correspondencias.add(candidato.getId());
            }
        }

        if (correspondencias.size() != 1) {
            return null;
        }

        String idITAD = correspondencias.iterator().next();

        try {

            LocalDate data = buscarDataLancamento(idITAD);

            if (data != null && anosPC.contains(data.getYear())) {
                return idITAD;
            }

        } catch (RuntimeException erro) {

            logger.warn(
                    "Falha na consulta da data ITAD de {}: {}",
                    nome, erro.getMessage());
        }

        return null;
    }

    /**
     * Aplica a pesquisa complementar para identificar o jogo no catálogo ITAD.
     *
     * @param jogo dados do jogo a validar
     * @return resultado da operação
     */
    public JogoResultadoPesquisaDTO validarCorrespondenciaComplementar(
            JogoPesquisaDTO jogo) {

        validarJogo(jogo);

        Long idIGDB = jogo.getIdentificadorIGDB();

        String idITAD = cacheCorrespondencias.get(idIGDB);

        if (idITAD != null) {
            return criarResultado(jogo, idITAD);
        }

        idITAD = buscarPorSteam(idIGDB);

        if (idITAD == null) {

            Map<Long, Set<Integer>> anos =
                    igdbProvider.buscarAnosLancamentoPC(
                            List.of(idIGDB));

            Set<Integer> anosPC = anos == null
                    ? Set.of()
                    : anos.getOrDefault(idIGDB, Set.of());

            if (!anosPC.isEmpty()) {

                Set<String> titulos = new LinkedHashSet<>();

                titulos.add(jogo.getNome());

                Set<String> candidatos =
                        buscarPorTitulos(titulos, anosPC);

                if (candidatos.isEmpty()) {

                    Set<String> alternativos =
                            igdbProvider.buscarTitulosAlternativos(
                                    idIGDB);

                    if (alternativos != null) {

                        alternativos.stream()
                                .filter(nome -> nome != null
                                        && !nome.isBlank())
                                .filter(nome -> !normalizar(nome)
                                        .equals(normalizar(
                                                jogo.getNome())))
                                .forEach(titulos::add);
                    }

                    titulos.remove(jogo.getNome());

                    candidatos = buscarPorTitulos(
                            titulos, anosPC);
                }

                if (candidatos.size() == 1) {
                    idITAD = candidatos.iterator().next();
                }
            }
        }

        return criarResultado(jogo, idITAD);
    }

    private String buscarPorSteam(Long idIGDB) {

        Set<String> correspondencias = new LinkedHashSet<>();

        try {

            Set<Long> appIds =
                    igdbProvider.buscarSteamAppIds(idIGDB);

            if (appIds == null) {
                return null;
            }

            for (Long appId : appIds) {

                String id = isThereAnyDealProvider
                        .buscarIdentificadorPorSteamAppId(appId);

                if (id != null && !id.isBlank()) {
                    correspondencias.add(id);
                }
            }

        } catch (RuntimeException erro) {

            logger.warn(
                    "Falha na consulta Steam para IGDB {}",
                    idIGDB, erro);

            return null;
        }

        if (correspondencias.size() > 1) {

            throw new IllegalStateException(
                    "Identificadores Steam apontam para "
                    + "jogos ITAD distintos: " + idIGDB);
        }

        return correspondencias.size() == 1
                ? correspondencias.iterator().next()
                : null;
    }

    private Set<String> buscarPorTitulos(
            Set<String> titulos,
            Set<Integer> anosPC) {

        Set<String> correspondencias = new LinkedHashSet<>();

        for (String titulo : titulos) {

            List<JogoPesquisaITADDTO> candidatos =
                    isThereAnyDealProvider.pesquisarJogoPorNome(
                            titulo, LIMITE_PESQUISA);

            if (candidatos == null) {
                continue;
            }

            for (JogoPesquisaITADDTO candidato : candidatos) {

                if (candidato == null
                        || candidato.getTitle() == null
                        || candidato.getId() == null
                        || candidato.getId().isBlank()
                        || !normalizar(titulo).equals(
                                normalizar(candidato.getTitle()))) {

                    continue;
                }

                LocalDate data =
                        buscarDataLancamento(candidato.getId());

                if (data != null
                        && anosPC.contains(data.getYear())) {

                    correspondencias.add(candidato.getId());
                }
            }
        }

        return correspondencias;
    }

    private LocalDate buscarDataLancamento(String idITAD) {

        LocalDate data = cacheDatasLancamento.get(idITAD);

        if (data == null) {

            data = isThereAnyDealProvider
                    .buscarDataLancamento(idITAD);

            if (data != null) {
                cacheDatasLancamento.putIfAbsent(idITAD, data);
            }
        }

        return data;
    }

    private JogoResultadoPesquisaDTO criarResultado(
            JogoPesquisaDTO jogo,
            String idITAD) {

        Long idIGDB = jogo.getIdentificadorIGDB();

        if (idITAD != null && !idITAD.isBlank()) {

            String anterior =
                    cacheCorrespondencias.putIfAbsent(
                            idIGDB, idITAD);

            if (anterior != null) {
                idITAD = anterior;
            }
        }

        JogoResultadoPesquisaDTO resultado =
                new JogoResultadoPesquisaDTO();

        resultado.setIdentificadorIGDB(idIGDB);
        resultado.setIdentificadorITAD(idITAD);
        resultado.setNome(jogo.getNome());
        resultado.setImagemUrl(jogo.getImagemUrl());
        resultado.setDataLancamento(jogo.getDataLancamento());

        resultado.setCorrespondenciaValidada(
                idITAD != null && !idITAD.isBlank());

        return resultado;
    }

    private boolean jogoValido(JogoPesquisaDTO jogo) {

        return jogo != null
                && jogo.getIdentificadorIGDB() != null
                && jogo.getIdentificadorIGDB() > 0
                && jogo.getNome() != null
                && !jogo.getNome().isBlank();
    }

    private void validarJogo(JogoPesquisaDTO jogo) {

        if (!jogoValido(jogo)) {
            throw new IllegalArgumentException("Jogo inválido.");
        }
    }

    private String normalizar(String titulo) {

        return Normalizer.normalize(
                        titulo, Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[®™©]", "")
                .replaceAll("[\\p{P}\\s]+", " ")
                .trim();
    }
}
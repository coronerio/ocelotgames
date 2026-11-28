package br.edu.unoesc.springboot.ocelotGames.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import jakarta.transaction.Transactional;

/**
 * Gerencia consultas, cadastro e correspondência de jogos.
 */
@Service
public class JogoService {

    private final JogoRepository jogoRepository;
    private final IGDBProvider igdbProvider;
    private final CorrespondenciaJogoService correspondenciaJogoService;

    public JogoService(
            JogoRepository jogoRepository,
            IGDBProvider igdbProvider,
            CorrespondenciaJogoService correspondenciaJogoService) {

        this.jogoRepository = jogoRepository;
        this.igdbProvider = igdbProvider;
        this.correspondenciaJogoService = correspondenciaJogoService;
    }

    private Jogo converterParaJogo(JogoPesquisaDTO dto) {

        Jogo jogo = new Jogo();

        jogo.setIdentificadorIGDB(dto.getIdentificadorIGDB());
        jogo.setNome(dto.getNome());
        jogo.setDescricao(dto.getDescricao());
        jogo.setDataLancamento(dto.getDataLancamento());
        jogo.setImagemURL(dto.getImagemUrl());
        jogo.setAvaliacao(dto.getAvaliacao());
        jogo.setQuantidadeAvaliacoes(dto.getQuantidadeAvaliacoes());

        return jogo;
    }

    private JogoPesquisaDTO converterParaDTO(Jogo jogo) {

        return new JogoPesquisaDTO(
                jogo.getIdentificadorIGDB(),
                jogo.getNome(),
                jogo.getDescricao(),
                jogo.getDataLancamento(),
                jogo.getImagemURL(),
                jogo.getAvaliacao(),
                jogo.getQuantidadeAvaliacoes()
        );
    }

    /**
     * Pesquisa registros pelo nome informado.
     *
     * @param nome nome utilizado na consulta
     * @return lista de resultados da consulta
     */
    @Transactional
    public List<JogoPesquisaDTO> buscarPorNome(String nome) {

        if (nome == null || nome.isBlank()) {
            return List.of();
        }

        return igdbProvider.pesquisarJogoPorNome(nome.trim());
    }

    /**
     * Consulta um registro pelo identificador informado.
     *
     * @param id identificador do registro
     * @return resultado da operação
     */
    @Transactional
    public JogoPesquisaDTO buscarPorId(Long id) {

        Jogo jogo = jogoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Jogo não encontrado."));

        return converterParaDTO(jogo);
    }

    /**
     * Consulta os detalhes de um jogo no catálogo IGDB.
     *
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resultado da operação
     */
    public JogoPesquisaDTO buscarDetalhesIGDB(
            Long identificadorIGDB) {

        if (identificadorIGDB == null
                || identificadorIGDB <= 0) {

            throw new IllegalArgumentException(
                    "Identificador IGDB inválido.");
        }

        JogoPesquisaDTO jogo =
                igdbProvider.pesquisarJogoPorIdentificadorIGDB(
                        identificadorIGDB);

        if (jogo == null) {

            throw new RuntimeException(
                    "Jogo não encontrado na IGDB.");
        }

        return jogo;
    }

    /**
     * Recupera ou cadastra um jogo com correspondência validada entre os catálogos.
     *
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return jogo recuperado ou cadastrado, quando disponível
     */
    @Transactional
    public Optional<Jogo> obterOuCadastrarJogo(
            Long identificadorIGDB) {

        if (identificadorIGDB == null
                || identificadorIGDB <= 0) {

            throw new IllegalArgumentException(
                    "Identificador IGDB inválido.");
        }

        Optional<Jogo> jogoBancoDeDados =
                jogoRepository.findByIdentificadorIGDB(
                        identificadorIGDB);

        if (jogoBancoDeDados.isPresent()) {

            Jogo jogoExistente = jogoBancoDeDados.get();

            if (possuiIdentificadorITAD(jogoExistente)) {
                return jogoBancoDeDados;
            }

            JogoPesquisaDTO jogoIGDB =
                    buscarDetalhesIGDB(identificadorIGDB);

            String identificadorITAD =
                    buscarIdentificadorITAD(jogoIGDB);

            jogoExistente.setIdentificadorITAD(
                    identificadorITAD);

            return Optional.of(
                    jogoRepository.save(jogoExistente));
        }

        JogoPesquisaDTO jogoIGDB =
                igdbProvider.pesquisarJogoPorIdentificadorIGDB(
                        identificadorIGDB);

        if (jogoIGDB == null) {
            return Optional.empty();
        }

        String identificadorITAD =
                buscarIdentificadorITAD(jogoIGDB);

        Jogo jogo = converterParaJogo(jogoIGDB);

        jogo.setIdentificadorITAD(identificadorITAD);

        Jogo jogoSalvo = jogoRepository.save(jogo);

        return Optional.of(jogoSalvo);
    }

    private boolean possuiIdentificadorITAD(Jogo jogo) {

        return jogo != null
                && jogo.getIdentificadorITAD() != null
                && !jogo.getIdentificadorITAD().isBlank();
    }

    private String buscarIdentificadorITAD(
            JogoPesquisaDTO jogoIGDB) {

        JogoResultadoPesquisaDTO correspondencia =
                correspondenciaJogoService
                        .validarCorrespondencia(jogoIGDB);

        if (correspondencia == null
                || !correspondencia.isCorrespondenciaValidada()
                || correspondencia.getIdentificadorITAD() == null
                || correspondencia.getIdentificadorITAD().isBlank()
                || !jogoIGDB.getIdentificadorIGDB().equals(
                        correspondencia.getIdentificadorIGDB())) {

            throw new IllegalStateException(
                    "Não foi possível validar uma correspondência "
                    + "ITAD para o jogo: "
                    + jogoIGDB.getNome());
        }

        return correspondencia.getIdentificadorITAD();
    }

    private String normalizarTitulo(String titulo) {

        String tituloNormalizado = titulo
                .toLowerCase(Locale.ROOT)
                .replace("™", "")
                .replace("®", "")
                .replace(":", " ")
                .trim()
                .replaceAll("\\s+", " ");

        Pattern padraoRomano = Pattern.compile(
                "\\b(?=[ivxlcdm]+\\b)"
                + "m{0,3}"
                + "(cm|cd|d?c{0,3})"
                + "(xc|xl|l?x{0,3})"
                + "(ix|iv|v?i{0,3})\\b"
        );

        return padraoRomano
                .matcher(tituloNormalizado)
                .replaceAll(resultado -> String.valueOf(
                        converterRomanoParaInteiro(
                                resultado.group())
                ));
    }

    private int converterRomanoParaInteiro(String romano) {

        int total = 0;
        int anterior = 0;

        for (int i = romano.length() - 1; i >= 0; i--) {

            int atual = switch (
                    Character.toUpperCase(romano.charAt(i))) {

                case 'I' -> 1;
                case 'V' -> 5;
                case 'X' -> 10;
                case 'L' -> 50;
                case 'C' -> 100;
                case 'D' -> 500;
                case 'M' -> 1000;
                default -> 0;
            };

            if (atual < anterior) {
                total -= atual;
            } else {
                total += atual;
            }

            anterior = atual;
        }

        return total;
    }

    /**
     * Pesquisa uma correspondência na IGDB a partir do título da ITAD.
     *
     * @param tituloITAD título do jogo na ITAD
     * @return resultado da operação
     */
    public JogoPesquisaDTO buscarCorrespondenciaIGDB(
            String tituloITAD) {

        if (tituloITAD == null || tituloITAD.isBlank()) {
            return null;
        }

        List<JogoPesquisaDTO> jogosEncontrados =
                igdbProvider.pesquisarJogoPorNome(
                        tituloITAD.trim());

        if (jogosEncontrados == null
                || jogosEncontrados.isEmpty()) {

            return null;
        }

        String tituloNormalizado =
                normalizarTitulo(tituloITAD);

        JogoPesquisaDTO correspondencia = null;

        for (JogoPesquisaDTO jogoIGDB : jogosEncontrados) {

            if (jogoIGDB == null
                    || jogoIGDB.getNome() == null) {
                continue;
            }

            String tituloIGDB =
                    normalizarTitulo(jogoIGDB.getNome());

            if (tituloIGDB.equals(tituloNormalizado)) {

                if (correspondencia != null) {
                    return null;
                }

                correspondencia = jogoIGDB;
            }
        }

        return correspondencia;
    }

    /**
     * Pesquisa uma alternativa de capa na IGDB a partir do título da ITAD.
     *
     * @param tituloITAD título do jogo na ITAD
     * @return resultado da operação
     */
    public JogoPesquisaDTO buscarCapaAlternativaIGDB(
            String tituloITAD) {

        if (tituloITAD == null || tituloITAD.isBlank()) {
            return null;
        }

        JogoPesquisaDTO correspondencia =
                buscarCorrespondenciaIGDB(tituloITAD);

        if (possuiCapa(correspondencia)) {
            return correspondencia;
        }

        int posicaoSeparador = tituloITAD.indexOf(" - ");

        if (posicaoSeparador >= 0) {

            String tituloBase = tituloITAD
                    .substring(0, posicaoSeparador)
                    .trim();

            JogoPesquisaDTO resultado =
                    buscarCapaPorTitulo(tituloBase);

            if (resultado != null) {
                return resultado;
            }
        }

        String[] sufixos = {
                " Anthology",
                " Collection",
                " Complete Pack"
        };

        String tituloMinusculo =
                tituloITAD.trim().toLowerCase(Locale.ROOT);

        for (String sufixo : sufixos) {

            if (tituloMinusculo.endsWith(
                    sufixo.toLowerCase(Locale.ROOT))) {

                String tituloBase = tituloITAD
                        .trim()
                        .substring(
                                0,
                                tituloITAD.trim().length()
                                        - sufixo.length()
                        )
                        .trim();

                JogoPesquisaDTO resultado =
                        buscarCapaPorTitulo(tituloBase);

                if (resultado != null) {
                    return resultado;
                }
            }
        }

        return null;
    }

    private JogoPesquisaDTO buscarCapaPorTitulo(
            String titulo) {

        if (titulo == null || titulo.isBlank()) {
            return null;
        }

        List<JogoPesquisaDTO> candidatos =
                igdbProvider.pesquisarJogoPorNome(titulo);

        if (candidatos == null || candidatos.isEmpty()) {
            return null;
        }

        String tituloNormalizado =
                normalizarTitulo(titulo);

        JogoPesquisaDTO resultado = null;

        for (JogoPesquisaDTO candidato : candidatos) {

            if (candidato == null
                    || candidato.getNome() == null) {
                continue;
            }

            String nomeNormalizado =
                    normalizarTitulo(candidato.getNome());

            if (!nomeNormalizado.equals(tituloNormalizado)) {
                continue;
            }

            if (resultado != null) {
                return null;
            }

            resultado = candidato;
        }

        if (!possuiCapa(resultado)) {
            return null;
        }

        return resultado;
    }

    private boolean possuiCapa(JogoPesquisaDTO jogo) {

        return jogo != null
                && jogo.getImagemUrl() != null
                && !jogo.getImagemUrl().isBlank();
    }
}
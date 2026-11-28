
package br.edu.unoesc.springboot.ocelotGames.provider;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.LojaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.RespostaOfertasITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.RespostaPrecosJogoITADDTO;

/**
 * Consulta jogos, lojas e preços na API IsThereAnyDeal.
 */
@Component
public class IsThereAnyDealProvider {

    private static final int QUANTIDADE_PADRAO = 5;
    private static final int LIMITE_PAGINA = 200;
    private static final int QUANTIDADE_MAXIMA_CONSULTA = 400;

    private final RestClient restClient;

    @Value("${itad.api-key}")
    private String apiKey;

    public IsThereAnyDealProvider(RestClient.Builder builder) {

        this.restClient = builder
                .baseUrl("https://api.isthereanydeal.com")
                .build();
    }

    /**
     * Pesquisa jogos pelo título no catálogo externo.
     *
     * @param nome nome utilizado na consulta
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaITADDTO> pesquisarJogoPorNome(String nome) {
        return pesquisarJogoPorNome(nome, 10);
    }

    /**
     * Pesquisa jogos pelo título no catálogo externo.
     *
     * @param nome nome utilizado na consulta
     * @param limite limite de resultados
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaITADDTO> pesquisarJogoPorNome(
            String nome, int limite) {

        if (limite < 1 || limite > 100) {
            throw new IllegalArgumentException("Limite inválido.");
        }

        List<JogoPesquisaITADDTO> resposta = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/search/v1")
                        .queryParam("title", nome)
                        .queryParam("results", limite)
                        .build())
                .header("ITAD-API-Key", apiKey)
                .retrieve()
                .body(
                    new ParameterizedTypeReference<
                        List<JogoPesquisaITADDTO>>() {}
                );

        return resposta;
    }

    /**
     * Consulta a data de lançamento do jogo na ITAD.
     *
     * @param identificadorITAD identificador do jogo na ITAD
     * @return data de lançamento, quando disponível
     */
    public LocalDate buscarDataLancamento(String identificadorITAD) {

        if (identificadorITAD == null || identificadorITAD.isBlank()) {
            throw new IllegalArgumentException("Identificador ITAD não informado.");
        }

        Map<String, Object> resposta = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/games/info/v2")
                        .queryParam("id", identificadorITAD)
                        .build())
                .header("ITAD-API-Key", apiKey)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        if (resposta == null || resposta.get("releaseDate") == null) {
            return null;
        }

        return LocalDate.parse(resposta.get("releaseDate").toString());
    }

    private String obterMoeda(OfertaPesquisaITADDTO oferta) {

        if (oferta == null || oferta.getDeal() == null) {
            return null;
        }

        Object objetoPreco = oferta.getDeal().get("price");

        if (!(objetoPreco instanceof Map<?, ?> preco)) {
            return null;
        }

        Object moeda = preco.get("currency");

        return moeda == null ? null : moeda.toString();
    }

    private BigDecimal calcularEconomia(
            OfertaPesquisaITADDTO oferta) {

        Map<String, Object> deal = oferta.getDeal();

        Map<?, ?> preco =
                (Map<?, ?>) deal.get("price");

        Map<?, ?> precoOriginal =
                (Map<?, ?>) deal.get("regular");

        BigDecimal valorAtual = new BigDecimal(
                preco.get("amount").toString()
        );

        BigDecimal valorOriginal = new BigDecimal(
                precoOriginal.get("amount").toString()
        );

        return valorOriginal.subtract(valorAtual);
    }

    private boolean possuiPrecosValidos(
            OfertaPesquisaITADDTO oferta) {

        if (oferta == null || oferta.getDeal() == null) {
            return false;
        }

        Object preco = oferta.getDeal().get("price");
        Object regular = oferta.getDeal().get("regular");

        if (!(preco instanceof Map<?, ?> mapaPreco)
                || !(regular instanceof Map<?, ?> mapaRegular)) {
            return false;
        }

        try {

            new BigDecimal(
                    mapaPreco.get("amount").toString()
            );

            new BigDecimal(
                    mapaRegular.get("amount").toString()
            );

            return true;

        } catch (RuntimeException erro) {
            return false;
        }
    }

    /**
     * Consulta ofertas da ITAD priorizando a economia absoluta.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaPesquisaITADDTO> buscarMelhoresOfertas() {

        return buscarMelhoresOfertas(QUANTIDADE_PADRAO);
    }

    /**
     * Consulta ofertas da ITAD priorizando a economia absoluta.
     *
     * @param quantidade quantidade solicitada de resultados
     * @return lista de resultados da consulta
     */
    public List<OfertaPesquisaITADDTO> buscarMelhoresOfertas(
            int quantidade) {

        return consultarOfertas(null, quantidade);
    }

    /**
     * Consulta ofertas associadas à loja informada.
     *
     * @param identificadorLojaITAD identificador da loja na ITAD
     * @return lista de resultados da consulta
     */
    public List<OfertaPesquisaITADDTO> buscarOfertasPorLoja(
            Integer identificadorLojaITAD) {

        return buscarOfertasPorLoja(
                identificadorLojaITAD,
                QUANTIDADE_PADRAO
        );
    }

    /**
     * Consulta ofertas associadas à loja informada.
     *
     * @param identificadorLojaITAD identificador da loja na ITAD
     * @param quantidade quantidade solicitada de resultados
     * @return lista de resultados da consulta
     */
    public List<OfertaPesquisaITADDTO> buscarOfertasPorLoja(
            Integer identificadorLojaITAD,
            int quantidade) {

        if (identificadorLojaITAD == null) {

            throw new IllegalArgumentException(
                    "Identificador da loja não informado."
            );
        }

        return consultarOfertas(
                identificadorLojaITAD,
                quantidade
        );
    }

    private List<OfertaPesquisaITADDTO> consultarOfertas(
            Integer identificadorLojaITAD,
            int quantidade) {

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        List<OfertaPesquisaITADDTO> ofertas =
                new ArrayList<>();

        int offset = 0;

        while (offset < QUANTIDADE_MAXIMA_CONSULTA) {

            final int offsetAtual = offset;

            Map<String, Object> parametros;

            if (identificadorLojaITAD == null) {

                parametros = Map.of(
                        "country", "BR",
                        "offset", offsetAtual,
                        "limit", LIMITE_PAGINA,
                        "sort", "-cut",
                        "mature", false,
                        "filter", Map.of(
                                "type", List.of(1, 2)
                        )
                );

            } else {

                parametros = Map.of(
                        "country", "BR",
                        "offset", offsetAtual,
                        "limit", LIMITE_PAGINA,
                        "sort", "-cut",
                        "mature", false,
                        "shops", List.of(identificadorLojaITAD),
                        "filter", Map.of(
                                "type", List.of(1, 2)
                        )
                );
            }

            RespostaOfertasITADDTO resposta =
                    restClient.post()
                            .uri("/deals/v2")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("ITAD-API-Key", apiKey)
                            .body(parametros)
                            .retrieve()
                            .body(RespostaOfertasITADDTO.class);

            if (resposta == null
                    || resposta.getList() == null
                    || resposta.getList().isEmpty()) {

                break;
            }

            ofertas.addAll(resposta.getList());

            if (!Boolean.TRUE.equals(resposta.getHasMore())
                    || resposta.getNextOffset() == null
                    || resposta.getNextOffset() <= offset) {

                break;
            }

            offset = resposta.getNextOffset();
        }

        ofertas.removeIf(oferta ->
                !"BRL".equals(obterMoeda(oferta))
                || !possuiPrecosValidos(oferta)
        );

        ofertas.sort(
                Comparator.<OfertaPesquisaITADDTO, BigDecimal>
                comparing(this::calcularEconomia)
                .reversed()
        );

        if (ofertas.size() > quantidade) {

            return new ArrayList<>(
                    ofertas.subList(0, quantidade)
            );
        }

        return ofertas;
    }

    /**
     * Consulta as lojas disponíveis na ITAD para a região brasileira.
     *
     * @return lista de resultados da consulta
     */
    public List<LojaPesquisaITADDTO> buscarLojas() {

        List<LojaPesquisaITADDTO> resposta =
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/service/shops/v1")
                                .queryParam("country", "BR")
                                .build())
                        .retrieve()
                        .body(
                            new ParameterizedTypeReference<
                                List<LojaPesquisaITADDTO>>() {}
                        );

        return resposta;
    }

    /**
     * Consulta as ofertas do jogo pelo identificador ITAD.
     *
     * @param jogoId identificador do jogo
     * @return lista de resultados da consulta
     */
    public List<OfertaLojaITADDTO> buscarOfertasPorJogo(
            String jogoId) {

        if (jogoId == null || jogoId.isBlank()) {

            throw new IllegalArgumentException(
                    "Identificador ITAD não informado."
            );
        }

        List<String> jogos = List.of(jogoId);

        List<RespostaPrecosJogoITADDTO> resposta =
                restClient.post()
                        .uri(uriBuilder -> uriBuilder
                                .path("/games/prices/v3")
                                .queryParam("country", "BR")
                                .build())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("ITAD-API-Key", apiKey)
                        .body(jogos.toArray(new String[0]))
                        .retrieve()
                        .body(
                            new ParameterizedTypeReference<
                                List<RespostaPrecosJogoITADDTO>>() {}
                        );

        if (resposta == null
                || resposta.size() != 1
                || resposta.get(0) == null
                || resposta.get(0).getDeals() == null) {

            throw new IllegalStateException(
                    "Resposta inválida da ITAD ao consultar preços do jogo: "
                    + jogoId
            );
        }

        List<OfertaLojaITADDTO> ofertas =
                new ArrayList<>(
                        resposta.get(0).getDeals()
                );

        ofertas.removeIf(oferta ->
                !oferta.getPrice()
                        .get("currency")
                        .toString()
                        .equals("BRL")
        );

        ofertas.sort(
                Comparator.<OfertaLojaITADDTO, BigDecimal>
                comparing(oferta -> {

                    BigDecimal precoAtual = new BigDecimal(
                            oferta.getPrice()
                                    .get("amount")
                                    .toString()
                    );

                    BigDecimal precoOriginal = new BigDecimal(
                            oferta.getRegular()
                                    .get("amount")
                                    .toString()
                    );

                    return precoOriginal.subtract(precoAtual);

                }).reversed()
        );

        return ofertas;
    }
    

public List<RespostaPrecosJogoITADDTO> buscarPrecosEmLote(
        List<String> identificadoresITAD) {

    if (identificadoresITAD == null || identificadoresITAD.isEmpty()) {
        return List.of();
    }

    List<String> identificadores = identificadoresITAD.stream()
            .filter(id -> id != null && !id.isBlank())
            .distinct()
            .toList();

    if (identificadores.isEmpty()) {
        return List.of();
    }

    List<RespostaPrecosJogoITADDTO> resultados = new ArrayList<>();

    int limitePorRequisicao = 200;

    for (int inicio = 0;
            inicio < identificadores.size();
            inicio += limitePorRequisicao) {

        int fim = Math.min(
                inicio + limitePorRequisicao,
                identificadores.size()
        );

        List<String> lote = identificadores.subList(inicio, fim);

        List<RespostaPrecosJogoITADDTO> resposta =
                restClient.post()
	                .uri(uriBuilder -> uriBuilder
	                        .path("/games/prices/v3")
	                        .queryParam("country", "BR")
	                        .build())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("ITAD-API-Key", apiKey)
                        .body(lote)
                        .retrieve()
                        .body(
                                new ParameterizedTypeReference<
                                        List<RespostaPrecosJogoITADDTO>>() {}
                        );

        if (resposta != null) {
            resultados.addAll(resposta);
        }
    }

    return resultados;
}

    /**
     * Pesquisa o identificador ITAD a partir do identificador Steam.
     *
     * @param appId identificador do aplicativo na Steam
     * @return identificador ITAD encontrado, quando disponível
     */
    public String buscarIdentificadorPorSteamAppId(Long appId) {
        if (appId == null || appId <= 0) return null;
        Map<String, Object> resposta = restClient.get()
                .uri(b -> b.path("/games/lookup/v1").queryParam("appid", appId).build())
                .header("ITAD-API-Key", apiKey).retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        if (resposta != null && Boolean.TRUE.equals(resposta.get("found"))
                && resposta.get("game") instanceof Map<?, ?> jogo
                && jogo.get("id") instanceof String id) return id;
        return null;
    }
}

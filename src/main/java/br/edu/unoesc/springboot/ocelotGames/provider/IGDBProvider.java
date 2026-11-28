
package br.edu.unoesc.springboot.ocelotGames.provider;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.TwitchTokenDTO;

/**
 * Realiza consultas ao catálogo IGDB utilizando a autenticação da Twitch.
 */
@Component
public class IGDBProvider {

    private static final int LIMITE_LOTE = 100;
    private static final int LIMITE_DATAS = 500;
    private static final int PLATAFORMA_PC = 6;

    private final RestClient restClient;
    private final TwitchAuthProvider twitchAuthProvider;

    @Value("${igdb.client-id}")
    private String clientId;

    public IGDBProvider(
            RestClient.Builder builder,
            TwitchAuthProvider twitchAuthProvider) {

        this.restClient = builder
                .baseUrl("https://api.igdb.com/v4")
                .build();

        this.twitchAuthProvider = twitchAuthProvider;
    }

    private void verificarLimitePesquisaNome(int limite) {
    	
		if(limite <= 0 || limite > 100) {
		    		
		    		throw new IllegalArgumentException("Limite inválido.");
		    		
		    	}
        }
    
    private List<JogoPesquisaDTO> obterRespostaPesquisaNome(String consulta, TwitchTokenDTO token){
    	
    	List<JogoPesquisaDTO> resposta = restClient.post()
                .uri("/games")
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + token.getAccessToken())
                .contentType(MediaType.TEXT_PLAIN)
                .body(consulta)
                .retrieve()
                .body(new ParameterizedTypeReference<List<JogoPesquisaDTO>>() {});
    	
    	return resposta == null ? List.of() : resposta;
    	
    }
    
    /**
     * Pesquisa jogos pelo título no catálogo externo.
     *
     * @param nome nome utilizado na consulta
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> pesquisarJogoPorNome(String nome) {

    	return pesquisarJogoPorNome(nome, 10);
    }
    
    /**
     * Pesquisa jogos pelo título no catálogo externo.
     *
     * @param nome nome utilizado na consulta
     * @param limite limite de resultados
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> pesquisarJogoPorNome(String nome, int limite) {

    	verificarLimitePesquisaNome(limite);
    	
        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        String consulta = "search \"" + nome + "\";"
                + " fields name, summary, cover.url, rating, rating_count, first_release_date;"
                + " limit " + limite + ";";

        return obterRespostaPesquisaNome(consulta, token);
    }
    
    /**
     * Pesquisa jogos de PC na IGDB pelo nome informado.
     *
     * @param nome nome utilizado na consulta
     * @param limite limite de resultados
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> pesquisarJogosPCPorNome(String nome, int limite){
    	
    	verificarLimitePesquisaNome(limite);
    	
        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        String consulta = "search \"" + nome + "\";"
                + " fields name, summary, cover.url, rating, rating_count, first_release_date;"
                + " where platforms = (" + PLATAFORMA_PC + ");"
                + " limit " + limite + ";";

        return obterRespostaPesquisaNome(consulta, token);
    	
    }

    /**
     * Consulta um jogo pelo identificador da IGDB.
     *
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resultado da operação
     */
    public JogoPesquisaDTO pesquisarJogoPorIdentificadorIGDB(
            Long identificadorIGDB) {

        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        String consulta = "fields name, summary, cover.url, rating, rating_count, first_release_date;"
                + " where id = " + identificadorIGDB + ";";

        List<JogoPesquisaDTO> resposta = restClient.post()
                .uri("/games")
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + token.getAccessToken())
                .contentType(MediaType.TEXT_PLAIN)
                .body(consulta)
                .retrieve()
                .body(new ParameterizedTypeReference<List<JogoPesquisaDTO>>() {});

        return resposta == null || resposta.isEmpty()
                ? null
                : resposta.get(0);
    }

    /**
     * Consulta os jogos correspondentes aos identificadores informados.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> buscarJogosPorIdentificadores(
            List<Long> identificadoresIGDB) {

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

        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        List<JogoPesquisaDTO> resultados = new ArrayList<>();

        for (int inicio = 0;
                inicio < identificadores.size();
                inicio += LIMITE_LOTE) {

            int fim = Math.min(
                    inicio + LIMITE_LOTE,
                    identificadores.size()
            );

            List<Long> lote = identificadores.subList(
                    inicio,
                    fim
            );

            String ids = lote.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));

            String consulta =
                    "fields name, summary, cover.url, rating, rating_count, first_release_date;"
                    + " where id = (" + ids + ");"
                    + " limit " + lote.size() + ";";

            List<JogoPesquisaDTO> resposta = restClient.post()
                    .uri("/games")
                    .header("Client-ID", clientId)
                    .header(
                            "Authorization",
                            "Bearer " + token.getAccessToken()
                    )
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(consulta)
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<
                                    List<JogoPesquisaDTO>>() {}
                    );

            if (resposta != null) {
                resultados.addAll(resposta);
            }
        }

        return resultados;
    }

    /**
     * Consulta os anos de lançamento para PC dos jogos informados.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return anos de lançamento para PC agrupados por identificador IGDB
     */
    public Map<Long, Set<Integer>> buscarAnosLancamentoPC(
            List<Long> identificadoresIGDB) {

        if (identificadoresIGDB == null
                || identificadoresIGDB.isEmpty()) {
            return Map.of();
        }

        List<Long> identificadores = identificadoresIGDB.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();

        if (identificadores.isEmpty()) {
            return Map.of();
        }

        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        Map<Long, Set<Integer>> anosPorJogo = new HashMap<>();

        for (int inicio = 0;
                inicio < identificadores.size();
                inicio += LIMITE_LOTE) {

            int fim = Math.min(
                    inicio + LIMITE_LOTE,
                    identificadores.size()
            );

            List<Long> lote = identificadores.subList(inicio, fim);

            String ids = lote.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));

            int offset = 0;

            while (true) {

                String consulta =
                        "fields game, platform, y;"
                        + " where platform = " + PLATAFORMA_PC
                        + " & game = (" + ids + ")"
                        + " & y != null;"
                        + " limit " + LIMITE_DATAS + ";"
                        + " offset " + offset + ";";

                List<Map<String, Object>> resposta = restClient.post()
                        .uri("/release_dates")
                        .header("Client-ID", clientId)
                        .header(
                                "Authorization",
                                "Bearer " + token.getAccessToken()
                        )
                        .contentType(MediaType.TEXT_PLAIN)
                        .body(consulta)
                        .retrieve()
                        .body(
                                new ParameterizedTypeReference<
                                        List<Map<String, Object>>>() {}
                        );

                if (resposta == null || resposta.isEmpty()) {
                    break;
                }

                for (Map<String, Object> registro : resposta) {

                    if (registro == null) {
                        continue;
                    }

                    Object jogo = registro.get("game");
                    Object ano = registro.get("y");

                    if (!(jogo instanceof Number identificador)
                            || !(ano instanceof Number numeroAno)) {
                        continue;
                    }

                    long id = identificador.longValue();
                    int anoLancamento = numeroAno.intValue();

                    if (anoLancamento <= 0) {
                        continue;
                    }

                    anosPorJogo
                            .computeIfAbsent(
                                    id,
                                    chave -> new LinkedHashSet<>()
                            )
                            .add(anoLancamento);
                }

                if (resposta.size() < LIMITE_DATAS) {
                    break;
                }

                offset += LIMITE_DATAS;
            }
        }

        return anosPorJogo;
    }

    /**
     * Consulta os identificadores de jogos em alta na IGDB.
     *
     * @return resultado da operação
     */
    public Set<Long> buscarJogosEmAlta() {

        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        String consulta = "fields game_id, value, popularity_type;"
                + " where popularity_type = 3;"
                + " sort value desc;"
                + " limit 500;";

        List<Map<String, Object>> resposta = restClient.post()
                .uri("/popularity_primitives")
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + token.getAccessToken())
                .contentType(MediaType.TEXT_PLAIN)
                .body(consulta)
                .retrieve()
                .body(
                        new ParameterizedTypeReference<
                                List<Map<String, Object>>>() {}
                );

        Set<Long> identificadores = new LinkedHashSet<>();

        if (resposta == null) {
            return identificadores;
        }

        for (Map<String, Object> registro : resposta) {

            Object identificador = registro.get("game_id");

            if (identificador instanceof Number numero) {
                identificadores.add(numero.longValue());
            }
        }

        return identificadores;
    }

    /**
     * Consulta candidatos à vitrine de lançamentos recentes.
     *
     * @param quantidade quantidade solicitada de resultados
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> buscarLancamentosRecentes(
            int quantidade) {

        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        LocalDate hoje = LocalDate.now(
                ZoneId.of("America/Sao_Paulo")
        );

        LocalDate dataInicial = hoje.minusDays(365);

        long timestampInicial = dataInicial
                .atStartOfDay(ZoneId.of("America/Sao_Paulo"))
                .toEpochSecond();

        long timestampFinal = hoje
                .plusDays(1)
                .atStartOfDay(ZoneId.of("America/Sao_Paulo"))
                .toEpochSecond();

        String consulta =
                "fields name, summary, cover.url, rating, rating_count, first_release_date;"
                + " where first_release_date >= " + timestampInicial
                + " & first_release_date < " + timestampFinal
                + " & rating != null"
                + " & rating_count > 0;"
                + " limit " + quantidade + ";";

        List<JogoPesquisaDTO> resposta = restClient.post()
                .uri("/games")
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + token.getAccessToken())
                .contentType(MediaType.TEXT_PLAIN)
                .body(consulta)
                .retrieve()
                .body(new ParameterizedTypeReference<List<JogoPesquisaDTO>>() {});

        return resposta == null ? List.of() : resposta;
    }

    /**
     * Consulta candidatos à vitrine de jogos aclamados.
     *
     * @param quantidade quantidade solicitada de resultados
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> buscarJogosAclamados(
            int quantidade) {

        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        String consulta =
                "fields name, summary, cover.url, rating, rating_count, first_release_date;"
                + " where rating > 90 & rating_count >= 100;"
                + " sort rating desc;"
                + " limit " + quantidade + ";";

        List<JogoPesquisaDTO> resposta = restClient.post()
                .uri("/games")
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + token.getAccessToken())
                .contentType(MediaType.TEXT_PLAIN)
                .body(consulta)
                .retrieve()
                .body(new ParameterizedTypeReference<List<JogoPesquisaDTO>>() {});

        return resposta == null ? List.of() : resposta;
    }

    /**
     * Consulta candidatos à vitrine de clássicos.
     *
     * @param quantidade quantidade solicitada de resultados
     * @return lista de resultados da consulta
     */
    public List<JogoPesquisaDTO> buscarJogosClassicos(
            int quantidade) {

        TwitchTokenDTO token = twitchAuthProvider.obterToken();

        LocalDate dataInicial = LocalDate.now(
                ZoneId.of("America/Sao_Paulo")
        ).minusYears(10);

        long timestampInicial = dataInicial
                .atStartOfDay(ZoneId.of("America/Sao_Paulo"))
                .toEpochSecond();

        String consulta =
                "fields name, summary, cover.url, rating, rating_count, first_release_date;"
                + " where first_release_date <= " + timestampInicial
                + " & rating != null"
                + " & rating >= 75"
                + " & rating_count >= 50;"
                + " sort rating_count desc;"
                + " limit " + quantidade + ";";

        List<JogoPesquisaDTO> resposta = restClient.post()
                .uri("/games")
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + token.getAccessToken())
                .contentType(MediaType.TEXT_PLAIN)
                .body(consulta)
                .retrieve()
                .body(new ParameterizedTypeReference<List<JogoPesquisaDTO>>() {});

        return resposta == null ? List.of() : resposta;
    }
    private List<Map<String, Object>> consultarMetadados(String endpoint, String consulta) {
        TwitchTokenDTO token = twitchAuthProvider.obterToken();
        List<Map<String, Object>> resposta = restClient.post().uri(endpoint)
                .header("Client-ID", clientId)
                .header("Authorization", "Bearer " + token.getAccessToken())
                .contentType(MediaType.TEXT_PLAIN).body(consulta).retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        return resposta == null ? List.of() : resposta;
    }

    /**
     * Consulta os identificadores Steam associados ao jogo na IGDB.
     *
     * @param id identificador do registro
     * @return identificadores Steam encontrados
     */
    public Set<Long> buscarSteamAppIds(Long id) {
        Set<Long> ids = new LinkedHashSet<>();
        if (id == null || id <= 0) return ids;
        for (Map<String, Object> registro : consultarMetadados("/external_games",
                "fields uid,url; where game = " + id + " & category = 1; limit 500;")) {
            Object uid = registro.get("uid");
            if (uid == null) continue;
            try {
                long app = Long.parseLong(uid.toString());
                if (app > 0) ids.add(app);
            } catch (NumberFormatException ignorado) { }
        }
        return ids;
    }

    /**
     * Consulta os títulos alternativos do jogo na IGDB.
     *
     * @param id identificador do registro
     * @return títulos alternativos encontrados
     */
    public Set<String> buscarTitulosAlternativos(Long id) {
        Set<String> nomes = new LinkedHashSet<>();
        if (id == null || id <= 0) return nomes;
        for (Map<String, Object> registro : consultarMetadados("/alternative_names",
                "fields name; where game = " + id + "; limit 500;")) {
            if (registro.get("name") instanceof String nome && !nome.isBlank()) nomes.add(nome);
        }
        return nomes;
    }
}

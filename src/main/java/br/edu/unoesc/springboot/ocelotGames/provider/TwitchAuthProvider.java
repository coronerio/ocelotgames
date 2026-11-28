package br.edu.unoesc.springboot.ocelotGames.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import br.edu.unoesc.springboot.ocelotGames.dto.TwitchTokenDTO;

/**
 * Obtém o token de acesso necessário às consultas da IGDB.
 */
@Component
public class TwitchAuthProvider {

    private final RestClient restClient;

    @Value("${igdb.client-id}")
    private String clientId;

    @Value("${igdb.client-secret}")
    private String clientSecret;

    public TwitchAuthProvider(RestClient.Builder builder) {
        this.restClient = builder.build();
    }
    
    /**
     * Solicita um token de acesso à Twitch.
     *
     * @return dados do token de acesso
     */
    public TwitchTokenDTO obterToken() {

        MultiValueMap<String, String> dados = new LinkedMultiValueMap<>();

        dados.add("client_id", clientId);
        dados.add("client_secret", clientSecret);
        dados.add("grant_type", "client_credentials");

        TwitchTokenDTO resposta = restClient.post()
                .uri("https://id.twitch.tv/oauth2/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(dados)
                .retrieve()
                .body(TwitchTokenDTO.class);

        return resposta;
    }

}
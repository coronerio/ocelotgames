package br.edu.unoesc.springboot.ocelotGames.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa os dados do token de autenticação da Twitch.
 */
public class TwitchTokenDTO {

	@JsonProperty("access_token")
	private String accessToken;
	
	@JsonProperty("expires_in")
	private Long expiresIn;
	
	@JsonProperty("token_type")
	private String tokenType;
	
	public TwitchTokenDTO() {
		
	}

	public TwitchTokenDTO(String accessToken, Long expiresIn, String tokenType) {
		super();
		this.accessToken = accessToken;
		this.expiresIn = expiresIn;
		this.tokenType = tokenType;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public Long getExpiresIn() {
		return expiresIn;
	}

	public void setExpiresIn(Long expiresIn) {
		this.expiresIn = expiresIn;
	}

	public String getTokenType() {
		return tokenType;
	}

	public void setTokenType(String tokenType) {
		this.tokenType = tokenType;
	}
		
}

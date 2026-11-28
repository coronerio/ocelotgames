package br.edu.unoesc.springboot.ocelotGames.dto;

/**
 * Transporta informações de uma loja.
 */
public class LojaDTO {

	private String identificadorExterno;
	
	private String nome;
	
	private String url;
	
	private String logoUrl;
	
	private Boolean ativo;

	public LojaDTO() {
		
	}

	public LojaDTO(String identificadorExterno, String nome, String url, String logoUrl, Boolean ativo) {
		super();
		this.identificadorExterno = identificadorExterno;
		this.nome = nome;
		this.url = url;
		this.logoUrl = logoUrl;
		this.ativo = ativo;
	}

	public String getIdentificadorExterno() {
		return identificadorExterno;
	}

	public void setIdentificadorExterno(String identificadorExterno) {
		this.identificadorExterno = identificadorExterno;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getLogoUrl() {
		return logoUrl;
	}

	public void setLogoUrl(String logoUrl) {
		this.logoUrl = logoUrl;
	}

	public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}
	
}

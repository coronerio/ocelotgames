package br.edu.unoesc.springboot.ocelotGames.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;

/**
 * Entidade que representa uma loja de jogos digitais.
 */
@Entity
@SequenceGenerator(name = "seq_loja", sequenceName = "seq_loja", allocationSize = 1, initialValue = 1)
public class Loja {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_loja")
	private Long id;
	
	@Column(unique = true, nullable = false)
	private String identificadorExterno;
	
	@Column(nullable = false)
	private String nome;
	
	private String url;
	
	private String logoUrl;
	
	@Column(nullable = false)
	private Boolean ativo = true;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

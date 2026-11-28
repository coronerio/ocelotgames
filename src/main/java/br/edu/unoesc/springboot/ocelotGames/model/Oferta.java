package br.edu.unoesc.springboot.ocelotGames.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;

/**
 * Entidade que representa o preço e a disponibilidade de um jogo em uma loja.
 */
@Entity
@SequenceGenerator(name = "seq_oferta", sequenceName = "seq_oferta", allocationSize = 1, initialValue = 1)
public class Oferta {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_oferta")
	private Long id;
	
	@ManyToOne
	@JoinColumn(name = "jogo_id", nullable = false)
	private Jogo jogo;

	@ManyToOne
	@JoinColumn(name = "loja_id", nullable = false)
	private Loja loja;
		
	@Column(nullable = false)
	private String identificadorExterno;
	
	@Column(nullable = false)
	private BigDecimal precoAtual;
	
	@Column(nullable = false)
	private BigDecimal precoOriginal;
	
	@Column(nullable = false)
	private BigDecimal percentualDesconto;
	
	@Column(nullable = false, length = 3)
	private String moeda;
	
	private String urlOferta;
	
	@Column(nullable = false)
	private LocalDateTime dataConsulta;
	
	@Column(nullable = false)
	private Boolean disponivel = true;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Jogo getJogo() {
		return jogo;
	}

	public void setJogo(Jogo jogo) {
		this.jogo = jogo;
	}

	public Loja getLoja() {
		return loja;
	}

	public void setLoja(Loja loja) {
		this.loja = loja;
	}

	public String getIdentificadorExterno() {
		return identificadorExterno;
	}

	public void setIdentificadorExterno(String identificadorExterno) {
		this.identificadorExterno = identificadorExterno;
	}

	public BigDecimal getPrecoAtual() {
		return precoAtual;
	}

	public void setPrecoAtual(BigDecimal precoAtual) {
		this.precoAtual = precoAtual;
	}

	public BigDecimal getPrecoOriginal() {
		return precoOriginal;
	}

	public void setPrecoOriginal(BigDecimal precoOriginal) {
		this.precoOriginal = precoOriginal;
	}

	public BigDecimal getPercentualDesconto() {
		return percentualDesconto;
	}

	public void setPercentualDesconto(BigDecimal percentualDesconto) {
		this.percentualDesconto = percentualDesconto;
	}

	public String getMoeda() {
		return moeda;
	}

	public void setMoeda(String moeda) {
		this.moeda = moeda;
	}

	public String getUrlOferta() {
		return urlOferta;
	}

	public void setUrlOferta(String urlOferta) {
		this.urlOferta = urlOferta;
	}

	public LocalDateTime getDataConsulta() {
		return dataConsulta;
	}

	public void setDataConsulta(LocalDateTime dataConsulta) {
		this.dataConsulta = dataConsulta;
	}

	public Boolean getDisponivel() {
		return disponivel;
	}

	public void setDisponivel(Boolean disponivel) {
		this.disponivel = disponivel;
	}
	
}

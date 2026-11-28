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
 * Entidade que representa um registro de preço associado a uma oferta.
 */
@Entity
@SequenceGenerator(name = "seq_historico", sequenceName = "seq_historico", allocationSize = 1, initialValue = 1)
public class HistoricoPreco {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_historico")
	private Long id;
	
	@ManyToOne
	@JoinColumn(name = "oferta_id", nullable = false)
	private Oferta oferta;
	
	@Column(nullable = false)
	private BigDecimal preco;
	
	@Column(nullable = false)
	private BigDecimal percentualDesconto;
	
	@Column(nullable = false, length = 3)
	private String moeda;
	
	@Column(nullable = false)
	private LocalDateTime dataRegistro;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Oferta getOferta() {
		return oferta;
	}

	public void setOferta(Oferta oferta) {
		this.oferta = oferta;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public void setPreco(BigDecimal preco) {
		this.preco = preco;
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

	public LocalDateTime getDataRegistro() {
		return dataRegistro;
	}

	public void setDataRegistro(LocalDateTime dataRegistro) {
		this.dataRegistro = dataRegistro;
	}

}

package br.edu.unoesc.springboot.ocelotGames.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transporta os dados de um registro de histórico de preços.
 */
public class HistoricoPrecoDTO {

	private BigDecimal preco;
	
	private BigDecimal percentualDesconto;
	
	private String moeda;
	
	private LocalDateTime dataRegistro;

	public HistoricoPrecoDTO() {
		super();
	}

	public HistoricoPrecoDTO(BigDecimal preco, BigDecimal percentualDesconto, String moeda,
			LocalDateTime dataRegistro) {
		super();
		this.preco = preco;
		this.percentualDesconto = percentualDesconto;
		this.moeda = moeda;
		this.dataRegistro = dataRegistro;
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

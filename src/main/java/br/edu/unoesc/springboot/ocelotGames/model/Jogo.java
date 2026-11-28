package br.edu.unoesc.springboot.ocelotGames.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;

/**
 * Entidade que representa um jogo e seus identificadores nos catálogos externos.
 */
@Entity
@SequenceGenerator(name = "seq_jogo", sequenceName = "seq_jogo", allocationSize = 1, initialValue = 1)
public class Jogo {
	
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_jogo")
	private Long id;
	
	@Column(unique = true, nullable = false)
	private Long identificadorIGDB;
	
	@Column(nullable = false)
	private String nome;
	
	@Column(columnDefinition = "TEXT")
	private String descricao;

    private LocalDate dataLancamento;
	
    private BigDecimal avaliacao;
    
    private Integer quantidadeAvaliacoes;

	private String imagemURL;
	
	@Column(nullable = false)
	private String identificadorITAD;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getIdentificadorIGDB() {
		return identificadorIGDB;
	}

	public void setIdentificadorIGDB(Long identificadorIGDB) {
		this.identificadorIGDB = identificadorIGDB;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public LocalDate getDataLancamento() {
		return dataLancamento;
	}

	public void setDataLancamento(LocalDate dataLancamento) {
		this.dataLancamento = dataLancamento;
	}

	public BigDecimal getAvaliacao() {
		return avaliacao;
	}

	public void setAvaliacao(BigDecimal avaliacao) {
		this.avaliacao = avaliacao;
	}

	public Integer getQuantidadeAvaliacoes() {
		return quantidadeAvaliacoes;
	}

	public void setQuantidadeAvaliacoes(Integer quantidadeAvaliacoes) {
		this.quantidadeAvaliacoes = quantidadeAvaliacoes;
	}

	public String getImagemURL() {
		return imagemURL;
	}

	public void setImagemURL(String imagemURL) {
		this.imagemURL = imagemURL;
	}

	public String getIdentificadorITAD() {
		return identificadorITAD;
	}

	public void setIdentificadorITAD(String identificadorITAD) {
		this.identificadorITAD = identificadorITAD;
	}
	
}

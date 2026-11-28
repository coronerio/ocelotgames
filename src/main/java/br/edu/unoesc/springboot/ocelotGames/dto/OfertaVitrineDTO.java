
package br.edu.unoesc.springboot.ocelotGames.dto;

import java.math.BigDecimal;

/**
 * Reúne informações de jogos e ofertas para exibição nas vitrines.
 */
public class OfertaVitrineDTO {

    private String identificadorITAD;
    private String titulo;
    private String imagemURL;

    private BigDecimal precoAtual;
    private BigDecimal precoOriginal;
    private BigDecimal percentualDesconto;
    private BigDecimal economiaAbsoluta;

    private String nomeLoja;
    private String logoLojaURL;
    private String urlOferta;

    private Long identificadorIGDB;
    
    private Integer identificadorLojaITAD;
    private String moeda;

    public OfertaVitrineDTO() {
    }

    public String getIdentificadorITAD() {
        return identificadorITAD;
    }

    public void setIdentificadorITAD(String identificadorITAD) {
        this.identificadorITAD = identificadorITAD;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getImagemURL() {
        return imagemURL;
    }

    public void setImagemURL(String imagemURL) {
        this.imagemURL = imagemURL;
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

    public BigDecimal getEconomiaAbsoluta() {
        return economiaAbsoluta;
    }

    public void setEconomiaAbsoluta(BigDecimal economiaAbsoluta) {
        this.economiaAbsoluta = economiaAbsoluta;
    }

    public String getNomeLoja() {
        return nomeLoja;
    }

    public void setNomeLoja(String nomeLoja) {
        this.nomeLoja = nomeLoja;
    }

    public String getLogoLojaURL() {
        return logoLojaURL;
    }

    public void setLogoLojaURL(String logoLojaURL) {
        this.logoLojaURL = logoLojaURL;
    }

    public String getUrlOferta() {
        return urlOferta;
    }

    public void setUrlOferta(String urlOferta) {
        this.urlOferta = urlOferta;
    }

    public Long getIdentificadorIGDB() {
        return identificadorIGDB;
    }

    public void setIdentificadorIGDB(Long identificadorIGDB) {
        this.identificadorIGDB = identificadorIGDB;
    }

	public Integer getIdentificadorLojaITAD() {
		return identificadorLojaITAD;
	}

	public void setIdentificadorLojaITAD(Integer identificadorLojaITAD) {
		this.identificadorLojaITAD = identificadorLojaITAD;
	}

	public String getMoeda() {
		return moeda;
	}

	public void setMoeda(String moeda) {
		this.moeda = moeda;
	}
}


package br.edu.unoesc.springboot.ocelotGames.dto;

import java.math.BigDecimal;

/**
 * Transporta informações de uma oferta persistida.
 */
public class OfertaDTO {

    private String identificadorExterno;

    private Long identificadorJogo;

    private Long identificadorLoja;

    private String nomeJogo;

    private String nomeLoja;

    private BigDecimal precoAtual;

    private BigDecimal precoOriginal;

    private BigDecimal percentualDesconto;

    private String moeda;

    private String urlOferta;

    private String imagemUrl;

    public OfertaDTO() {

    }

    public OfertaDTO(String identificadorExterno, Long identificadorJogo,
            Long identificadorLoja, String nomeJogo, String nomeLoja,
            BigDecimal precoAtual, BigDecimal precoOriginal,
            BigDecimal percentualDesconto, String moeda,
            String urlOferta, String imagemUrl) {

        this.identificadorExterno = identificadorExterno;
        this.identificadorJogo = identificadorJogo;
        this.identificadorLoja = identificadorLoja;
        this.nomeJogo = nomeJogo;
        this.nomeLoja = nomeLoja;
        this.precoAtual = precoAtual;
        this.precoOriginal = precoOriginal;
        this.percentualDesconto = percentualDesconto;
        this.moeda = moeda;
        this.urlOferta = urlOferta;
        this.imagemUrl = imagemUrl;
    }

    public String getIdentificadorExterno() {
        return identificadorExterno;
    }

    public void setIdentificadorExterno(String identificadorExterno) {
        this.identificadorExterno = identificadorExterno;
    }

    public Long getIdentificadorJogo() {
        return identificadorJogo;
    }

    public void setIdentificadorJogo(Long identificadorJogo) {
        this.identificadorJogo = identificadorJogo;
    }

    public Long getIdentificadorLoja() {
        return identificadorLoja;
    }

    public void setIdentificadorLoja(Long identificadorLoja) {
        this.identificadorLoja = identificadorLoja;
    }

    public String getNomeJogo() {
        return nomeJogo;
    }

    public void setNomeJogo(String nomeJogo) {
        this.nomeJogo = nomeJogo;
    }

    public String getNomeLoja() {
        return nomeLoja;
    }

    public void setNomeLoja(String nomeLoja) {
        this.nomeLoja = nomeLoja;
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

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }
}

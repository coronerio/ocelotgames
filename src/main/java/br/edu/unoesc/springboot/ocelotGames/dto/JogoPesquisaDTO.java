
package br.edu.unoesc.springboot.ocelotGames.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa informações de jogos retornadas pelo catálogo IGDB.
 */
public class JogoPesquisaDTO {

    @JsonProperty("id")
    private Long identificadorIGDB;

    @JsonProperty("name")
    private String nome;

    @JsonProperty("summary")
    private String descricao;

    private LocalDate dataLancamento;

    private String imagemUrl;

    @JsonProperty("rating")
    private BigDecimal avaliacao;

    @JsonProperty("rating_count")
    private Integer quantidadeAvaliacoes;

    public JogoPesquisaDTO() {
    }

    public JogoPesquisaDTO(
            Long identificadorIGDB,
            String nome,
            String descricao,
            LocalDate dataLancamento,
            String imagemUrl,
            BigDecimal avaliacao,
            Integer quantidadeAvaliacoes) {

        this.identificadorIGDB = identificadorIGDB;
        this.nome = nome;
        this.descricao = descricao;
        this.dataLancamento = dataLancamento;
        this.imagemUrl = imagemUrl;
        this.avaliacao = avaliacao;
        this.quantidadeAvaliacoes = quantidadeAvaliacoes;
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

    @JsonProperty(
            value = "first_release_date",
            access = JsonProperty.Access.WRITE_ONLY
    )
    public void setFirstReleaseDate(Long timestamp) {

        if (timestamp == null) {
            this.dataLancamento = null;
            return;
        }

        this.dataLancamento = Instant
                .ofEpochSecond(timestamp)
                .atZone(ZoneOffset.UTC)
                .toLocalDate();
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    @JsonProperty("cover")
    public void setCover(Map<String, String> cover) {

        if (cover != null && cover.get("url") != null) {

            String url = cover.get("url")
                    .replace("t_thumb", "t_cover_big");

            this.imagemUrl = url.startsWith("//")
                    ? "https:" + url
                    : url;
        }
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
}

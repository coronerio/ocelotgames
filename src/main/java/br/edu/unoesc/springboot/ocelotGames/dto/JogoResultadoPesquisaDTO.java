
package br.edu.unoesc.springboot.ocelotGames.dto;

import java.time.LocalDate;

/**
 * Representa o resultado da pesquisa e da validação de correspondência de um jogo.
 */
public class JogoResultadoPesquisaDTO {

    private Long identificadorIGDB;
    private String identificadorITAD;
    private String nome;
    private String imagemUrl;
    private LocalDate dataLancamento;
    private boolean correspondenciaValidada;

    public JogoResultadoPesquisaDTO() {
    }

    public JogoResultadoPesquisaDTO(
            Long identificadorIGDB,
            String identificadorITAD,
            String nome,
            String imagemUrl,
            LocalDate dataLancamento,
            boolean correspondenciaValidada) {

        this.identificadorIGDB = identificadorIGDB;
        this.identificadorITAD = identificadorITAD;
        this.nome = nome;
        this.imagemUrl = imagemUrl;
        this.dataLancamento = dataLancamento;
        this.correspondenciaValidada = correspondenciaValidada;
    }

    public Long getIdentificadorIGDB() {
        return identificadorIGDB;
    }

    public void setIdentificadorIGDB(Long identificadorIGDB) {
        this.identificadorIGDB = identificadorIGDB;
    }

    public String getIdentificadorITAD() {
        return identificadorITAD;
    }

    public void setIdentificadorITAD(String identificadorITAD) {
        this.identificadorITAD = identificadorITAD;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public LocalDate getDataLancamento() {
        return dataLancamento;
    }

    public void setDataLancamento(LocalDate dataLancamento) {
        this.dataLancamento = dataLancamento;
    }

    public boolean isCorrespondenciaValidada() {
        return correspondenciaValidada;
    }

    public void setCorrespondenciaValidada(
            boolean correspondenciaValidada) {

        this.correspondenciaValidada = correspondenciaValidada;
    }
}

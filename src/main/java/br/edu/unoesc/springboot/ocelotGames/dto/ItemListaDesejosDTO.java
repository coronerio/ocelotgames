
package br.edu.unoesc.springboot.ocelotGames.dto;

import java.time.LocalDateTime;

/**
 * Transporta informações de um jogo adicionado à lista de desejos.
 */
public class ItemListaDesejosDTO {

    private Long id;
    private Long jogoId;
    private Long identificadorIGDB;
    private String identificadorITAD;
    private String nome;
    private String imagemUrl;
    private LocalDateTime dataAdicao;

    public ItemListaDesejosDTO() {
    }

    public ItemListaDesejosDTO(
            Long id,
            Long jogoId,
            Long identificadorIGDB,
            String identificadorITAD,
            String nome,
            String imagemUrl,
            LocalDateTime dataAdicao) {

        this.id = id;
        this.jogoId = jogoId;
        this.identificadorIGDB = identificadorIGDB;
        this.identificadorITAD = identificadorITAD;
        this.nome = nome;
        this.imagemUrl = imagemUrl;
        this.dataAdicao = dataAdicao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getJogoId() {
        return jogoId;
    }

    public void setJogoId(Long jogoId) {
        this.jogoId = jogoId;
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

    public LocalDateTime getDataAdicao() {
        return dataAdicao;
    }

    public void setDataAdicao(LocalDateTime dataAdicao) {
        this.dataAdicao = dataAdicao;
    }
}


package br.edu.unoesc.springboot.ocelotGames.dto;

public class UsuarioAtualizacaoDTO {

    private String nome;

    public UsuarioAtualizacaoDTO() {

    }

    public UsuarioAtualizacaoDTO(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}

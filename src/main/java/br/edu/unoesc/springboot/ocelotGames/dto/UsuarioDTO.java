
package br.edu.unoesc.springboot.ocelotGames.dto;

import java.time.LocalDateTime;

/**
 * Transporta informações do usuário sem expor sua senha.
 */
public class UsuarioDTO {

    private Long id;

    private String nome;

    private LocalDateTime dataCadastro;

    public UsuarioDTO() {

    }

    public UsuarioDTO(Long id, String nome, LocalDateTime dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.dataCadastro = dataCadastro;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}

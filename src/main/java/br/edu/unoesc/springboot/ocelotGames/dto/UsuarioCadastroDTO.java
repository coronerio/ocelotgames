
package br.edu.unoesc.springboot.ocelotGames.dto;

/**
 * Transporta os dados necessários ao cadastro do usuário.
 */
public class UsuarioCadastroDTO {

    private String nome;

    private String senha;

    public UsuarioCadastroDTO() {

    }

    public UsuarioCadastroDTO(String nome, String senha) {
        this.nome = nome;
        this.senha = senha;
    }

    public String getNome() {
        return nome;	
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}

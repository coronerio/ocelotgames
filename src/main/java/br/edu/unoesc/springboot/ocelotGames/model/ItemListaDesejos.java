package br.edu.unoesc.springboot.ocelotGames.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Entidade que associa um usuário a um jogo de sua lista de desejos.
 */
@Entity
@Table(
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"usuario_id", "jogo_id"})
    }
)
@SequenceGenerator(name = "seq_item_lista_desejos", sequenceName = "seq_item_lista_desejos", allocationSize = 1, initialValue = 1)
public class ItemListaDesejos {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_item_lista_desejos")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "jogo_id", nullable = false)
    private Jogo jogo;

    @Column(nullable = false)
    private LocalDateTime dataAdicao;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Jogo getJogo() {
        return jogo;
    }

    public void setJogo(Jogo jogo) {
        this.jogo = jogo;
    }

    public LocalDateTime getDataAdicao() {
        return dataAdicao;
    }

    public void setDataAdicao(LocalDateTime dataAdicao) {
        this.dataAdicao = dataAdicao;
    }
}
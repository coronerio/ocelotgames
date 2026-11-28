package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.ItemListaDesejos;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;

/**
 * Centraliza as operações de persistência da lista de desejos.
 */
@Repository
public interface ItemListaDesejosRepository extends JpaRepository<ItemListaDesejos, Long> {

    List<ItemListaDesejos> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndJogoId(Long usuarioId, Long jogoId);

    boolean existsByJogoId(Long jogoId);

    void deleteByUsuarioIdAndJogoId(Long usuarioId, Long jogoId);

    /**
     * Consulta os jogos distintos presentes nas listas de desejos.
     *
     * @return lista de resultados da consulta
     */
    @Query("SELECT DISTINCT item.jogo FROM ItemListaDesejos item")
    List<Jogo> buscarJogosMonitorados();

}
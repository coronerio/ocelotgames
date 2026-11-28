package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.ItemListaDesejos;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;

@Repository
public interface ItemListaDesejosRepository extends JpaRepository<ItemListaDesejos, Long> {

    List<ItemListaDesejos> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndJogoId(Long usuarioId, Long jogoId);

    boolean existsByJogoId(Long jogoId);

    void deleteByUsuarioIdAndJogoId(Long usuarioId, Long jogoId);

    @Query("SELECT DISTINCT item.jogo FROM ItemListaDesejos item")
    List<Jogo> buscarJogosMonitorados();

}
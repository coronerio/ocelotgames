package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.HistoricoPreco;

/**
 * Centraliza as consultas aos registros de histórico de preços.
 */
@Repository
public interface HistoricoPrecoRepository extends JpaRepository<HistoricoPreco, Long> {

    List<HistoricoPreco> findByOfertaId(long ofertaId);

    /**
     * Consulta o histórico da oferta em ordem cronológica.
     *
     * @param ofertaId identificador interno da oferta
     * @return lista de resultados da consulta
     */
    List<HistoricoPreco> findByOfertaIdOrderByDataRegistroAsc(Long ofertaId);

    /**
     * Consulta o registro de menor preço da oferta.
     *
     * @param ofertaId identificador interno da oferta
     * @return registro de menor preço, quando existente
     */
    Optional<HistoricoPreco> findFirstByOfertaIdOrderByPrecoAsc(Long ofertaId);

    boolean existsByOfertaId(Long ofertaId);

}
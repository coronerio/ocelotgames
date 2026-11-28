package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.HistoricoPreco;

@Repository
public interface HistoricoPrecoRepository extends JpaRepository<HistoricoPreco, Long> {

    List<HistoricoPreco> findByOfertaId(long ofertaId);

    List<HistoricoPreco> findByOfertaIdOrderByDataRegistroAsc(Long ofertaId);

    Optional<HistoricoPreco> findFirstByOfertaIdOrderByPrecoAsc(Long ofertaId);

    boolean existsByOfertaId(Long ofertaId);

}
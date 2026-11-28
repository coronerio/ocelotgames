package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.Oferta;

/**
 * Centraliza as consultas e operações de persistência de ofertas.
 */
@Repository
public interface OfertaRepository extends JpaRepository<Oferta, Long>{

    List<Oferta> findByJogoId(Long jogoId);

    List<Oferta> findByLojaId(Long lojaId);

    Optional<Oferta> findByIdentificadorExterno(String identificador);

    Optional<Oferta> findByJogoIdAndLojaId(Long jogoId, Long lojaId);

    /**
     * Consulta as ofertas disponíveis ordenadas pela economia absoluta.
     *
     * @param pageable configuração de paginação
     * @return lista de resultados da consulta
     */
    @Query("SELECT o FROM Oferta o WHERE o.disponivel = true ORDER BY (o.precoOriginal - o.precoAtual) DESC")
    List<Oferta> listarMelhoresOfertas(Pageable pageable);
}
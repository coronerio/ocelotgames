
package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.Loja;

/**
 * Centraliza as consultas e operações de persistência de lojas.
 */
@Repository
public interface LojaRepository extends JpaRepository<Loja, Long> {

    Optional<Loja> findByNome(String nome);

    List<Loja> findByAtivoTrue();

    Optional<Loja> findByIdentificadorExterno(String identificadorExterno);

}

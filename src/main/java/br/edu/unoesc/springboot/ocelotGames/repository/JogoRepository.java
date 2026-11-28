package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.Jogo;

/**
 * Centraliza as consultas e operações de persistência de jogos.
 */
@Repository
public interface JogoRepository extends JpaRepository<Jogo, Long>{

	Optional<Jogo> findByIdentificadorIGDB(Long identificadorIGDB);
	
	boolean existsByIdentificadorIGDB(Long identificadorIGDB);
	
	List<Jogo> findByNomeContainingIgnoreCase(String nome);
	
}

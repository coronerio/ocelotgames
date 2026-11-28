
package br.edu.unoesc.springboot.ocelotGames.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.edu.unoesc.springboot.ocelotGames.model.Usuario;

/**
 * Centraliza as consultas e operações de persistência de usuários.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCase(String nome);

}

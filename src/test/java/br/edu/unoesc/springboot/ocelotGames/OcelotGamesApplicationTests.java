package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

@SpringBootTest
class OcelotGamesApplicationTests {

    @Autowired
    private JogoService jogoService;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void deveObterOuCadastrarJogo() {

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(1942L);

        assertTrue(resultado.isPresent(),
                "O jogo deveria ter sido encontrado na IGDB.");

        Jogo jogo = resultado.get();

        assertEquals(1942L, jogo.getIdentificadorIGDB());

        assertNotNull(jogo.getId(),
                "O jogo deveria ter sido persistido no banco.");
    }
}
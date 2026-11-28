package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

@SpringBootTest
@Transactional
class JogoRecuperacaoIntegracaoTest {

    @Autowired
    private JogoService jogoService;

    @Autowired
    private JogoRepository jogoRepository;

    @Test
    void deveRecuperarResidentEvil0() {

        verificarRecuperacao(15108L, 498L);
    }

    @Test
    void deveRecuperarResidentEvilRevelations2() {

        verificarRecuperacao(53506L, 492L);
    }

    private void verificarRecuperacao(
            Long identificadorIGDB,
            Long idInternoEsperado) {

        Jogo jogo = jogoService
                .obterOuCadastrarJogo(identificadorIGDB)
                .orElseThrow();

        assertNotNull(jogo.getIdentificadorITAD());

        assertFalse(jogo.getIdentificadorITAD().isBlank());

        assertEquals(idInternoEsperado, jogo.getId());

        jogoRepository.flush();

        Jogo jogoBanco = jogoRepository
                .findByIdentificadorIGDB(identificadorIGDB)
                .orElseThrow();

        assertEquals(
                jogo.getIdentificadorITAD(),
                jogoBanco.getIdentificadorITAD()
        );

        System.out.println("\n===== RECUPERAÇÃO =====");
        System.out.println("Jogo: " + jogo.getNome());
        System.out.println("ID interno: " + jogo.getId());
        System.out.println("ID IGDB: " + jogo.getIdentificadorIGDB());
        System.out.println("ID ITAD: " + jogo.getIdentificadorITAD());
        System.out.println("======================");
    }
}
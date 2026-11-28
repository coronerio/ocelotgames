package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.TwitchAuthProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.service.CorrespondenciaJogoService;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class JogoServiceIntegrationTest {

    @Autowired
    private JogoService jogoService;

    @Autowired
    private JogoRepository jogoRepository;

    @MockitoBean
    private IGDBProvider igdbProvider;

    @MockitoBean
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @MockitoBean
    private TwitchAuthProvider twitchAuthProvider;

    @MockitoBean
    private CorrespondenciaJogoService correspondenciaJogoService;

    @Test
    void deveConectarAoPostgreSQL() {

        assertNotNull(jogoRepository.count());
    }

    @Test
    void deveCadastrarJogoNoPostgreSQL() {

        Long identificadorIGDB = 999999L;
        String identificadorITAD = "itad-teste-cadastro";

        JogoPesquisaDTO jogoDTO = new JogoPesquisaDTO(
                identificadorIGDB,
                "Jogo de Teste",
                "Descrição do jogo de teste",
                null,
                null,
                BigDecimal.valueOf(85.0),
                100
        );

        JogoResultadoPesquisaDTO correspondencia =
                new JogoResultadoPesquisaDTO();

        correspondencia.setIdentificadorIGDB(identificadorIGDB);
        correspondencia.setIdentificadorITAD(identificadorITAD);
        correspondencia.setNome("Jogo de Teste");
        correspondencia.setCorrespondenciaValidada(true);

        when(igdbProvider.pesquisarJogoPorIdentificadorIGDB(
                identificadorIGDB))
                .thenReturn(jogoDTO);

        when(correspondenciaJogoService.validarCorrespondencia(
                jogoDTO))
                .thenReturn(correspondencia);

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(identificadorIGDB);

        assertTrue(resultado.isPresent());

        jogoRepository.flush();

        Jogo jogoSalvo = jogoRepository
                .findByIdentificadorIGDB(identificadorIGDB)
                .orElseThrow();

        assertEquals("Jogo de Teste", jogoSalvo.getNome());

        assertEquals(
                identificadorIGDB,
                jogoSalvo.getIdentificadorIGDB()
        );

        assertEquals(
                identificadorITAD,
                jogoSalvo.getIdentificadorITAD()
        );

        assertEquals(
                0,
                BigDecimal.valueOf(85.0)
                        .compareTo(jogoSalvo.getAvaliacao())
        );
    }

    @Test
    void naoDeveCadastrarJogoDuplicado() {

        Long identificadorIGDB = 999998L;
        String identificadorITAD = "itad-teste-duplicidade";

        Jogo jogoExistente = new Jogo();

        jogoExistente.setIdentificadorIGDB(identificadorIGDB);
        jogoExistente.setIdentificadorITAD(identificadorITAD);
        jogoExistente.setNome("Jogo Já Cadastrado");

        jogoExistente = jogoRepository.saveAndFlush(jogoExistente);

        long quantidadeAntes = jogoRepository.count();

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(identificadorIGDB);

        assertTrue(resultado.isPresent());

        assertEquals(
                "Jogo Já Cadastrado",
                resultado.get().getNome()
        );

        assertEquals(
                jogoExistente.getId(),
                resultado.get().getId()
        );

        assertEquals(
                identificadorITAD,
                resultado.get().getIdentificadorITAD()
        );

        verifyNoInteractions(
                correspondenciaJogoService
        );

        jogoRepository.flush();

        assertEquals(
                quantidadeAntes,
                jogoRepository.count()
        );

        assertTrue(
                jogoRepository.findByIdentificadorIGDB(
                        identificadorIGDB).isPresent()
        );
    }
}
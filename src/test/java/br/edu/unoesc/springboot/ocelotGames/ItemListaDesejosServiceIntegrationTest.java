package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.ItemListaDesejosDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioCadastroDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.TwitchAuthProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;
import br.edu.unoesc.springboot.ocelotGames.service.CorrespondenciaJogoService;
import br.edu.unoesc.springboot.ocelotGames.service.ItemListaDesejosService;
import br.edu.unoesc.springboot.ocelotGames.service.UsuarioService;

@SpringBootTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class ItemListaDesejosServiceIntegrationTest {

    @Autowired
    private ItemListaDesejosService itemListaDesejosService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private JogoRepository jogoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ItemListaDesejosRepository itemListaDesejosRepository;

    @MockitoBean
    private IGDBProvider igdbProvider;

    @MockitoBean
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @MockitoBean
    private TwitchAuthProvider twitchAuthProvider;

    @MockitoBean
    private CorrespondenciaJogoService correspondenciaJogoService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {

        String nomeUsuario = gerarNomeUsuario();

        UsuarioCadastroDTO dados = new UsuarioCadastroDTO(
                nomeUsuario,
                "SenhaTeste123"
        );

        usuarioService.cadastrar(dados);

        usuario = usuarioRepository
                .findByNomeIgnoreCase(nomeUsuario)
                .orElseThrow();
    }

    private String gerarNomeUsuario() {

        return "teste_" +
                UUID.randomUUID().toString().replace("-", "");
    }

    private String gerarIdentificadorITAD(Long identificadorIGDB) {

        return "itad-teste-" + identificadorIGDB;
    }

    private void simularJogoExterno(Long identificadorIGDB) {

        JogoPesquisaDTO jogoDTO = new JogoPesquisaDTO(
                identificadorIGDB,
                "Jogo de Teste",
                "Descrição do jogo de teste",
                null,
                "https://exemplo.com/capa.jpg",
                BigDecimal.valueOf(85.0),
                100
        );

        JogoResultadoPesquisaDTO correspondencia =
                new JogoResultadoPesquisaDTO();

        correspondencia.setIdentificadorIGDB(identificadorIGDB);
        correspondencia.setIdentificadorITAD(
                gerarIdentificadorITAD(identificadorIGDB)
        );
        correspondencia.setNome("Jogo de Teste");
        correspondencia.setImagemUrl("https://exemplo.com/capa.jpg");
        correspondencia.setCorrespondenciaValidada(true);

        when(igdbProvider
                .pesquisarJogoPorIdentificadorIGDB(identificadorIGDB))
                .thenReturn(jogoDTO);

        when(correspondenciaJogoService
                .validarCorrespondencia(jogoDTO))
                .thenReturn(correspondencia);
    }

    private Jogo cadastrarJogoExistente(Long identificadorIGDB) {

        Jogo jogo = new Jogo();

        jogo.setIdentificadorIGDB(identificadorIGDB);
        jogo.setIdentificadorITAD(
                gerarIdentificadorITAD(identificadorIGDB)
        );
        jogo.setNome("Jogo Já Cadastrado");

        return jogoRepository.saveAndFlush(jogo);
    }

    @Test
    void deveCadastrarJogoAutomaticamenteEAdicionarNaLista() {

        Long identificadorIGDB = 999991L;

        assertFalse(jogoRepository
                .findByIdentificadorIGDB(identificadorIGDB)
                .isPresent());

        simularJogoExterno(identificadorIGDB);

        itemListaDesejosService.adicionarJogo(
                usuario.getId(), identificadorIGDB);

        itemListaDesejosRepository.flush();

        Jogo jogoSalvo = jogoRepository
                .findByIdentificadorIGDB(identificadorIGDB)
                .orElseThrow();

        assertNotNull(jogoSalvo.getId());

        assertEquals(
                "Jogo de Teste",
                jogoSalvo.getNome()
        );

        assertEquals(
                gerarIdentificadorITAD(identificadorIGDB),
                jogoSalvo.getIdentificadorITAD()
        );

        assertTrue(itemListaDesejosRepository
                .existsByUsuarioIdAndJogoId(
                        usuario.getId(), jogoSalvo.getId()));

        List<ItemListaDesejosDTO> resultado =
                itemListaDesejosService.listarJogos(usuario.getId());

        assertEquals(1, resultado.size());

        ItemListaDesejosDTO item = resultado.get(0);

        assertNotNull(item.getId());
        assertNotNull(item.getDataAdicao());
        assertEquals(jogoSalvo.getId(), item.getJogoId());
        assertEquals(identificadorIGDB, item.getIdentificadorIGDB());

        assertEquals(
                gerarIdentificadorITAD(identificadorIGDB),
                item.getIdentificadorITAD()
        );

        assertEquals("Jogo de Teste", item.getNome());
        assertEquals("https://exemplo.com/capa.jpg", item.getImagemUrl());
    }

    @Test
    void deveAdicionarJogoJaCadastradoSemConsultarAPIs() {

        Long identificadorIGDB = 999992L;

        Jogo jogo = cadastrarJogoExistente(identificadorIGDB);

        long quantidadeAnterior = jogoRepository.count();

        itemListaDesejosService.adicionarJogo(
                usuario.getId(), identificadorIGDB);

        itemListaDesejosRepository.flush();

        assertEquals(
                quantidadeAnterior,
                jogoRepository.count()
        );

        assertTrue(itemListaDesejosRepository
                .existsByUsuarioIdAndJogoId(
                        usuario.getId(), jogo.getId()));

        verifyNoInteractions(correspondenciaJogoService);
    }

    @Test
    void naoDeveAdicionarJogoDuplicadoNaLista() {

        Long identificadorIGDB = 999993L;

        cadastrarJogoExistente(identificadorIGDB);

        itemListaDesejosService.adicionarJogo(
                usuario.getId(), identificadorIGDB);

        itemListaDesejosRepository.flush();

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.adicionarJogo(
                        usuario.getId(), identificadorIGDB)
        );

        assertEquals(
                "Item da lista de desejos já cadastrado.",
                excecao.getMessage()
        );
    }

    @Test
    void deveRemoverJogoDaListaSemExcluirJogoDoBanco() {

        Long identificadorIGDB = 999994L;

        Jogo jogo = cadastrarJogoExistente(identificadorIGDB);

        itemListaDesejosService.adicionarJogo(
                usuario.getId(), identificadorIGDB);

        assertTrue(itemListaDesejosService.verificarJogoNaLista(
                usuario.getId(), identificadorIGDB));

        itemListaDesejosService.removerJogo(
                usuario.getId(), identificadorIGDB);

        itemListaDesejosRepository.flush();

        assertFalse(itemListaDesejosService.verificarJogoNaLista(
                usuario.getId(), identificadorIGDB));

        assertTrue(jogoRepository.findById(jogo.getId()).isPresent());

        assertTrue(itemListaDesejosService
                .listarJogos(usuario.getId())
                .isEmpty());
    }

    @Test
    void deveRetornarListaVaziaParaNovoUsuario() {

        List<ItemListaDesejosDTO> resultado =
                itemListaDesejosService.listarJogos(usuario.getId());

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void naoDeveCompartilharListaEntreUsuarios() {

        Long identificadorIGDB = 999995L;

        cadastrarJogoExistente(identificadorIGDB);

        String nomeSegundoUsuario = gerarNomeUsuario();

        usuarioService.cadastrar(new UsuarioCadastroDTO(
                nomeSegundoUsuario,
                "SenhaTeste123"
        ));

        Usuario segundoUsuario = usuarioRepository
                .findByNomeIgnoreCase(nomeSegundoUsuario)
                .orElseThrow();

        itemListaDesejosService.adicionarJogo(
                usuario.getId(), identificadorIGDB);

        itemListaDesejosRepository.flush();

        assertTrue(itemListaDesejosService.verificarJogoNaLista(
                usuario.getId(), identificadorIGDB));

        assertFalse(itemListaDesejosService.verificarJogoNaLista(
                segundoUsuario.getId(), identificadorIGDB));

        assertEquals(
                1,
                itemListaDesejosService.listarJogos(usuario.getId()).size()
        );

        assertTrue(
                itemListaDesejosService
                        .listarJogos(segundoUsuario.getId())
                        .isEmpty()
        );
    }
}
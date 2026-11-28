package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.edu.unoesc.springboot.ocelotGames.dto.ItemListaDesejosDTO;
import br.edu.unoesc.springboot.ocelotGames.model.ItemListaDesejos;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;
import br.edu.unoesc.springboot.ocelotGames.service.ItemListaDesejosService;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

@ExtendWith(MockitoExtension.class)
class ItemListaDesejosServiceTest {

    @Mock
    private ItemListaDesejosRepository itemListaDesejosRepository;

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JogoService jogoService;

    @InjectMocks
    private ItemListaDesejosService itemListaDesejosService;

    private Jogo jogo;
    private Usuario usuario;
    private ItemListaDesejos item;

    @BeforeEach
    void configurar() {

        jogo = new Jogo();
        jogo.setId(1L);
        jogo.setIdentificadorIGDB(500L);
        jogo.setIdentificadorITAD("itad-teste-500");
        jogo.setNome("Final Fantasy VII Remake");
        jogo.setImagemURL("https://exemplo.com/capa.jpg");

        usuario = new Usuario();
        usuario.setId(1L);

        item = new ItemListaDesejos();
        item.setId(10L);
        item.setJogo(jogo);
        item.setUsuario(usuario);
        item.setDataAdicao(LocalDateTime.now());
    }

    // ADICIONAR JOGO

    @Test
    void deveAdicionarJogoNaLista() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(jogoService.obterOuCadastrarJogo(500L))
                .thenReturn(Optional.of(jogo));

        when(itemListaDesejosRepository.existsByUsuarioIdAndJogoId(1L, 1L))
                .thenReturn(false);

        itemListaDesejosService.adicionarJogo(1L, 500L);

        ArgumentCaptor<ItemListaDesejos> captor =
                ArgumentCaptor.forClass(ItemListaDesejos.class);

        verify(itemListaDesejosRepository).save(captor.capture());

        ItemListaDesejos itemSalvo = captor.getValue();

        assertEquals(jogo, itemSalvo.getJogo());
        assertEquals(usuario, itemSalvo.getUsuario());
        assertNotNull(itemSalvo.getDataAdicao());

        verify(jogoService).obterOuCadastrarJogo(500L);
    }

    @Test
    void naoDeveAdicionarJogoDuplicado() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(jogoService.obterOuCadastrarJogo(500L))
                .thenReturn(Optional.of(jogo));

        when(itemListaDesejosRepository.existsByUsuarioIdAndJogoId(1L, 1L))
                .thenReturn(true);

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.adicionarJogo(1L, 500L)
        );

        assertEquals(
                "Item da lista de desejos já cadastrado.",
                excecao.getMessage()
        );

        verify(itemListaDesejosRepository, never()).save(any());
    }

    @Test
    void naoDeveAdicionarQuandoJogoNaoExistir() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(jogoService.obterOuCadastrarJogo(500L))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.adicionarJogo(1L, 500L)
        );

        assertEquals("Jogo não encontrado.", excecao.getMessage());

        verify(itemListaDesejosRepository, never())
                .existsByUsuarioIdAndJogoId(anyLong(), anyLong());

        verify(itemListaDesejosRepository, never()).save(any());
    }

    @Test
    void naoDeveAdicionarQuandoUsuarioNaoExistir() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.adicionarJogo(1L, 500L)
        );

        assertEquals("Usuário não encontrado.", excecao.getMessage());

        verify(jogoService, never())
                .obterOuCadastrarJogo(anyLong());

        verify(itemListaDesejosRepository, never()).save(any());
    }

    // REMOVER JOGO

    @Test
    void deveRemoverJogoDaLista() {

        when(jogoRepository.findByIdentificadorIGDB(500L))
                .thenReturn(Optional.of(jogo));

        when(itemListaDesejosRepository.existsByUsuarioIdAndJogoId(1L, 1L))
                .thenReturn(true);

        itemListaDesejosService.removerJogo(1L, 500L);

        verify(itemListaDesejosRepository)
                .deleteByUsuarioIdAndJogoId(1L, 1L);

        verify(jogoService, never())
                .obterOuCadastrarJogo(anyLong());
    }

    @Test
    void naoDeveRemoverJogoQueNaoEstaNaLista() {

        when(jogoRepository.findByIdentificadorIGDB(500L))
                .thenReturn(Optional.of(jogo));

        when(itemListaDesejosRepository.existsByUsuarioIdAndJogoId(1L, 1L))
                .thenReturn(false);

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.removerJogo(1L, 500L)
        );

        assertEquals(
                "Item da lista de desejos não encontrado.",
                excecao.getMessage()
        );

        verify(itemListaDesejosRepository, never())
                .deleteByUsuarioIdAndJogoId(anyLong(), anyLong());
    }

    @Test
    void naoDeveRemoverJogoInexistenteNoBanco() {

        when(jogoRepository.findByIdentificadorIGDB(500L))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.removerJogo(1L, 500L)
        );

        assertEquals("Jogo não encontrado.", excecao.getMessage());

        verify(itemListaDesejosRepository, never())
                .deleteByUsuarioIdAndJogoId(anyLong(), anyLong());

        verify(jogoService, never())
                .obterOuCadastrarJogo(anyLong());
    }

    // LISTAR JOGOS

    @Test
    void deveListarJogosDaListaDeDesejos() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(itemListaDesejosRepository.findByUsuarioId(1L))
                .thenReturn(List.of(item));

        List<ItemListaDesejosDTO> resultado =
                itemListaDesejosService.listarJogos(1L);

        assertEquals(1, resultado.size());

        ItemListaDesejosDTO dto = resultado.get(0);

        assertEquals(item.getId(), dto.getId());
        assertEquals(jogo.getId(), dto.getJogoId());
        assertEquals(jogo.getIdentificadorIGDB(), dto.getIdentificadorIGDB());
        assertEquals(jogo.getIdentificadorITAD(), dto.getIdentificadorITAD());
        assertEquals(jogo.getNome(), dto.getNome());
        assertEquals(jogo.getImagemURL(), dto.getImagemUrl());
        assertEquals(item.getDataAdicao(), dto.getDataAdicao());

        verify(itemListaDesejosRepository).findByUsuarioId(1L);
    }

    @Test
    void naoDeveListarJogosQuandoUsuarioNaoExistir() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.listarJogos(1L)
        );

        assertEquals("Usuário não encontrado.", excecao.getMessage());

        verify(itemListaDesejosRepository, never())
                .findByUsuarioId(anyLong());
    }

    @Test
    void deveRetornarListaVaziaQuandoUsuarioNaoPossuirJogos() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(itemListaDesejosRepository.findByUsuarioId(1L))
                .thenReturn(List.of());

        List<ItemListaDesejosDTO> resultado =
                itemListaDesejosService.listarJogos(1L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    // VERIFICAR JOGO

    @Test
    void deveVerificarSeJogoEstaNaLista() {

        when(jogoRepository.findByIdentificadorIGDB(500L))
                .thenReturn(Optional.of(jogo));

        when(itemListaDesejosRepository.existsByUsuarioIdAndJogoId(1L, 1L))
                .thenReturn(true);

        boolean resultado =
                itemListaDesejosService.verificarJogoNaLista(1L, 500L);

        assertTrue(resultado);

        verify(itemListaDesejosRepository)
                .existsByUsuarioIdAndJogoId(1L, 1L);
    }

    @Test
    void deveRetornarFalsoQuandoJogoNaoEstiverNaLista() {

        when(jogoRepository.findByIdentificadorIGDB(500L))
                .thenReturn(Optional.of(jogo));

        when(itemListaDesejosRepository.existsByUsuarioIdAndJogoId(1L, 1L))
                .thenReturn(false);

        boolean resultado =
                itemListaDesejosService.verificarJogoNaLista(1L, 500L);

        assertFalse(resultado);
    }

    @Test
    void deveRetornarFalsoQuandoJogoNaoExistirNoBanco() {

        when(jogoRepository.findByIdentificadorIGDB(500L))
                .thenReturn(Optional.empty());

        boolean resultado =
                itemListaDesejosService.verificarJogoNaLista(1L, 500L);

        assertFalse(resultado);

        verify(itemListaDesejosRepository, never())
                .existsByUsuarioIdAndJogoId(anyLong(), anyLong());

        verify(jogoService, never())
                .obterOuCadastrarJogo(anyLong());
    }
}
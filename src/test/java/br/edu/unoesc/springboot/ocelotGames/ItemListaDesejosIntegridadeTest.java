package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.unoesc.springboot.ocelotGames.model.ItemListaDesejos;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;
import br.edu.unoesc.springboot.ocelotGames.service.ItemListaDesejosService;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

class ItemListaDesejosIntegridadeTest {

    private ItemListaDesejosRepository itemListaDesejosRepository;
    private JogoService jogoService;
    private JogoRepository jogoRepository;
    private UsuarioRepository usuarioRepository;
    private ItemListaDesejosService itemListaDesejosService;

    private static final Long USUARIO_ID = 1L;
    private static final Long JOGO_ID = 498L;
    private static final Long IGDB_ID = 15108L;

    @BeforeEach
    void configurar() {

        itemListaDesejosRepository =
                mock(ItemListaDesejosRepository.class);

        jogoService = mock(JogoService.class);

        jogoRepository = mock(JogoRepository.class);

        usuarioRepository = mock(UsuarioRepository.class);

        itemListaDesejosService = new ItemListaDesejosService(
                itemListaDesejosRepository,
                jogoService,
                jogoRepository,
                usuarioRepository
        );

        Usuario usuario = new Usuario();
        usuario.setId(USUARIO_ID);

        when(usuarioRepository.findById(USUARIO_ID))
                .thenReturn(Optional.of(usuario));
    }

    private Jogo configurarJogo(String identificadorITAD) {

        Jogo jogo = new Jogo();

        jogo.setId(JOGO_ID);
        jogo.setIdentificadorIGDB(IGDB_ID);
        jogo.setNome("Resident Evil 0");
        jogo.setIdentificadorITAD(identificadorITAD);

        when(jogoService.obterOuCadastrarJogo(IGDB_ID))
                .thenReturn(Optional.of(jogo));

        return jogo;
    }

    @Test
    void deveAdicionarJogoComIdentificadorITADValido() {

        configurarJogo("identificador-itad-teste");

        when(itemListaDesejosRepository
                .existsByUsuarioIdAndJogoId(
                        USUARIO_ID, JOGO_ID))
                .thenReturn(false);

        assertDoesNotThrow(() ->
                itemListaDesejosService.adicionarJogo(
                        USUARIO_ID, IGDB_ID));

        verify(itemListaDesejosRepository)
                .save(any(ItemListaDesejos.class));
    }

    @Test
    void naoDeveAdicionarJogoComIdentificadorITADNulo() {

        configurarJogo(null);

        assertThrows(
                IllegalStateException.class,
                () -> itemListaDesejosService.adicionarJogo(
                        USUARIO_ID, IGDB_ID)
        );

        verify(itemListaDesejosRepository, never())
                .save(any(ItemListaDesejos.class));
    }

    @Test
    void naoDeveAdicionarJogoComIdentificadorITADVazio() {

        configurarJogo("");

        assertThrows(
                IllegalStateException.class,
                () -> itemListaDesejosService.adicionarJogo(
                        USUARIO_ID, IGDB_ID)
        );

        verify(itemListaDesejosRepository, never())
                .save(any(ItemListaDesejos.class));
    }

    @Test
    void naoDeveAdicionarJogoComIdentificadorITADEmBranco() {

        configurarJogo("   ");

        assertThrows(
                IllegalStateException.class,
                () -> itemListaDesejosService.adicionarJogo(
                        USUARIO_ID, IGDB_ID)
        );

        verify(itemListaDesejosRepository, never())
                .save(any(ItemListaDesejos.class));
    }

    @Test
    void naoDeveAdicionarJogoSemCorrespondencia() {

        when(jogoService.obterOuCadastrarJogo(IGDB_ID))
                .thenThrow(new IllegalStateException(
                        "Correspondência ITAD não encontrada."));

        assertThrows(
                IllegalStateException.class,
                () -> itemListaDesejosService.adicionarJogo(
                        USUARIO_ID, IGDB_ID)
        );

        verify(itemListaDesejosRepository, never())
                .save(any(ItemListaDesejos.class));
    }

    @Test
    void naoDeveAdicionarJogoDuplicado() {

        configurarJogo("identificador-itad-teste");

        when(itemListaDesejosRepository
                .existsByUsuarioIdAndJogoId(
                        USUARIO_ID, JOGO_ID))
                .thenReturn(true);

        assertThrows(
                RuntimeException.class,
                () -> itemListaDesejosService.adicionarJogo(
                        USUARIO_ID, IGDB_ID)
        );

        verify(itemListaDesejosRepository, never())
                .save(any(ItemListaDesejos.class));
    }
}
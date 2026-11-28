package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.service.CorrespondenciaJogoService;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

class JogoCadastroTest {

    private static final Long ID_IGDB = 15108L;

    private static final String ID_ITAD =
            "identificador-itad-teste";

    private JogoRepository jogoRepository;
    private IGDBProvider igdbProvider;
    private CorrespondenciaJogoService correspondenciaJogoService;
    private JogoService jogoService;

    @BeforeEach
    void configurar() {

        jogoRepository = mock(JogoRepository.class);

        igdbProvider = mock(IGDBProvider.class);

        correspondenciaJogoService =
                mock(CorrespondenciaJogoService.class);

        jogoService = new JogoService(
                jogoRepository,
                igdbProvider,
                correspondenciaJogoService
        );
    }

    private JogoPesquisaDTO criarJogoIGDB() {

        JogoPesquisaDTO jogo = new JogoPesquisaDTO();

        jogo.setIdentificadorIGDB(ID_IGDB);
        jogo.setNome("Resident Evil 0");

        return jogo;
    }

    private Jogo criarJogoExistente(String identificadorITAD) {

        Jogo jogo = new Jogo();

        jogo.setId(498L);
        jogo.setIdentificadorIGDB(ID_IGDB);
        jogo.setNome("Resident Evil 0");
        jogo.setIdentificadorITAD(identificadorITAD);

        return jogo;
    }

    private JogoResultadoPesquisaDTO criarCorrespondencia(
            String identificadorITAD,
            boolean validada) {

        JogoResultadoPesquisaDTO resultado =
                new JogoResultadoPesquisaDTO();

        resultado.setIdentificadorIGDB(ID_IGDB);
        resultado.setIdentificadorITAD(identificadorITAD);
        resultado.setCorrespondenciaValidada(validada);

        return resultado;
    }

    private void configurarJogoNovo(
            String identificadorITAD,
            boolean validada) {

        JogoPesquisaDTO jogoIGDB = criarJogoIGDB();

        when(jogoRepository.findByIdentificadorIGDB(ID_IGDB))
                .thenReturn(Optional.empty());

        when(igdbProvider.pesquisarJogoPorIdentificadorIGDB(
                ID_IGDB))
                .thenReturn(jogoIGDB);

        when(correspondenciaJogoService
                .validarCorrespondencia(jogoIGDB))
                .thenReturn(criarCorrespondencia(
                        identificadorITAD, validada));
    }

    @Test
    void deveCadastrarJogoComIdentificadorITADValido() {

        configurarJogoNovo(ID_ITAD, true);

        when(jogoRepository.save(any(Jogo.class)))
                .thenAnswer(invocacao ->
                        invocacao.getArgument(0));

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(ID_IGDB);

        assertTrue(resultado.isPresent());

        assertEquals(
                ID_ITAD,
                resultado.get().getIdentificadorITAD());

        assertEquals(
                ID_IGDB,
                resultado.get().getIdentificadorIGDB());

        verify(jogoRepository).save(any(Jogo.class));
    }

    @Test
    void naoDeveCadastrarJogoSemCorrespondenciaValidada() {

        configurarJogoNovo(ID_ITAD, false);

        assertThrows(
                IllegalStateException.class,
                () -> jogoService.obterOuCadastrarJogo(ID_IGDB)
        );

        verify(jogoRepository, never())
                .save(any(Jogo.class));
    }

    @Test
    void naoDeveCadastrarJogoComIdentificadorITADNulo() {

        configurarJogoNovo(null, true);

        assertThrows(
                IllegalStateException.class,
                () -> jogoService.obterOuCadastrarJogo(ID_IGDB)
        );

        verify(jogoRepository, never())
                .save(any(Jogo.class));
    }

    @Test
    void naoDeveCadastrarJogoComIdentificadorITADVazio() {

        configurarJogoNovo(" ", true);

        assertThrows(
                IllegalStateException.class,
                () -> jogoService.obterOuCadastrarJogo(ID_IGDB)
        );

        verify(jogoRepository, never())
                .save(any(Jogo.class));
    }

    @Test
    void deveRetornarJogoExistenteComIdentificadorValido() {

        Jogo jogo = criarJogoExistente(ID_ITAD);

        when(jogoRepository.findByIdentificadorIGDB(ID_IGDB))
                .thenReturn(Optional.of(jogo));

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(ID_IGDB);

        assertTrue(resultado.isPresent());
        assertSame(jogo, resultado.get());

        verifyNoInteractions(
                igdbProvider,
                correspondenciaJogoService
        );

        verify(jogoRepository, never())
                .save(any(Jogo.class));
    }

    @Test
    void deveRecuperarJogoExistenteSemIdentificadorITAD() {

        Jogo jogo = criarJogoExistente(null);

        JogoPesquisaDTO jogoIGDB = criarJogoIGDB();

        when(jogoRepository.findByIdentificadorIGDB(ID_IGDB))
                .thenReturn(Optional.of(jogo));

        when(igdbProvider.pesquisarJogoPorIdentificadorIGDB(
                ID_IGDB))
                .thenReturn(jogoIGDB);

        when(correspondenciaJogoService
                .validarCorrespondencia(jogoIGDB))
                .thenReturn(criarCorrespondencia(
                        ID_ITAD, true));

        when(jogoRepository.save(jogo))
                .thenReturn(jogo);

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(ID_IGDB);

        assertTrue(resultado.isPresent());

        assertEquals(
                ID_ITAD,
                resultado.get().getIdentificadorITAD());

        assertEquals(
                498L,
                resultado.get().getId());

        assertSame(jogo, resultado.get());

        verify(jogoRepository).save(jogo);
    }

    @Test
    void deveRejeitarRecuperacaoSemCorrespondencia() {

        Jogo jogo = criarJogoExistente(null);

        JogoPesquisaDTO jogoIGDB = criarJogoIGDB();

        when(jogoRepository.findByIdentificadorIGDB(ID_IGDB))
                .thenReturn(Optional.of(jogo));

        when(igdbProvider.pesquisarJogoPorIdentificadorIGDB(
                ID_IGDB))
                .thenReturn(jogoIGDB);

        when(correspondenciaJogoService
                .validarCorrespondencia(jogoIGDB))
                .thenReturn(criarCorrespondencia(
                        null, false));

        assertThrows(
                IllegalStateException.class,
                () -> jogoService.obterOuCadastrarJogo(ID_IGDB)
        );

        assertNull(jogo.getIdentificadorITAD());

        verify(jogoRepository, never())
                .save(any(Jogo.class));
    }

    @Test
    void naoDeveCadastrarJogoQuandoValidacaoFalhar() {

        JogoPesquisaDTO jogoIGDB = criarJogoIGDB();

        when(jogoRepository.findByIdentificadorIGDB(ID_IGDB))
                .thenReturn(Optional.empty());

        when(igdbProvider.pesquisarJogoPorIdentificadorIGDB(
                ID_IGDB))
                .thenReturn(jogoIGDB);

        when(correspondenciaJogoService
                .validarCorrespondencia(jogoIGDB))
                .thenThrow(new RuntimeException(
                        "API ITAD indisponível."));

        assertThrows(
                RuntimeException.class,
                () -> jogoService.obterOuCadastrarJogo(ID_IGDB)
        );

        verify(jogoRepository, never())
                .save(any(Jogo.class));
    }
}
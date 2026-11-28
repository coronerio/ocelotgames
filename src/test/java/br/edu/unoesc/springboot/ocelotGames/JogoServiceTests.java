package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.service.CorrespondenciaJogoService;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

@ExtendWith(MockitoExtension.class)
class JogoServiceTests {

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private IGDBProvider igdbProvider;

    @Mock
    private IsThereAnyDealProvider isThereAnyDealProvider;

    private CorrespondenciaJogoService correspondenciaJogoService;

    private JogoService jogoService;

    @BeforeEach
    void configurar() {

        correspondenciaJogoService =
                new CorrespondenciaJogoService(
                        igdbProvider,
                        isThereAnyDealProvider
                );

        jogoService = new JogoService(
                jogoRepository,
                igdbProvider,
                correspondenciaJogoService
        );
    }

    // ==========================================
    // METODOS AUXILIARES
    // ==========================================

    private JogoPesquisaDTO criarJogoIGDB(
            Long identificador, String nome) {

        return new JogoPesquisaDTO(
                identificador,
                nome,
                "Descrição do jogo",
                null,
                null,
                null,
                null
        );
    }

    private JogoPesquisaITADDTO criarJogoITAD(
            String identificador,
            String titulo,
            String tipo) {

        JogoPesquisaITADDTO jogo = new JogoPesquisaITADDTO();

        jogo.setId(identificador);
        jogo.setTitle(titulo);
        jogo.setType(tipo);

        return jogo;
    }

    private void prepararCadastro(
            Long identificadorIGDB,
            String nome,
            List<JogoPesquisaITADDTO> resultadosITAD) {

        JogoPesquisaDTO jogoIGDB =
                criarJogoIGDB(identificadorIGDB, nome);

        when(jogoRepository
                .findByIdentificadorIGDB(identificadorIGDB))
                .thenReturn(Optional.empty());

        when(igdbProvider
                .pesquisarJogoPorIdentificadorIGDB(identificadorIGDB))
                .thenReturn(jogoIGDB);

        when(igdbProvider.buscarAnosLancamentoPC(
                List.of(identificadorIGDB)))
                .thenReturn(
                        Map.of(
                                identificadorIGDB,
                                Set.of(2023)
                        )
                );

        lenient().when(isThereAnyDealProvider
                .pesquisarJogoPorNome(nome))
                .thenReturn(resultadosITAD);

        lenient().when(isThereAnyDealProvider
                .pesquisarJogoPorNome(anyString(), anyInt()))
                .thenReturn(resultadosITAD);

        lenient().when(igdbProvider
                .buscarSteamAppIds(identificadorIGDB))
                .thenReturn(Set.of());

        lenient().when(igdbProvider
                .buscarTitulosAlternativos(identificadorIGDB))
                .thenReturn(Set.of());

        if (resultadosITAD != null) {

            for (JogoPesquisaITADDTO jogo : resultadosITAD) {

                lenient().when(isThereAnyDealProvider
                        .buscarDataLancamento(jogo.getId()))
                        .thenReturn(
                                LocalDate.of(2023, 1, 1)
                        );
            }
        }

        lenient().when(jogoRepository.save(any(Jogo.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Jogo cadastrarJogo(Long identificadorIGDB) {

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(identificadorIGDB);

        assertTrue(resultado.isPresent());

        return resultado.get();
    }

    private void verificarCadastroRejeitado(
            Long identificadorIGDB,
            String nome) {

        IllegalStateException excecao = assertThrows(
                IllegalStateException.class,
                () -> jogoService
                        .obterOuCadastrarJogo(identificadorIGDB)
        );

        assertEquals(
                "Não foi possível validar uma correspondência "
                        + "ITAD para o jogo: " + nome,
                excecao.getMessage()
        );

        verify(jogoRepository, never())
                .save(any(Jogo.class));
    }

    // ==========================================
    // TESTES DE PESQUISA
    // ==========================================

    @Test
    void deveBuscarJogoPorId() {

        Jogo jogo = new Jogo();
        jogo.setNome("Final Fantasy VII");
        jogo.setIdentificadorITAD("itad-teste-1");

        when(jogoRepository.findById(1L))
                .thenReturn(Optional.of(jogo));

        JogoPesquisaDTO resultado =
                jogoService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals("Final Fantasy VII", resultado.getNome());
    }

    @Test
    void deveBuscarJogosPorNome() {

        JogoPesquisaDTO jogo =
                criarJogoIGDB(1L, "Final Fantasy VII");

        when(igdbProvider.pesquisarJogoPorNome("Final"))
                .thenReturn(List.of(jogo));

        List<JogoPesquisaDTO> resultado =
                jogoService.buscarPorNome("Final");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Final Fantasy VII", resultado.get(0).getNome());

        verify(igdbProvider).pesquisarJogoPorNome("Final");
        verifyNoInteractions(jogoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoJogoNaoExistir() {

        when(jogoRepository.findById(999L))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> jogoService.buscarPorId(999L)
        );

        assertEquals(
                "Jogo não encontrado.",
                excecao.getMessage()
        );
    }

    @Test
    void deveRetornarListaVaziaQuandoNenhumJogoForEncontrado() {

        when(igdbProvider.pesquisarJogoPorNome("Inexistente"))
                .thenReturn(List.of());

        List<JogoPesquisaDTO> resultado =
                jogoService.buscarPorNome("Inexistente");

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRetornarListaVaziaQuandoNomeForNull() {

        List<JogoPesquisaDTO> resultado =
                jogoService.buscarPorNome(null);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verifyNoInteractions(igdbProvider);
        verifyNoInteractions(jogoRepository);
    }

    @Test
    void deveRetornarListaVaziaQuandoNomeForEmBranco() {

        List<JogoPesquisaDTO> resultado =
                jogoService.buscarPorNome("   ");

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verifyNoInteractions(igdbProvider);
        verifyNoInteractions(jogoRepository);
    }

    @Test
    void deveRemoverEspacosDasExtremidadesDaPesquisa() {

        JogoPesquisaDTO jogo =
                criarJogoIGDB(1L, "Bloodborne");

        when(igdbProvider.pesquisarJogoPorNome("Bloodborne"))
                .thenReturn(List.of(jogo));

        List<JogoPesquisaDTO> resultado =
                jogoService.buscarPorNome("  Bloodborne  ");

        assertEquals(1, resultado.size());

        verify(igdbProvider)
                .pesquisarJogoPorNome("Bloodborne");
    }

    // ==========================================
    // TESTES DE CADASTRO E PERSISTENCIA
    // ==========================================

    @Test
    void deveRetornarJogoQuandoJaEstiverCadastrado() {

        Jogo jogo = new Jogo();

        jogo.setId(1L);
        jogo.setIdentificadorIGDB(1L);
        jogo.setIdentificadorITAD("abc123");
        jogo.setNome("Final Fantasy VII");

        when(jogoRepository.findByIdentificadorIGDB(1L))
                .thenReturn(Optional.of(jogo));

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(1L);

        assertTrue(resultado.isPresent());

        assertEquals(
                "Final Fantasy VII",
                resultado.get().getNome()
        );

        assertEquals(
                "abc123",
                resultado.get().getIdentificadorITAD()
        );
    }

    @Test
    void deveRetornarVazioQuandoJogoNaoForEncontradoNaIGDB() {

        when(jogoRepository.findByIdentificadorIGDB(999L))
                .thenReturn(Optional.empty());

        when(igdbProvider.pesquisarJogoPorIdentificadorIGDB(999L))
                .thenReturn(null);

        Optional<Jogo> resultado =
                jogoService.obterOuCadastrarJogo(999L);

        assertTrue(resultado.isEmpty());

        verify(jogoRepository, never())
                .save(any(Jogo.class));

        verifyNoInteractions(isThereAnyDealProvider);
    }

    @Test
    void deveSalvarJogoNoRepositorio() {

        JogoPesquisaITADDTO jogoITAD =
                criarJogoITAD(
                        "abc123",
                        "Final Fantasy VII",
                        "game"
                );

        prepararCadastro(
                1L,
                "Final Fantasy VII",
                List.of(jogoITAD)
        );

        Jogo resultado = cadastrarJogo(1L);

        assertEquals("abc123", resultado.getIdentificadorITAD());

        verify(jogoRepository).save(any(Jogo.class));
    }

    @Test
    void naoDeveSalvarNovamenteJogoJaCadastrado() {

        Jogo jogo = new Jogo();

        jogo.setId(1L);
        jogo.setIdentificadorIGDB(1L);
        jogo.setIdentificadorITAD("abc123");
        jogo.setNome("Final Fantasy VII");

        when(jogoRepository.findByIdentificadorIGDB(1L))
                .thenReturn(Optional.of(jogo));

        jogoService.obterOuCadastrarJogo(1L);

        verify(jogoRepository, never())
                .save(any(Jogo.class));

        verifyNoInteractions(igdbProvider);
        verifyNoInteractions(isThereAnyDealProvider);
    }

    @Test
    void naoDeveCadastrarJogoSemCorrespondenciaNaITAD() {

        prepararCadastro(
                1L,
                "Bloodborne",
                List.of()
        );

        verificarCadastroRejeitado(
                1L,
                "Bloodborne"
        );
    }

    @Test
    void naoDeveCadastrarJogoQuandoITADRetornarNull() {

        prepararCadastro(
                1L,
                "Bloodborne",
                null
        );

        verificarCadastroRejeitado(
                1L,
                "Bloodborne"
        );
    }

    // ==========================================
    // TESTES DE CORRESPONDENCIA EXATA
    // ==========================================

    @Test
    void deveCadastrarJogoComIdentificadorITAD() {

        JogoPesquisaITADDTO jogoITAD =
                criarJogoITAD(
                        "abc123",
                        "Final Fantasy VII",
                        "game"
                );

        prepararCadastro(
                1L,
                "Final Fantasy VII",
                List.of(jogoITAD)
        );

        Jogo resultado = cadastrarJogo(1L);

        assertEquals("Final Fantasy VII", resultado.getNome());
        assertEquals("abc123", resultado.getIdentificadorITAD());
    }

    @Test
    void naoDeveCadastrarJogoQuandoHouverCorrespondenciasDuplicadas() {

        JogoPesquisaITADDTO primeiroJogo =
                criarJogoITAD(
                        "abc123",
                        "Final Fantasy VII",
                        "game"
                );

        JogoPesquisaITADDTO segundoJogo =
                criarJogoITAD(
                        "xyz789",
                        "Final Fantasy VII",
                        "game"
                );

        prepararCadastro(
                1L,
                "Final Fantasy VII",
                List.of(primeiroJogo, segundoJogo)
        );

        verificarCadastroRejeitado(
                1L,
                "Final Fantasy VII"
        );
    }

    @Test
    void deveEncontrarCorrespondenciaIgnorandoMaiusculasEMinusculas() {

        JogoPesquisaITADDTO jogoITAD =
                criarJogoITAD(
                        "abc123",
                        "Final Fantasy VII",
                        "game"
                );

        prepararCadastro(
                1L,
                "FINAL FANTASY VII",
                List.of(jogoITAD)
        );

        Jogo resultado = cadastrarJogo(1L);

        assertEquals("abc123", resultado.getIdentificadorITAD());
    }

    @Test
    void deveEncontrarCorrespondenciaIgnorandoDoisPontos() {

        JogoPesquisaITADDTO jogoITAD =
                criarJogoITAD(
                        "abc123",
                        "Dark Souls Remastered",
                        "game"
                );

        prepararCadastro(
                81085L,
                "Dark Souls: Remastered",
                List.of(jogoITAD)
        );

        Jogo resultado = cadastrarJogo(81085L);

        assertEquals("abc123", resultado.getIdentificadorITAD());
    }

    @Test
    void deveEncontrarCorrespondenciaIgnorandoEspacosExtras() {

        JogoPesquisaITADDTO jogoITAD =
                criarJogoITAD(
                        "abc123",
                        "Final Fantasy VII",
                        "game"
                );

        prepararCadastro(
                1L,
                "Final   Fantasy VII",
                List.of(jogoITAD)
        );

        Jogo resultado = cadastrarJogo(1L);

        assertEquals("abc123", resultado.getIdentificadorITAD());
    }

    @Test
    void deveEncontrarCorrespondenciaPorTituloAlternativo() {

        JogoPesquisaITADDTO jogoITAD =
                criarJogoITAD(
                        "alan-wake-2",
                        "Alan Wake 2",
                        "game"
                );

        prepararCadastro(
                185246L,
                "Alan Wake II",
                List.of(jogoITAD)
        );

        when(igdbProvider.buscarTitulosAlternativos(185246L))
                .thenReturn(Set.of("Alan Wake 2"));

        Jogo resultado = cadastrarJogo(185246L);

        assertEquals(
                "alan-wake-2",
                resultado.getIdentificadorITAD()
        );
    }

    @Test
    void devePriorizarCorrespondenciaExataSobreAlternativa() {

        JogoPesquisaITADDTO jogoAlternativo =
                criarJogoITAD(
                        "alternativo",
                        "Alan Wake II Deluxe Edition",
                        "game"
                );

        JogoPesquisaITADDTO jogoExato =
                criarJogoITAD(
                        "exato",
                        "Alan Wake II",
                        "game"
                );

        prepararCadastro(
                185246L,
                "Alan Wake II",
                List.of(jogoAlternativo, jogoExato)
        );

        Jogo resultado = cadastrarJogo(185246L);

        assertEquals("exato", resultado.getIdentificadorITAD());
    }

    @Test
    void deveAceitarCorrespondenciaExataDeDLC() {

        JogoPesquisaITADDTO dlc =
                criarJogoITAD(
                        "phantom-liberty",
                        "Cyberpunk 2077: Phantom Liberty",
                        "dlc"
                );

        JogoPesquisaITADDTO pacote =
                criarJogoITAD(
                        "pacote",
                        "Cyberpunk 2077: Phantom Liberty with Immerse Gamepack",
                        "package"
                );

        prepararCadastro(
                215769L,
                "Cyberpunk 2077: Phantom Liberty",
                List.of(dlc, pacote)
        );

        Jogo resultado = cadastrarJogo(215769L);

        assertEquals(
                "phantom-liberty",
                resultado.getIdentificadorITAD()
        );
    }

    // ==========================================
    // TESTES DE ASSOCIACAO ALTERNATIVA
    // ==========================================

    @Test
    void deveAceitarAssociacaoAlternativaComUnicoJogoCompativel() {

        JogoPesquisaITADDTO jogo =
                criarJogoITAD(
                        "intergrade",
                        "FINAL FANTASY VII REMAKE INTERGRADE",
                        "game"
                );

        JogoPesquisaITADDTO pacote =
                criarJogoITAD(
                        "trilogy",
                        "FINAL FANTASY VII Remake Series Trilogy Edition",
                        "package"
                );

        JogoPesquisaITADDTO soundtrack =
                criarJogoITAD(
                        "soundtrack",
                        "FINAL FANTASY VII REMAKE Original Soundtrack",
                        null
                );

        prepararCadastro(
                11169L,
                "Final Fantasy VII Remake",
                List.of(jogo, pacote, soundtrack)
        );

        when(igdbProvider.buscarTitulosAlternativos(11169L))
                .thenReturn(
                        Set.of("Final Fantasy VII Remake Intergrade")
                );

        Jogo resultado = cadastrarJogo(11169L);

        assertEquals(
                "intergrade",
                resultado.getIdentificadorITAD()
        );
    }

    @Test
    void naoDeveAceitarAssociacaoAlternativaComMultiplosJogos() {

        JogoPesquisaITADDTO remaster =
                criarJogoITAD(
                        "remastered",
                        "Dark Souls Remastered",
                        "game"
                );

        JogoPesquisaITADDTO continuacao =
                criarJogoITAD(
                        "dark-souls-3",
                        "Dark Souls III",
                        "game"
                );

        prepararCadastro(
                2155L,
                "Dark Souls",
                List.of(remaster, continuacao)
        );

        verificarCadastroRejeitado(
                2155L,
                "Dark Souls"
        );
    }

    @Test
    void naoDeveAceitarAssociacaoAlternativaComTituloIncompativel() {

        JogoPesquisaITADDTO jogo =
                criarJogoITAD(
                        "lootborne",
                        "Lootborne",
                        "game"
                );

        prepararCadastro(
                7334L,
                "Bloodborne",
                List.of(jogo)
        );

        verificarCadastroRejeitado(
                7334L,
                "Bloodborne"
        );
    }

    @Test
    void naoDeveAceitarAssociacaoAlternativaComPacote() {

        JogoPesquisaITADDTO pacote =
                criarJogoITAD(
                        "trilogy",
                        "Final Fantasy VII Remake Series Trilogy Edition",
                        "package"
                );

        prepararCadastro(
                11169L,
                "Final Fantasy VII Remake",
                List.of(pacote)
        );

        verificarCadastroRejeitado(
                11169L,
                "Final Fantasy VII Remake"
        );
    }

    @Test
    void naoDeveAceitarAssociacaoAlternativaComTipoNulo() {

        JogoPesquisaITADDTO soundtrack =
                criarJogoITAD(
                        "soundtrack",
                        "Final Fantasy VII Remake Original Soundtrack",
                        null
                );

        prepararCadastro(
                11169L,
                "Final Fantasy VII Remake",
                List.of(soundtrack)
        );

        verificarCadastroRejeitado(
                11169L,
                "Final Fantasy VII Remake"
        );
    }

    @Test
    void naoDeveAceitarAssociacaoAlternativaComDLC() {

        JogoPesquisaITADDTO dlc =
                criarJogoITAD(
                        "phantom-liberty",
                        "Cyberpunk 2077: Phantom Liberty",
                        "dlc"
                );

        prepararCadastro(
                1L,
                "Cyberpunk 2077",
                List.of(dlc)
        );

        verificarCadastroRejeitado(
                1L,
                "Cyberpunk 2077"
        );
    }
}
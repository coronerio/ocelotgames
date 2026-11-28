package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.service.CorrespondenciaJogoService;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

class JogoCorrespondenciaTest {

    private IGDBProvider igdbProvider;
    private JogoService jogoService;

    @BeforeEach
    void configurar() {

        JogoRepository jogoRepository =
                mock(JogoRepository.class);

        igdbProvider = mock(IGDBProvider.class);

        CorrespondenciaJogoService correspondenciaJogoService =
                mock(CorrespondenciaJogoService.class);

        jogoService = new JogoService(
                jogoRepository,
                igdbProvider,
                correspondenciaJogoService
        );
    }

    private JogoPesquisaDTO criarJogo(
            Long id, String nome, String imagem) {

        JogoPesquisaDTO jogo = new JogoPesquisaDTO();

        jogo.setIdentificadorIGDB(id);
        jogo.setNome(nome);
        jogo.setImagemUrl(imagem);

        return jogo;
    }

    @Test
    void deveEncontrarCorrespondenciaExata() {

        String tituloITAD = "Final Fantasy VII";

        JogoPesquisaDTO jogoIGDB = criarJogo(
                100L,
                "Final Fantasy VII",
                "https://images.igdb.com/ff7.jpg"
        );

        when(igdbProvider.pesquisarJogoPorNome(tituloITAD))
                .thenReturn(List.of(jogoIGDB));

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(
                        tituloITAD);

        assertNotNull(resultado);
        assertEquals(100L, resultado.getIdentificadorIGDB());
        assertEquals("Final Fantasy VII", resultado.getNome());
        assertEquals(
                "https://images.igdb.com/ff7.jpg",
                resultado.getImagemUrl()
        );
    }

    @Test
    void deveReconhecerNumeraisRomanos() {

        String tituloITAD = "Final Fantasy VII";

        JogoPesquisaDTO jogoIGDB = criarJogo(
                101L,
                "Final Fantasy 7",
                "https://images.igdb.com/ff7.jpg"
        );

        when(igdbProvider.pesquisarJogoPorNome(tituloITAD))
                .thenReturn(List.of(jogoIGDB));

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(
                        tituloITAD);

        assertNotNull(resultado);
        assertEquals(101L, resultado.getIdentificadorIGDB());
    }

    @Test
    void deveIgnorarSimbolosDeMarcaRegistrada() {

        String tituloITAD = "Battlefield™ 2042 Elite Edition";

        JogoPesquisaDTO jogoIGDB = criarJogo(
                102L,
                "Battlefield 2042 Elite Edition",
                "https://images.igdb.com/battlefield.jpg"
        );

        when(igdbProvider.pesquisarJogoPorNome(tituloITAD))
                .thenReturn(List.of(jogoIGDB));

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(
                        tituloITAD);

        assertNotNull(resultado);
        assertEquals(102L, resultado.getIdentificadorIGDB());
    }

    @Test
    void deveIgnorarDiferencaDeDoisPontos() {

        String tituloITAD = "Final Fantasy: VII";

        JogoPesquisaDTO jogoIGDB = criarJogo(
                103L,
                "Final Fantasy VII",
                "https://images.igdb.com/ff7.jpg"
        );

        when(igdbProvider.pesquisarJogoPorNome(tituloITAD))
                .thenReturn(List.of(jogoIGDB));

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(
                        tituloITAD);

        assertNotNull(resultado);
        assertEquals(103L, resultado.getIdentificadorIGDB());
    }

    @Test
    void naoDeveConfundirEdicoesDiferentes() {

        String tituloITAD =
                "Battlefield 2042 Elite Edition";

        JogoPesquisaDTO jogoIGDB = criarJogo(
                104L,
                "Battlefield 2042",
                "https://images.igdb.com/battlefield.jpg"
        );

        when(igdbProvider.pesquisarJogoPorNome(tituloITAD))
                .thenReturn(List.of(jogoIGDB));

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(
                        tituloITAD);

        assertNull(resultado);
    }

    @Test
    void deveRejeitarCorrespondenciasDuplicadas() {

        String tituloITAD = "Final Fantasy VII";

        JogoPesquisaDTO primeiro = criarJogo(
                105L,
                "Final Fantasy VII",
                "https://images.igdb.com/primeiro.jpg"
        );

        JogoPesquisaDTO segundo = criarJogo(
                106L,
                "Final Fantasy 7",
                "https://images.igdb.com/segundo.jpg"
        );

        when(igdbProvider.pesquisarJogoPorNome(tituloITAD))
                .thenReturn(List.of(primeiro, segundo));

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(
                        tituloITAD);

        assertNull(resultado);
    }

    @Test
    void deveRetornarNullQuandoNaoEncontrarJogos() {

        String tituloITAD = "Jogo Inexistente";

        when(igdbProvider.pesquisarJogoPorNome(tituloITAD))
                .thenReturn(List.of());

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(
                        tituloITAD);

        assertNull(resultado);
    }

    @Test
    void naoDeveConsultarApiComTituloVazio() {

        JogoPesquisaDTO resultado =
                jogoService.buscarCorrespondenciaIGDB(" ");

        assertNull(resultado);

        verifyNoInteractions(igdbProvider);
    }
}
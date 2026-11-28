package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaVitrineDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.RespostaPrecosJogoITADDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;
import br.edu.unoesc.springboot.ocelotGames.service.VitrineService;

@ExtendWith(MockitoExtension.class)
class VitrineServiceTest {

    @Mock
    private IGDBProvider igdbProvider;

    @Mock
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @Mock
    private JogoService jogoService;

    private VitrineService vitrineService;

    @BeforeEach
    void configurar() {
        vitrineService = new VitrineService(
                igdbProvider, isThereAnyDealProvider, jogoService);
    }

    @Test
    void deveSelecionarOfertasPorMaiorEconomiaAbsoluta() {
        configurarCategoriasVazias();

        JogoPesquisaDTO jogoA = criarJogo(1L, "Jogo A");
        JogoPesquisaDTO jogoB = criarJogo(2L, "Jogo B");

        JogoPesquisaITADDTO jogoITADA = criarJogoITAD("itad-a", "Jogo A");
        JogoPesquisaITADDTO jogoITADB = criarJogoITAD("itad-b", "Jogo B");

        OfertaLojaITADDTO ofertaA = criarOferta("80", "100", "BRL");
        OfertaLojaITADDTO ofertaB = criarOferta("120", "200", "BRL");

        when(igdbProvider.buscarLancamentosRecentes(100))
                .thenReturn(List.of(jogoA, jogoB));
        when(igdbProvider.buscarAnosLancamentoPC(List.of(1L, 2L)))
                .thenReturn(Map.of(1L, Set.of(2024), 2L, Set.of(2024)));
        when(isThereAnyDealProvider.pesquisarJogoPorNome("Jogo A"))
                .thenReturn(List.of(jogoITADA));
        when(isThereAnyDealProvider.pesquisarJogoPorNome("Jogo B"))
                .thenReturn(List.of(jogoITADB));
        when(isThereAnyDealProvider.buscarDataLancamento("itad-a"))
                .thenReturn(LocalDate.of(2024, 3, 1));
        when(isThereAnyDealProvider.buscarDataLancamento("itad-b"))
                .thenReturn(LocalDate.of(2024, 8, 1));
        when(isThereAnyDealProvider.buscarPrecosEmLote(anyList()))
                .thenReturn(List.of(
                        new RespostaPrecosJogoITADDTO("itad-a", List.of(ofertaA)),
                        new RespostaPrecosJogoITADDTO("itad-b", List.of(ofertaB))));

        vitrineService.atualizarVitrines();

        List<OfertaVitrineDTO> ofertas = vitrineService.listarLancamentos();
        assertEquals(2, ofertas.size());
        assertEquals("Jogo B", ofertas.get(0).getTitulo());
        assertEquals(0, new BigDecimal("80")
                .compareTo(ofertas.get(0).getEconomiaAbsoluta()));
        assertEquals("Jogo A", ofertas.get(1).getTitulo());
        assertEquals(0, new BigDecimal("20")
                .compareTo(ofertas.get(1).getEconomiaAbsoluta()));
    }

    @Test
    void deveIgnorarOfertasSemDescontoEJogosGratuitos() {
        configurarCategoriasVazias();

        JogoPesquisaDTO jogo = criarJogo(3L, "Jogo C");
        JogoPesquisaITADDTO jogoITAD = criarJogoITAD("itad-c", "Jogo C");

        OfertaLojaITADDTO semDesconto = criarOferta("100", "100", "BRL");
        OfertaLojaITADDTO gratuito = criarOferta("0", "50", "BRL");
        OfertaLojaITADDTO moedaInvalida = criarOferta("40", "100", "USD");

        when(igdbProvider.buscarLancamentosRecentes(100))
                .thenReturn(List.of(jogo));
        when(igdbProvider.buscarAnosLancamentoPC(List.of(3L)))
                .thenReturn(Map.of(3L, Set.of(2024)));
        when(isThereAnyDealProvider.pesquisarJogoPorNome("Jogo C"))
                .thenReturn(List.of(jogoITAD));
        when(isThereAnyDealProvider.buscarDataLancamento("itad-c"))
                .thenReturn(LocalDate.of(2024, 5, 1));
        when(isThereAnyDealProvider.buscarPrecosEmLote(anyList()))
                .thenReturn(List.of(new RespostaPrecosJogoITADDTO(
                        "itad-c", List.of(semDesconto, gratuito, moedaInvalida))));

        vitrineService.atualizarVitrines();

        assertTrue(vitrineService.listarLancamentos().isEmpty());
        verify(isThereAnyDealProvider, times(1)).buscarPrecosEmLote(anyList());
    }

    @Test
    void deveConsultarCacheSemRepetirBuscas() {
        configurarCategoriasVazias();

        vitrineService.atualizarVitrines();
        vitrineService.listarLancamentos();
        vitrineService.listarLancamentos();
        vitrineService.listarLancamentos();

        verify(igdbProvider, times(1)).buscarLancamentosRecentes(100);
    }

    @Test
    void deveConsultarMelhoresOfertasNoCache() {
        configurarCategoriasVazias();

        OfertaPesquisaITADDTO oferta = mock(OfertaPesquisaITADDTO.class);
        JogoPesquisaDTO jogo = criarJogo(10L, "Jogo Teste");

        Map<String, Object> deal = Map.of(
                "price", Map.of("amount", new BigDecimal("50"), "currency", "BRL"),
                "regular", Map.of("amount", new BigDecimal("150"), "currency", "BRL"),
                "cut", 67,
                "shop", Map.of("id", 61, "name", "Steam"),
                "url", "https://example.com/oferta");

        when(oferta.getId()).thenReturn("itad-teste");
        when(oferta.getTitle()).thenReturn("Jogo Teste");
        when(oferta.getDeal()).thenReturn(deal);
        when(isThereAnyDealProvider.buscarMelhoresOfertas(40))
                .thenReturn(List.of(oferta));
        when(jogoService.buscarCorrespondenciaIGDB("Jogo Teste"))
                .thenReturn(jogo);

        vitrineService.atualizarVitrines();

        List<OfertaVitrineDTO> primeiraConsulta = vitrineService.listarMelhores();
        List<OfertaVitrineDTO> segundaConsulta = vitrineService.listarMelhores();

        assertEquals(1, primeiraConsulta.size());
        assertEquals(1, segundaConsulta.size());
        assertEquals("Jogo Teste", primeiraConsulta.get(0).getTitulo());
        assertEquals(0, new BigDecimal("100")
                .compareTo(primeiraConsulta.get(0).getEconomiaAbsoluta()));
        verify(isThereAnyDealProvider, times(1)).buscarMelhoresOfertas(40);
    }

    private void configurarCategoriasVazias() {
        lenient().when(igdbProvider.buscarLancamentosRecentes(100))
                .thenReturn(List.of());
        lenient().when(igdbProvider.buscarJogosAclamados(100))
                .thenReturn(List.of());
        lenient().when(igdbProvider.buscarJogosClassicos(100))
                .thenReturn(List.of());
        lenient().when(igdbProvider.buscarJogosEmAlta())
                .thenReturn(Set.of());
    }

    private JogoPesquisaDTO criarJogo(Long id, String nome) {
        JogoPesquisaDTO jogo = mock(JogoPesquisaDTO.class);
        when(jogo.getIdentificadorIGDB()).thenReturn(id);
        when(jogo.getNome()).thenReturn(nome);
        return jogo;
    }

    private JogoPesquisaITADDTO criarJogoITAD(String id, String titulo) {
        JogoPesquisaITADDTO jogo = mock(JogoPesquisaITADDTO.class);
        when(jogo.getId()).thenReturn(id);
        when(jogo.getTitle()).thenReturn(titulo);
        return jogo;
    }

    private OfertaLojaITADDTO criarOferta(
            String precoAtual, String precoOriginal, String moeda) {
        OfertaLojaITADDTO oferta = mock(OfertaLojaITADDTO.class);
        Map<String, Object> preco = Map.of(
                "amount", new BigDecimal(precoAtual), "currency", moeda);
        Map<String, Object> regular = Map.of(
                "amount", new BigDecimal(precoOriginal), "currency", moeda);
        when(oferta.getPrice()).thenReturn(preco);
        lenient().when(oferta.getRegular()).thenReturn(regular);
        return oferta;
    }
}
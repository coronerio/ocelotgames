
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Loja;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;
import br.edu.unoesc.springboot.ocelotGames.service.MonitoramentoService;

@ExtendWith(MockitoExtension.class)
class MonitoramentoServiceTest {

    @Mock
    private ItemListaDesejosRepository itemListaDesejosRepository;

    @Mock
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @Mock
    private OfertaRepository ofertaRepository;

    @Mock
    private LojaRepository lojaRepository;

    @InjectMocks
    private MonitoramentoService monitoramentoService;

    private Jogo jogo;
    private Loja loja;

    @BeforeEach
    void configurar() {

        jogo = new Jogo();
        jogo.setId(1L);
        jogo.setNome("The Witcher 3");
        jogo.setIdentificadorITAD("witcher-3");

        loja = new Loja();
        loja.setId(10L);
    }

    private OfertaLojaITADDTO criarOfertaDTO(
            double precoAtual,
            double precoOriginal,
            int desconto) {

        Map<String, Object> shop = Map.of(
                "id", 123
        );

        Map<String, Object> price = Map.of(
                "amount", precoAtual,
                "currency", "BRL"
        );

        Map<String, Object> regular = Map.of(
                "amount", precoOriginal,
                "currency", "BRL"
        );

        return new OfertaLojaITADDTO(
                shop,
                price,
                regular,
                desconto,
                "https://exemplo.com/oferta"
        );
    }

    private OfertaLojaITADDTO criarOfertaDTO() {
        return criarOfertaDTO(29.99, 99.99, 70);
    }

    private Oferta criarOfertaExistente(
            Long id,
            Loja loja,
            boolean disponivel) {

        Oferta oferta = new Oferta();
        oferta.setId(id);
        oferta.setJogo(jogo);
        oferta.setLoja(loja);
        oferta.setDisponivel(disponivel);

        return oferta;
    }

    // TESTES ORIGINAIS

    @Test
    void deveBuscarJogosMonitorados() {

        when(itemListaDesejosRepository.buscarJogosMonitorados())
                .thenReturn(List.of(jogo));

        List<Jogo> resultado =
                monitoramentoService.buscarJogosMonitorados();

        assertEquals(1, resultado.size());
        assertEquals("The Witcher 3", resultado.get(0).getNome());

        verify(itemListaDesejosRepository).buscarJogosMonitorados();
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremJogosMonitorados() {

        when(itemListaDesejosRepository.buscarJogosMonitorados())
                .thenReturn(List.of());

        List<Jogo> resultado =
                monitoramentoService.buscarJogosMonitorados();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveCadastrarNovaOferta() {

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of(criarOfertaDTO()));

        when(lojaRepository.findByIdentificadorExterno("123"))
                .thenReturn(Optional.of(loja));

        when(ofertaRepository.findByJogoIdAndLojaId(1L, 10L))
                .thenReturn(Optional.empty());

        monitoramentoService.atualizarPrecos(List.of(jogo));

        verify(ofertaRepository).save(argThat(oferta ->
                oferta.getJogo().equals(jogo)
                && oferta.getLoja().equals(loja)
                && oferta.getPrecoAtual().compareTo(
                        new BigDecimal("29.99")) == 0
                && oferta.getPrecoOriginal().compareTo(
                        new BigDecimal("99.99")) == 0
                && oferta.getPercentualDesconto().compareTo(
                        new BigDecimal("70")) == 0
                && oferta.getMoeda().equals("BRL")
                && oferta.getUrlOferta().equals(
                        "https://exemplo.com/oferta")
                && oferta.getIdentificadorExterno().equals(
                        "https://exemplo.com/oferta")
                && oferta.getDataConsulta() != null
                && Boolean.TRUE.equals(oferta.getDisponivel())
        ));
    }

    @Test
    void deveAtualizarOfertaExistente() {

        Oferta ofertaExistente =
                criarOfertaExistente(50L, loja, true);

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of(criarOfertaDTO()));

        when(lojaRepository.findByIdentificadorExterno("123"))
                .thenReturn(Optional.of(loja));

        when(ofertaRepository.findByJogoIdAndLojaId(1L, 10L))
                .thenReturn(Optional.of(ofertaExistente));

        monitoramentoService.atualizarPrecos(List.of(jogo));

        verify(ofertaRepository).save(argThat(oferta ->
                oferta.getId().equals(50L)
                && oferta.getPrecoAtual().compareTo(
                        new BigDecimal("29.99")) == 0
                && oferta.getPrecoOriginal().compareTo(
                        new BigDecimal("99.99")) == 0
                && oferta.getPercentualDesconto().compareTo(
                        new BigDecimal("70")) == 0
        ));
    }

    @Test
    void naoDeveConsultarAPIQuandoNaoExistiremJogos() {

        monitoramentoService.atualizarPrecos(List.of());

        verifyNoInteractions(isThereAnyDealProvider);
        verifyNoInteractions(lojaRepository);
        verifyNoInteractions(ofertaRepository);
    }

    @Test
    void deveLancarExcecaoQuandoLojaNaoEstiverCadastrada() {

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of(criarOfertaDTO()));

        when(lojaRepository.findByIdentificadorExterno("123"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                monitoramentoService.atualizarPrecos(List.of(jogo))
        );

        verify(ofertaRepository, never()).save(any(Oferta.class));
    }

    @Test
    void deveOrquestrarMonitoramentoQuandoExistiremJogos() {

        when(itemListaDesejosRepository.buscarJogosMonitorados())
                .thenReturn(List.of());

        monitoramentoService.monitorarOfertas();

        verify(itemListaDesejosRepository).buscarJogosMonitorados();
        verifyNoInteractions(isThereAnyDealProvider);
    }

    // NOVOS TESTES

    @Test
    void deveManterOfertaDisponivelMesmoSemDesconto() {

        Oferta ofertaExistente =
                criarOfertaExistente(50L, loja, true);

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of(
                        criarOfertaDTO(99.99, 99.99, 0)
                ));

        when(lojaRepository.findByIdentificadorExterno("123"))
                .thenReturn(Optional.of(loja));

        when(ofertaRepository.findByJogoIdAndLojaId(1L, 10L))
                .thenReturn(Optional.of(ofertaExistente));

        monitoramentoService.atualizarPrecos(List.of(jogo));

        assertTrue(ofertaExistente.getDisponivel());

        assertEquals(
                0,
                ofertaExistente.getPercentualDesconto()
                        .compareTo(BigDecimal.ZERO)
        );

        assertEquals(
                0,
                ofertaExistente.getPrecoAtual()
                        .compareTo(new BigDecimal("99.99"))
        );
    }

    @Test
    void deveManterOfertaDisponivelQuandoPromocaoTerminar() {

        Oferta ofertaExistente =
                criarOfertaExistente(50L, loja, true);

        ofertaExistente.setPrecoAtual(
                new BigDecimal("29.99")
        );

        ofertaExistente.setPrecoOriginal(
                new BigDecimal("99.99")
        );

        ofertaExistente.setPercentualDesconto(
                new BigDecimal("70")
        );

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of(
                        criarOfertaDTO(99.99, 99.99, 0)
                ));

        when(lojaRepository.findByIdentificadorExterno("123"))
                .thenReturn(Optional.of(loja));

        when(ofertaRepository.findByJogoIdAndLojaId(1L, 10L))
                .thenReturn(Optional.of(ofertaExistente));

        monitoramentoService.atualizarPrecos(List.of(jogo));

        assertTrue(ofertaExistente.getDisponivel());

        assertEquals(
                0,
                ofertaExistente.getPrecoAtual()
                        .compareTo(new BigDecimal("99.99"))
        );

        assertEquals(
                0,
                ofertaExistente.getPercentualDesconto()
                        .compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void deveDesativarOfertaAusenteNaResposta() {

        Oferta ofertaAntiga =
                criarOfertaExistente(50L, loja, true);

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of());

        when(ofertaRepository.findByJogoId(1L))
                .thenReturn(List.of(ofertaAntiga));

        monitoramentoService.atualizarPrecos(List.of(jogo));

        assertFalse(ofertaAntiga.getDisponivel());

        verify(ofertaRepository).save(ofertaAntiga);
    }

    @Test
    void deveReativarOfertaQueReapareceu() {

        Oferta ofertaExistente =
                criarOfertaExistente(50L, loja, false);

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of(criarOfertaDTO()));

        when(lojaRepository.findByIdentificadorExterno("123"))
                .thenReturn(Optional.of(loja));

        when(ofertaRepository.findByJogoIdAndLojaId(1L, 10L))
                .thenReturn(Optional.of(ofertaExistente));

        monitoramentoService.atualizarPrecos(List.of(jogo));

        assertTrue(ofertaExistente.getDisponivel());

        verify(ofertaRepository).save(ofertaExistente);
    }

    @Test
    void naoDeveDesativarOfertasQuandoAPIFalhar() {

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenThrow(new RuntimeException("Erro na ITAD"));

        assertThrows(RuntimeException.class, () ->
                monitoramentoService.atualizarPrecos(List.of(jogo))
        );

        verify(ofertaRepository, never()).findByJogoId(anyLong());

        verify(ofertaRepository, never())
                .save(any(Oferta.class));
    }

    @Test
    void deveIgnorarJogoSemIdentificadorITAD() {

        Jogo jogoSemITAD = new Jogo();
        jogoSemITAD.setId(2L);
        jogoSemITAD.setNome("Bloodborne");

        monitoramentoService.atualizarPrecos(
                List.of(jogoSemITAD)
        );

        verifyNoInteractions(isThereAnyDealProvider);
        verifyNoInteractions(ofertaRepository);
        verifyNoInteractions(lojaRepository);
    }

    @Test
    void deveContinuarMonitoramentoAposJogoSemITAD() {

        Jogo jogoSemITAD = new Jogo();
        jogoSemITAD.setId(2L);
        jogoSemITAD.setNome("Bloodborne");

        when(isThereAnyDealProvider.buscarOfertasPorJogo("witcher-3"))
                .thenReturn(List.of());

        monitoramentoService.atualizarPrecos(
                List.of(jogoSemITAD, jogo)
        );

        verify(isThereAnyDealProvider)
                .buscarOfertasPorJogo("witcher-3");

        verify(isThereAnyDealProvider, times(1))
                .buscarOfertasPorJogo(anyString());
    }
}

package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.edu.unoesc.springboot.ocelotGames.dto.HistoricoPrecoDTO;
import br.edu.unoesc.springboot.ocelotGames.model.HistoricoPreco;
import br.edu.unoesc.springboot.ocelotGames.repository.HistoricoPrecoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.service.HistoricoPrecoService;

@ExtendWith(MockitoExtension.class)
class HistoricoPrecoServiceTest {

    @Mock
    private HistoricoPrecoRepository historicoPrecoRepository;

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private OfertaRepository ofertaRepository;

    @Mock
    private ItemListaDesejosRepository itemListaDesejosRepository;

    @InjectMocks
    private HistoricoPrecoService historicoPrecoService;

    private HistoricoPreco historico1;
    private HistoricoPreco historico2;

    @BeforeEach
    void configurar() {

        historico1 = new HistoricoPreco();
        historico2 = new HistoricoPreco();

        historico1.setPreco(new BigDecimal("99.90"));
        historico1.setPercentualDesconto(new BigDecimal("20"));
        historico1.setMoeda("BRL");
        historico1.setDataRegistro(
                LocalDateTime.of(2026, 11, 20, 10, 0)
        );

        historico2.setPreco(new BigDecimal("49.90"));
        historico2.setPercentualDesconto(new BigDecimal("50"));
        historico2.setMoeda("BRL");
        historico2.setDataRegistro(
                LocalDateTime.of(2026, 11, 21, 15, 30)
        );
    }

    @Test
    void deveBuscarHistoricoDaOferta() {

        Long ofertaId = 1L;

        List<HistoricoPreco> historicos =
                Arrays.asList(historico1, historico2);

        when(historicoPrecoRepository
                .findByOfertaIdOrderByDataRegistroAsc(ofertaId))
                .thenReturn(historicos);

        List<HistoricoPrecoDTO> resultado =
                historicoPrecoService.buscarHistorico(ofertaId);

        assertNotNull(resultado);
        assertEquals(2, resultado.size());

        HistoricoPrecoDTO primeiro = resultado.get(0);

        assertEquals(
                new BigDecimal("99.90"),
                primeiro.getPreco()
        );

        assertEquals(
                new BigDecimal("20"),
                primeiro.getPercentualDesconto()
        );

        assertEquals("BRL", primeiro.getMoeda());

        assertEquals(
                LocalDateTime.of(2026, 11, 20, 10, 0),
                primeiro.getDataRegistro()
        );

        HistoricoPrecoDTO segundo = resultado.get(1);

        assertEquals(
                new BigDecimal("49.90"),
                segundo.getPreco()
        );

        assertEquals(
                new BigDecimal("50"),
                segundo.getPercentualDesconto()
        );

        assertEquals("BRL", segundo.getMoeda());

        assertEquals(
                LocalDateTime.of(2026, 11, 21, 15, 30),
                segundo.getDataRegistro()
        );

        verify(historicoPrecoRepository)
                .findByOfertaIdOrderByDataRegistroAsc(ofertaId);
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistirHistorico() {

        Long ofertaId = 1L;

        when(historicoPrecoRepository
                .findByOfertaIdOrderByDataRegistroAsc(ofertaId))
                .thenReturn(Collections.emptyList());

        List<HistoricoPrecoDTO> resultado =
                historicoPrecoService.buscarHistorico(ofertaId);

        assertNotNull(resultado);
        assertEquals(0, resultado.size());

        verify(historicoPrecoRepository)
                .findByOfertaIdOrderByDataRegistroAsc(ofertaId);
    }

    @Test
    void deveRetornarMenorPrecoHistorico() {

        Long ofertaId = 1L;

        when(historicoPrecoRepository
                .findFirstByOfertaIdOrderByPrecoAsc(ofertaId))
                .thenReturn(Optional.of(historico2));

        BigDecimal resultado =
                historicoPrecoService.obterMenorPrecoHistorico(ofertaId);

        assertEquals(new BigDecimal("49.90"), resultado);

        verify(historicoPrecoRepository)
                .findFirstByOfertaIdOrderByPrecoAsc(ofertaId);
    }

    @Test
    void deveLancarExcecaoQuandoNaoExistirHistorico() {

        Long ofertaId = 1L;

        when(historicoPrecoRepository
                .findFirstByOfertaIdOrderByPrecoAsc(ofertaId))
                .thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> historicoPrecoService
                        .obterMenorPrecoHistorico(ofertaId)
        );

        assertEquals(
                "Nenhum histórico de preço encontrado para essa oferta.",
                excecao.getMessage()
        );

        verify(historicoPrecoRepository)
                .findFirstByOfertaIdOrderByPrecoAsc(ofertaId);
    }
}
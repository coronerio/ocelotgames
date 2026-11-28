package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import br.edu.unoesc.springboot.ocelotGames.dto.OfertaDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Loja;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;
import br.edu.unoesc.springboot.ocelotGames.service.OfertaService;

@ExtendWith(MockitoExtension.class)
class OfertaServiceTest {

    @Mock
    private OfertaRepository ofertaRepository;

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private LojaRepository lojaRepository;

    @InjectMocks
    private OfertaService ofertaService;

    private Oferta oferta;
    private Jogo jogo;
    private Loja loja;

    @BeforeEach
    void configurar() {
        jogo = new Jogo();
        jogo.setId(1L);
        jogo.setNome("Final Fantasy VII Remake");
        jogo.setImagemURL("https://exemplo.com/imagem.jpg");

        loja = new Loja();
        loja.setId(1L);
        loja.setNome("Steam");

        oferta = new Oferta();
        oferta.setIdentificadorExterno("oferta-123");
        oferta.setJogo(jogo);
        oferta.setLoja(loja);
        oferta.setPrecoAtual(new BigDecimal("49.90"));
        oferta.setPrecoOriginal(new BigDecimal("199.90"));
        oferta.setPercentualDesconto(new BigDecimal("75.00"));
        oferta.setMoeda("BRL");
        oferta.setUrlOferta("https://exemplo.com/oferta");
    }

    @Test
    void deveListarMelhoresOfertas() {
        when(ofertaRepository.listarMelhoresOfertas(PageRequest.of(0, 5)))
                .thenReturn(Arrays.asList(oferta));

        List<OfertaDTO> resultado = ofertaService.listarMelhoresOfertas();

        assertEquals(1, resultado.size());
        assertEquals("oferta-123", resultado.get(0).getIdentificadorExterno());

        verify(ofertaRepository).listarMelhoresOfertas(PageRequest.of(0, 5));
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremMelhoresOfertas() {
        when(ofertaRepository.listarMelhoresOfertas(PageRequest.of(0, 5)))
                .thenReturn(Collections.emptyList());

        List<OfertaDTO> resultado = ofertaService.listarMelhoresOfertas();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveListarOfertasPorLoja() {
        when(lojaRepository.existsById(1L)).thenReturn(true);
        when(ofertaRepository.findByLojaId(1L))
                .thenReturn(Arrays.asList(oferta));

        List<OfertaDTO> resultado = ofertaService.listarOfertasPorLoja(1L);

        assertEquals(1, resultado.size());
        assertEquals("Steam", resultado.get(0).getNomeLoja());

        verify(lojaRepository).existsById(1L);
        verify(ofertaRepository).findByLojaId(1L);
    }

    @Test
    void deveLancarExcecaoQuandoLojaNaoExistir() {
        when(lojaRepository.existsById(1L)).thenReturn(false);

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> ofertaService.listarOfertasPorLoja(1L)
        );

        assertEquals("Loja não existe.", excecao.getMessage());

        verify(ofertaRepository, never()).findByLojaId(anyLong());
    }

    @Test
    void deveLancarExcecaoQuandoLojaNaoPossuirOfertas() {
        when(lojaRepository.existsById(1L)).thenReturn(true);
        when(ofertaRepository.findByLojaId(1L))
                .thenReturn(Collections.emptyList());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> ofertaService.listarOfertasPorLoja(1L)
        );

        assertEquals("Nenhuma oferta encontrada para essa loja.", excecao.getMessage());
    }

    @Test
    void deveListarOfertasPorJogo() {
        when(jogoRepository.existsById(1L)).thenReturn(true);
        when(ofertaRepository.findByJogoId(1L))
                .thenReturn(Arrays.asList(oferta));

        List<OfertaDTO> resultado = ofertaService.listarOfertasPorJogo(1L);

        assertEquals(1, resultado.size());
        assertEquals("Final Fantasy VII Remake", resultado.get(0).getNomeJogo());

        verify(jogoRepository).existsById(1L);
        verify(ofertaRepository).findByJogoId(1L);
    }

    @Test
    void deveLancarExcecaoQuandoJogoNaoExistir() {
        when(jogoRepository.existsById(1L)).thenReturn(false);

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> ofertaService.listarOfertasPorJogo(1L)
        );

        assertEquals("Jogo não encontrado.", excecao.getMessage());

        verify(ofertaRepository, never()).findByJogoId(anyLong());
    }

    @Test
    void deveLancarExcecaoQuandoJogoNaoPossuirOfertas() {
        when(jogoRepository.existsById(1L)).thenReturn(true);
        when(ofertaRepository.findByJogoId(1L))
                .thenReturn(Collections.emptyList());

        RuntimeException excecao = assertThrows(
                RuntimeException.class,
                () -> ofertaService.listarOfertasPorJogo(1L)
        );

        assertEquals("Nenhuma oferta encontrada para esse jogo.", excecao.getMessage());
    }
}

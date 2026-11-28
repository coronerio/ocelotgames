
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.edu.unoesc.springboot.ocelotGames.dto.LojaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Loja;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;
import br.edu.unoesc.springboot.ocelotGames.service.LojaService;

@ExtendWith(MockitoExtension.class)
class LojaServiceTest {

    @Mock
    private LojaRepository lojaRepository;

    @Mock
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @InjectMocks
    private LojaService lojaService;

    private LojaPesquisaITADDTO lojaITAD;

    @BeforeEach
    void configurar() {

        lojaITAD = new LojaPesquisaITADDTO();

        lojaITAD.setId(61);
        lojaITAD.setTitle("Steam");
        lojaITAD.setDeals(100);
        lojaITAD.setGames(1000);
    }

    @Test
    void deveCadastrarNovaLoja() {

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(List.of(lojaITAD));

        when(lojaRepository.findByIdentificadorExterno("61"))
                .thenReturn(Optional.empty());

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(1, quantidade);

        ArgumentCaptor<Loja> captor =
                ArgumentCaptor.forClass(Loja.class);

        verify(lojaRepository).save(captor.capture());

        Loja lojaSalva = captor.getValue();

        assertEquals("61", lojaSalva.getIdentificadorExterno());
        assertEquals("Steam", lojaSalva.getNome());
        assertTrue(lojaSalva.getAtivo());
    }

    @Test
    void naoDeveCadastrarLojaDuplicada() {

        Loja lojaExistente = new Loja();

        lojaExistente.setId(1L);
        lojaExistente.setIdentificadorExterno("61");
        lojaExistente.setNome("Steam");

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(List.of(lojaITAD));

        when(lojaRepository.findByIdentificadorExterno("61"))
                .thenReturn(Optional.of(lojaExistente));

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(0, quantidade);

        verify(lojaRepository, never()).save(any(Loja.class));
    }

    @Test
    void deveCadastrarMultiplasLojas() {

        LojaPesquisaITADDTO epic =
                new LojaPesquisaITADDTO();

        epic.setId(16);
        epic.setTitle("Epic Games Store");

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(Arrays.asList(lojaITAD, epic));

        when(lojaRepository.findByIdentificadorExterno("61"))
                .thenReturn(Optional.empty());

        when(lojaRepository.findByIdentificadorExterno("16"))
                .thenReturn(Optional.empty());

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(2, quantidade);

        verify(lojaRepository, times(2))
                .save(any(Loja.class));
    }

    @Test
    void deveRetornarZeroQuandoNaoExistiremLojas() {

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(Collections.emptyList());

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(0, quantidade);

        verifyNoInteractions(lojaRepository);
    }

    @Test
    void deveLancarExcecaoQuandoAPIRetornarNull() {

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(null);

        IllegalStateException excecao = assertThrows(
                IllegalStateException.class,
                () -> lojaService.sincronizarLojas()
        );

        assertEquals(
                "Não foi possível obter as lojas da ITAD.",
                excecao.getMessage()
        );

        verifyNoInteractions(lojaRepository);
    }

    @Test
    void deveIgnorarLojaSemIdentificador() {

        lojaITAD.setId(null);

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(List.of(lojaITAD));

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(0, quantidade);

        verifyNoInteractions(lojaRepository);
    }

    @Test
    void deveIgnorarLojaSemNome() {

        lojaITAD.setTitle(null);

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(List.of(lojaITAD));

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(0, quantidade);

        verifyNoInteractions(lojaRepository);
    }

    @Test
    void deveIgnorarLojaComNomeVazio() {

        lojaITAD.setTitle("   ");

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(List.of(lojaITAD));

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(0, quantidade);

        verifyNoInteractions(lojaRepository);
    }

    @Test
    void deveCadastrarSomenteLojasAusentes() {

        LojaPesquisaITADDTO epic =
                new LojaPesquisaITADDTO();

        epic.setId(16);
        epic.setTitle("Epic Games Store");

        Loja lojaExistente = new Loja();

        lojaExistente.setId(1L);
        lojaExistente.setIdentificadorExterno("61");
        lojaExistente.setNome("Steam");

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(Arrays.asList(lojaITAD, epic));

        when(lojaRepository.findByIdentificadorExterno("61"))
                .thenReturn(Optional.of(lojaExistente));

        when(lojaRepository.findByIdentificadorExterno("16"))
                .thenReturn(Optional.empty());

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(1, quantidade);

        ArgumentCaptor<Loja> captor =
                ArgumentCaptor.forClass(Loja.class);

        verify(lojaRepository, times(1))
                .save(captor.capture());

        assertEquals(
                "16",
                captor.getValue().getIdentificadorExterno()
        );

        assertEquals(
                "Epic Games Store",
                captor.getValue().getNome()
        );
    }

    @Test
    void deveIgnorarEntradaNulaNaLista() {

        when(isThereAnyDealProvider.buscarLojas())
                .thenReturn(Arrays.asList(null, lojaITAD));

        when(lojaRepository.findByIdentificadorExterno("61"))
                .thenReturn(Optional.empty());

        int quantidade = lojaService.sincronizarLojas();

        assertEquals(1, quantidade);

        verify(lojaRepository, times(1))
                .save(any(Loja.class));
    }
}

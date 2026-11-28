
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;

@SpringBootTest
class IGDBProviderTest {

    @Autowired
    private IGDBProvider igdbProvider;

    @Test
    void deveBuscarLancamentosRecentes() {

        List<JogoPesquisaDTO> jogos =
                igdbProvider.buscarLancamentosRecentes(20);

        assertNotNull(jogos);
        assertFalse(jogos.isEmpty());

        LocalDate hoje =
                LocalDate.now(ZoneId.of("America/Sao_Paulo"));

        LocalDate limiteInicial = hoje.minusDays(365);

        for (JogoPesquisaDTO jogo : jogos) {

            assertNotNull(jogo.getIdentificadorIGDB());
            assertNotNull(jogo.getDataLancamento());

            assertFalse(
                    jogo.getDataLancamento().isBefore(limiteInicial)
            );

            assertFalse(
                    jogo.getDataLancamento().isAfter(hoje)
            );
        }

        System.out.println(
                "Lancamentos encontrados: " + jogos.size()
        );
    }

    @Test
    void deveBuscarJogosAclamados() {

        List<JogoPesquisaDTO> jogos =
                igdbProvider.buscarJogosAclamados(20);

        assertNotNull(jogos);
        assertFalse(jogos.isEmpty());

        for (JogoPesquisaDTO jogo : jogos) {

            assertNotNull(jogo.getIdentificadorIGDB());
            assertNotNull(jogo.getAvaliacao());
            assertNotNull(jogo.getQuantidadeAvaliacoes());

            assertTrue(
                    jogo.getAvaliacao().doubleValue() > 90
            );

            assertTrue(
                    jogo.getQuantidadeAvaliacoes() >= 100
            );
        }

        System.out.println(
                "Jogos aclamados encontrados: " + jogos.size()
        );
    }

    @Test
    void deveBuscarJogosClassicos() {

        List<JogoPesquisaDTO> jogos =
                igdbProvider.buscarJogosClassicos(20);

        assertNotNull(jogos);
        assertFalse(jogos.isEmpty());

        LocalDate limite =
                LocalDate.now(ZoneId.of("America/Sao_Paulo"))
                        .minusYears(10);

        for (JogoPesquisaDTO jogo : jogos) {

            assertNotNull(jogo.getIdentificadorIGDB());
            assertNotNull(jogo.getDataLancamento());

            assertFalse(
                    jogo.getDataLancamento().isAfter(limite),
                    "O jogo " + jogo.getNome()
                    + " não atende ao critério de clássico."
            );
        }

        System.out.println(
                "Classicos encontrados: " + jogos.size()
        );
    }

    @Test
    void deveBuscarJogosEmAlta() {

        Set<Long> identificadores =
                igdbProvider.buscarJogosEmAlta();

        assertNotNull(identificadores);
        assertFalse(identificadores.isEmpty());

        for (Long identificador : identificadores) {
            assertNotNull(identificador);
            assertTrue(identificador > 0);
        }

        System.out.println(
                "Jogos em alta encontrados: "
                        + identificadores.size()
        );
    }
}

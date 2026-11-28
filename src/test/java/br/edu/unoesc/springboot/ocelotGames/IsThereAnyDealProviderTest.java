
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.RespostaPrecosJogoITADDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;

@SpringBootTest
class IsThereAnyDealProviderTest {

    @Autowired
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @Test
    void deveConsultarPrecosDeVariosJogos() {

        List<String> nomes = List.of(
                "Hollow Knight",
                "Stardew Valley"
        );

        List<String> identificadores = new ArrayList<>();

        for (String nome : nomes) {

            List<JogoPesquisaITADDTO> encontrados =
                    isThereAnyDealProvider.pesquisarJogoPorNome(nome);

            assertNotNull(encontrados);
            assertFalse(encontrados.isEmpty());

            String identificador = null;

            for (JogoPesquisaITADDTO jogo : encontrados) {

                if (jogo.getTitle() != null
                        && jogo.getTitle().equalsIgnoreCase(nome)) {

                    identificador = jogo.getId();
                    break;
                }
            }

            assertNotNull(
                    identificador,
                    "Correspondência ITAD não encontrada: " + nome
            );

            identificadores.add(identificador);
        }

        List<RespostaPrecosJogoITADDTO> resultados =
                isThereAnyDealProvider.buscarPrecosEmLote(
                        identificadores
                );

        assertNotNull(resultados);
        assertEquals(2, resultados.size());

        for (RespostaPrecosJogoITADDTO resultado : resultados) {

            assertNotNull(resultado);
            assertNotNull(resultado.getDeals());

            System.out.println(
                    "Ofertas retornadas: "
                    + resultado.getDeals().size()
            );
        }
    }

    @Test
    void deveRetornarListaVaziaSemIdentificadores() {

        List<RespostaPrecosJogoITADDTO> resultados =
                isThereAnyDealProvider.buscarPrecosEmLote(
                        List.of()
                );

        assertNotNull(resultados);
        assertTrue(resultados.isEmpty());
    }

    @Test
    void deveRemoverIdentificadoresDuplicados() {

        List<JogoPesquisaITADDTO> encontrados =
                isThereAnyDealProvider.pesquisarJogoPorNome(
                        "Hollow Knight"
                );

        assertNotNull(encontrados);

        String identificador = encontrados.stream()
                .filter(jogo ->
                        "Hollow Knight".equalsIgnoreCase(
                                jogo.getTitle()
                        )
                )
                .map(JogoPesquisaITADDTO::getId)
                .findFirst()
                .orElseThrow();

        List<RespostaPrecosJogoITADDTO> resultados =
                isThereAnyDealProvider.buscarPrecosEmLote(
                        List.of(
                                identificador,
                                identificador,
                                identificador
                        )
                );

        assertNotNull(resultados);
        assertEquals(1, resultados.size());
    }
}

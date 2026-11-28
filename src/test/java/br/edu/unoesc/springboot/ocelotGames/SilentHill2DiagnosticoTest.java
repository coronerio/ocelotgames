
package br.edu.unoesc.springboot.ocelotGames;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;

@SpringBootTest
class SilentHill2DiagnosticoTest {

    @Autowired
    private IGDBProvider igdbProvider;

    @Autowired
    private IsThereAnyDealProvider itadProvider;

    @Test
    void diagnosticarCorrespondencias() {

        String titulo = "Silent Hill 2";

        System.out.println("\n===== RESULTADOS IGDB =====");

        List<JogoPesquisaDTO> jogosIGDB =
                igdbProvider.pesquisarJogoPorNome(titulo);

        if (jogosIGDB == null) {
            jogosIGDB = List.of();
        }

        List<Long> ids = jogosIGDB.stream()
                .filter(j -> j != null
                        && j.getIdentificadorIGDB() != null)
                .map(JogoPesquisaDTO::getIdentificadorIGDB)
                .distinct()
                .toList();

        Map<Long, Set<Integer>> anosPC = ids.isEmpty()
                ? Map.of()
                : igdbProvider.buscarAnosLancamentoPC(ids);

        if (anosPC == null) {
            anosPC = Map.of();
        }

        for (JogoPesquisaDTO jogo : jogosIGDB) {

            if (jogo == null) {
                continue;
            }

            System.out.println("ID: "
                    + jogo.getIdentificadorIGDB());

            System.out.println("Nome: " + jogo.getNome());

            System.out.println("Lançamento original: "
                    + jogo.getDataLancamento());

            System.out.println("Anos PC: "
                    + anosPC.getOrDefault(
                            jogo.getIdentificadorIGDB(),
                            Set.of()));

            System.out.println("--------------------");
        }

        System.out.println("\n===== RESULTADOS ITAD =====");

        List<JogoPesquisaITADDTO> jogosITAD =
                itadProvider.pesquisarJogoPorNome(titulo);

        if (jogosITAD == null) {
            jogosITAD = List.of();
        }

        for (JogoPesquisaITADDTO jogo : jogosITAD) {

            if (jogo == null) {
                continue;
            }

            System.out.println("ID: " + jogo.getId());
            System.out.println("Título: " + jogo.getTitle());
            System.out.println("Tipo: " + jogo.getType());

            try {
                LocalDate data =
                        itadProvider.buscarDataLancamento(
                                jogo.getId());

                System.out.println("Lançamento ITAD: " + data);

            } catch (Exception erro) {
                System.out.println("Erro ao consultar data: "
                        + erro.getMessage());
            }

            System.out.println("--------------------");
        }
    }
}

package br.edu.unoesc.springboot.ocelotGames;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;

@SpringBootTest
class CorrespondenciaJogoTest {

    @Autowired
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @Test
    void investigarCorrespondenciasITAD() {

        List<String> nomes = List.of(
                "Final Fantasy",
                "Final Fantasy I",
                "Final Fantasy VII",
                "Final Fantasy VII Remake"
        );

        for (String nome : nomes) {

            System.out.println("\n==============================");
            System.out.println("PESQUISA: " + nome);
            System.out.println("==============================");

            List<JogoPesquisaITADDTO> jogos =
                    isThereAnyDealProvider.pesquisarJogoPorNome(nome, 100);

            for (JogoPesquisaITADDTO jogo : jogos) {

                System.out.println("Título: " + jogo.getTitle());
                System.out.println("ID: " + jogo.getId());
                System.out.println("Slug: " + jogo.getSlug());
                System.out.println("------------------------------");
            }
        }
    }
}

package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;

@SpringBootTest
class IsThereAnyDealRealTest {

    @Autowired
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @Test
    void deveConsultarPrecosDeJogoReal() {

        List<JogoPesquisaITADDTO> jogos =
                isThereAnyDealProvider.pesquisarJogoPorNome(
                        "The Witcher 3"
                );

        assertNotNull(jogos);
        assertFalse(jogos.isEmpty());

        JogoPesquisaITADDTO jogo = jogos.stream()
                .filter(j -> j.getTitle() != null
                        && j.getTitle().equalsIgnoreCase(
                                "The Witcher 3: Wild Hunt"))
                .findFirst()
                .orElse(jogos.get(0));

        assertNotNull(jogo.getId());
        assertFalse(jogo.getId().isBlank());

        System.out.println("Jogo: " + jogo.getTitle());
        System.out.println("Identificador ITAD: " + jogo.getId());

        List<OfertaLojaITADDTO> ofertas =
                isThereAnyDealProvider.buscarOfertasPorJogo(
                        jogo.getId()
                );

        assertNotNull(ofertas);

        System.out.println("Quantidade de ofertas: " + ofertas.size());

        for (OfertaLojaITADDTO oferta : ofertas) {

            assertEquals(
                    "BRL",
                    oferta.getPrice().get("currency").toString()
            );

            System.out.println("-------------------------");
            System.out.println("Loja: " + oferta.getShop());
            System.out.println("Preço atual: " + oferta.getPrice());
            System.out.println("Preço original: " + oferta.getRegular());
            System.out.println("Desconto: " + oferta.getCut() + "%");
        }
    }
}

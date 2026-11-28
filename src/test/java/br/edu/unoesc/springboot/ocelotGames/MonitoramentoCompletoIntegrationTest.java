
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.HistoricoPrecoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;
import br.edu.unoesc.springboot.ocelotGames.service.MonitoramentoService;

@SpringBootTest
@Transactional
class MonitoramentoCompletoIntegrationTest {

    @Autowired
    private MonitoramentoService monitoramentoService;

    @Autowired
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @Autowired
    private JogoRepository jogoRepository;

    @Autowired
    private OfertaRepository ofertaRepository;

    @Autowired
    private HistoricoPrecoRepository historicoPrecoRepository;

    @Test
    void deveMonitorarJogoRealERegistrarHistorico() {

        List<JogoPesquisaITADDTO> jogosITAD =
                isThereAnyDealProvider.pesquisarJogoPorNome(
                        "The Witcher 3"
                );

        assertNotNull(jogosITAD);
        assertFalse(jogosITAD.isEmpty());

        JogoPesquisaITADDTO jogoITAD = jogosITAD.stream()
                .filter(jogo -> "The Witcher 3: Wild Hunt"
                        .equalsIgnoreCase(jogo.getTitle()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Jogo esperado não encontrado na ITAD."
                ));

        Jogo jogo = new Jogo();

        jogo.setIdentificadorIGDB(-999998L);
        jogo.setNome(jogoITAD.getTitle());
        jogo.setIdentificadorITAD(jogoITAD.getId());

        jogo = jogoRepository.saveAndFlush(jogo);

        monitoramentoService.atualizarPrecos(List.of(jogo));

        List<Oferta> ofertas =
                ofertaRepository.findByJogoId(jogo.getId());

        assertFalse(
                ofertas.isEmpty(),
                "O monitoramento deveria cadastrar ofertas."
        );

        for (Oferta oferta : ofertas) {

            assertNotNull(oferta.getLoja());
            assertNotNull(oferta.getPrecoAtual());
            assertNotNull(oferta.getPrecoOriginal());

            assertEquals("BRL", oferta.getMoeda());
            assertTrue(oferta.getDisponivel());

            assertFalse(
                    historicoPrecoRepository
                            .findByOfertaId(oferta.getId())
                            .isEmpty(),
                    "Cada oferta deve possuir um histórico inicial."
            );

            System.out.println("--------------------------");
            System.out.println("Loja: " + oferta.getLoja().getNome());
            System.out.println("Preço: " + oferta.getPrecoAtual());
            System.out.println("Desconto: "
                    + oferta.getPercentualDesconto() + "%");
        }

        System.out.println(
                "Total de ofertas cadastradas: " + ofertas.size()
        );
    }
}

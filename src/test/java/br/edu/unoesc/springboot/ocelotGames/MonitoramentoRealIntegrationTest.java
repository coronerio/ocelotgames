package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.model.HistoricoPreco;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Loja;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.repository.HistoricoPrecoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;

@SpringBootTest
@Transactional
class MonitoramentoRealIntegrationTest {

    @Autowired
    private JogoRepository jogoRepository;

    @Autowired
    private LojaRepository lojaRepository;

    @Autowired
    private OfertaRepository ofertaRepository;

    @Autowired
    private HistoricoPrecoRepository historicoPrecoRepository;

    private Oferta criarOfertaDeTeste() {

        Jogo jogo = new Jogo();
        jogo.setIdentificadorIGDB(-999999L);
        jogo.setIdentificadorITAD("itad-teste-historico");
        jogo.setNome("Jogo Teste Historico");

        jogo = jogoRepository.saveAndFlush(jogo);

        Loja loja = new Loja();
        loja.setIdentificadorExterno("teste-historico");
        loja.setNome("Loja Teste Historico");

        loja = lojaRepository.saveAndFlush(loja);

        Oferta oferta = new Oferta();
        oferta.setJogo(jogo);
        oferta.setLoja(loja);
        oferta.setIdentificadorExterno("oferta-teste");
        oferta.setPrecoAtual(new BigDecimal("100.00"));
        oferta.setPrecoOriginal(new BigDecimal("200.00"));
        oferta.setPercentualDesconto(new BigDecimal("50"));
        oferta.setMoeda("BRL");
        oferta.setUrlOferta("https://exemplo.com");
        oferta.setDataConsulta(LocalDateTime.now());
        oferta.setDisponivel(true);

        return ofertaRepository.saveAndFlush(oferta);
    }

    @Test
    void deveRegistrarPrecoInicialNoHistorico() {

        Oferta oferta = criarOfertaDeTeste();

        List<HistoricoPreco> historico =
                historicoPrecoRepository.findByOfertaId(
                        oferta.getId()
                );

        assertEquals(1, historico.size());

        assertEquals(
                0,
                historico.get(0).getPreco()
                        .compareTo(new BigDecimal("100.00"))
        );

        assertEquals(
                "BRL",
                historico.get(0).getMoeda()
        );
    }

    @Test
    void deveRegistrarAlteracaoDePrecoNoHistorico() {

        Oferta oferta = criarOfertaDeTeste();

        oferta.setPrecoAtual(new BigDecimal("80.00"));
        oferta.setPercentualDesconto(new BigDecimal("60"));
        oferta.setDataConsulta(LocalDateTime.now());

        ofertaRepository.saveAndFlush(oferta);

        List<HistoricoPreco> historico =
                historicoPrecoRepository.findByOfertaId(
                        oferta.getId()
                );

        assertEquals(2, historico.size());

        assertTrue(
                historico.stream().anyMatch(registro ->
                        registro.getPreco().compareTo(
                                new BigDecimal("80.00")
                        ) == 0
                )
        );
    }

    @Test
    void naoDeveDuplicarHistoricoQuandoPrecoNaoMudar() {

        Oferta oferta = criarOfertaDeTeste();

        oferta.setDataConsulta(LocalDateTime.now().plusMinutes(1));

        ofertaRepository.saveAndFlush(oferta);

        List<HistoricoPreco> historico =
                historicoPrecoRepository.findByOfertaId(
                        oferta.getId()
                );

        assertEquals(
                1,
                historico.size(),
                "Atualizar somente a data não deve gerar novo histórico."
        );
    }

    @Test
    void deveRegistrarAlteracaoDeDesconto() {

        Oferta oferta = criarOfertaDeTeste();

        oferta.setPercentualDesconto(new BigDecimal("40"));
        oferta.setDataConsulta(LocalDateTime.now());

        ofertaRepository.saveAndFlush(oferta);

        List<HistoricoPreco> historico =
                historicoPrecoRepository.findByOfertaId(
                        oferta.getId()
                );

        assertEquals(2, historico.size());

        assertTrue(
                historico.stream().anyMatch(registro ->
                        registro.getPercentualDesconto().compareTo(
                                new BigDecimal("40")
                        ) == 0
                )
        );
    }

    @Test
    void deveRejeitarMoedaDiferenteDeBRL() {

        Oferta oferta = criarOfertaDeTeste();

        oferta.setMoeda("USD");
        oferta.setDataConsulta(LocalDateTime.now());

        JpaSystemException excecao = assertThrows(
                JpaSystemException.class,
                () -> ofertaRepository.saveAndFlush(oferta),
                "O banco deve rejeitar ofertas em moedas diferentes de BRL."
        );

        assertTrue(
                excecao.getMostSpecificCause().getMessage().contains(
                        "Somente ofertas em BRL sao permitidas."
                ),
                "A exceção deve ser gerada pela trigger validar_oferta."
        );
    }
}
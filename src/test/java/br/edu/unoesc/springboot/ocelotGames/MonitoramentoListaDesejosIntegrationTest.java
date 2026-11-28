
package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioCadastroDTO;
import br.edu.unoesc.springboot.ocelotGames.model.HistoricoPreco;
import br.edu.unoesc.springboot.ocelotGames.model.ItemListaDesejos;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.HistoricoPrecoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;
import br.edu.unoesc.springboot.ocelotGames.service.MonitoramentoService;
import br.edu.unoesc.springboot.ocelotGames.service.UsuarioService;

@SpringBootTest
@Transactional
class MonitoramentoListaDesejosIntegrationTest {

    @Autowired
    private MonitoramentoService monitoramentoService;

    @Autowired
    private IsThereAnyDealProvider isThereAnyDealProvider;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JogoRepository jogoRepository;

    @Autowired
    private ItemListaDesejosRepository itemListaDesejosRepository;

    @Autowired
    private OfertaRepository ofertaRepository;

    @Autowired
    private HistoricoPrecoRepository historicoPrecoRepository;

    private Usuario criarUsuario(String nome) {

        String nomeUnico = nome.replace(" ", "_")
                + "_"
                + UUID.randomUUID()
                        .toString()
                        .replace("-", "");

        UsuarioCadastroDTO dados = new UsuarioCadastroDTO(
                nomeUnico,
                "senha-teste-123"
        );

        usuarioService.cadastrar(dados);

        return usuarioRepository
                .findByNomeIgnoreCase(nomeUnico)
                .orElseThrow();
    }

    private Jogo criarJogoReal() {

        List<JogoPesquisaITADDTO> resultados =
                isThereAnyDealProvider.pesquisarJogoPorNome(
                        "The Witcher 3"
                );

        assertNotNull(resultados);
        assertFalse(resultados.isEmpty());

        JogoPesquisaITADDTO jogoITAD = resultados.stream()
                .filter(jogo -> "The Witcher 3: Wild Hunt"
                        .equalsIgnoreCase(jogo.getTitle()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "The Witcher 3 não foi encontrado na ITAD."
                ));

        Jogo jogo = new Jogo();

        jogo.setIdentificadorIGDB(
                -Math.abs(UUID.randomUUID()
                        .getMostSignificantBits() % 1000000000L) - 1
        );

        jogo.setNome(jogoITAD.getTitle());
        jogo.setIdentificadorITAD(jogoITAD.getId());

        return jogoRepository.saveAndFlush(jogo);
    }

    private void adicionarListaDesejos(
            Usuario usuario,
            Jogo jogo) {

        ItemListaDesejos item = new ItemListaDesejos();

        item.setUsuario(usuario);
        item.setJogo(jogo);
        item.setDataAdicao(LocalDateTime.now());

        itemListaDesejosRepository.saveAndFlush(item);
    }

    @Test
    void deveMonitorarJogoAdicionadoNaListaDesejos() {

        Usuario usuario = criarUsuario("Usuario Teste");
        Jogo jogo = criarJogoReal();

        adicionarListaDesejos(usuario, jogo);

        List<Jogo> jogosMonitorados =
                itemListaDesejosRepository.buscarJogosMonitorados();

        assertTrue(
                jogosMonitorados.stream().anyMatch(
                        j -> j.getId().equals(jogo.getId())
                ),
                "O jogo deveria aparecer na lista de monitoramento."
        );

        monitoramentoService.monitorarOfertas();

        List<Oferta> ofertas =
                ofertaRepository.findByJogoId(jogo.getId());

        assertFalse(
                ofertas.isEmpty(),
                "O jogo deveria possuir ofertas cadastradas."
        );

        for (Oferta oferta : ofertas) {

            assertEquals("BRL", oferta.getMoeda());
            assertTrue(oferta.getDisponivel());

            List<HistoricoPreco> historicos =
                    historicoPrecoRepository.findByOfertaId(
                            oferta.getId()
                    );

            assertFalse(
                    historicos.isEmpty(),
                    "A oferta deveria possuir histórico de preços."
            );

            System.out.println("---------------------------");
            System.out.println("Jogo: " + jogo.getNome());
            System.out.println("Loja: " + oferta.getLoja().getNome());
            System.out.println("Preço: " + oferta.getPrecoAtual());
            System.out.println("Históricos: " + historicos.size());
        }

        System.out.println(
                "Total de ofertas: " + ofertas.size()
        );
    }

    @Test
    void naoDeveMonitorarMesmoJogoDuasVezes() {

        Usuario usuario1 = criarUsuario("Usuario Um");
        Usuario usuario2 = criarUsuario("Usuario Dois");

        Jogo jogo = criarJogoReal();

        adicionarListaDesejos(usuario1, jogo);
        adicionarListaDesejos(usuario2, jogo);

        List<Jogo> jogosMonitorados =
                itemListaDesejosRepository.buscarJogosMonitorados();

        long ocorrencias = jogosMonitorados.stream()
                .filter(j -> j.getId().equals(jogo.getId()))
                .count();

        assertEquals(
                1,
                ocorrencias,
                "O jogo deve aparecer apenas uma vez no monitoramento."
        );
    }
}

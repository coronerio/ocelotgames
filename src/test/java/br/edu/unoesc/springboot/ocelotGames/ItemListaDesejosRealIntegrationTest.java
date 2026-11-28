package br.edu.unoesc.springboot.ocelotGames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.ItemListaDesejosDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioCadastroDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Usuario;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.UsuarioRepository;
import br.edu.unoesc.springboot.ocelotGames.service.ItemListaDesejosService;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;
import br.edu.unoesc.springboot.ocelotGames.service.UsuarioService;

@SpringBootTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class ItemListaDesejosRealIntegrationTest {

    @Autowired
    private JogoService jogoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ItemListaDesejosService itemListaDesejosService;

    @Autowired
    private JogoRepository jogoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ItemListaDesejosRepository itemListaDesejosRepository;

    @ParameterizedTest(name = "[{index}] {0}")
    @CsvSource(
        nullValues = "NULL",
        value = {
            "Final Fantasy VII Remake Intergrade, NULL, 018d937f-5b12-7380-a77e-8754efb603d0",
            "The Witcher 3: Wild Hunt, 1942, 018d937f-1212-7232-b23f-a046f6fd4a57",
            "Alan Wake II, 185246, 018d937f-7598-73d1-9435-6d3358dd5f98",
            "Dark Souls, 2155, NULL",
            "Dark Souls: Remastered, 81085, 018d937f-03e5-729e-aece-46616a6ea2eb",
            "Cyberpunk 2077: Phantom Liberty, 215769, 018d937f-6ed7-7164-8fc3-5390f976e531",
            "Bloodborne, 7334, NULL"
        }
    )
    void deveExecutarFluxoCompletoComAPIsReais(
            String nomeJogo,
            Long identificadorIGDBEsperado,
            String identificadorITADEsperado) {

        System.out.println("\n========================================");
        System.out.println("TESTANDO: " + nomeJogo);
        System.out.println("========================================");

        System.out.println("\n===== PESQUISA NA IGDB =====");
        System.out.println("Titulo pesquisado: " + nomeJogo);

        List<JogoPesquisaDTO> jogos =
                jogoService.buscarPorNome(nomeJogo);

        assertNotNull(
                jogos,
                "A pesquisa na IGDB retornou null."
        );

        assertFalse(
                jogos.isEmpty(),
                "A IGDB não retornou nenhum jogo."
        );

        System.out.println("Quantidade de resultados: "
                + jogos.size());

        for (JogoPesquisaDTO jogo : jogos) {

            System.out.println(
                    "Titulo IGDB: " + jogo.getNome()
                    + " | ID: " + jogo.getIdentificadorIGDB()
            );
        }

        JogoPesquisaDTO jogoExterno = jogos.stream()
                .filter(jogo -> nomeJogo
                        .equalsIgnoreCase(jogo.getNome()))
                .filter(jogo ->
                        identificadorIGDBEsperado == null
                        || identificadorIGDBEsperado.equals(
                                jogo.getIdentificadorIGDB()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "O jogo esperado não foi encontrado na IGDB: "
                        + nomeJogo));

        Long identificadorIGDB =
                jogoExterno.getIdentificadorIGDB();

        assertNotNull(identificadorIGDB);

        if (identificadorIGDBEsperado != null) {

            assertEquals(
                    identificadorIGDBEsperado,
                    identificadorIGDB
            );
        }

        System.out.println("\nJogo encontrado: "
                + jogoExterno.getNome());

        System.out.println("Identificador IGDB: "
                + identificadorIGDB);

        Optional<Jogo> jogoExistente =
                jogoRepository.findByIdentificadorIGDB(
                        identificadorIGDB);

        Long quantidadeJogosAntes =
                jogoRepository.count();

        if (jogoExistente.isPresent()) {

            System.out.println(
                    "Jogo já cadastrado. Será reutilizado."
            );

        } else {

            System.out.println(
                    "Jogo ainda não cadastrado."
            );
        }

        String nomeUsuario = "teste_" +
                UUID.randomUUID().toString().replace("-", "");

        UsuarioCadastroDTO dados = new UsuarioCadastroDTO(
                nomeUsuario,
                "SenhaTeste123"
        );

        usuarioService.cadastrar(dados);

        Usuario usuario = usuarioRepository
                .findByNomeIgnoreCase(nomeUsuario)
                .orElseThrow();

        assertNotNull(usuario.getId());

        System.out.println("\n===== USUARIO DE TESTE =====");
        System.out.println("Usuario cadastrado: "
                + usuario.getNome());

        System.out.println("ID do usuario: "
                + usuario.getId());

        // JOGOS SEM CORRESPONDENCIA ITAD

        if (identificadorITADEsperado == null) {

            System.out.println(
                    "\n===== VALIDACAO DE JOGO INCOMPATIVEL ====="
            );

            assertTrue(
                    jogoExistente.isEmpty(),
                    "Jogo incompatível já cadastrado no banco: "
                            + nomeJogo
            );

            IllegalStateException excecao = assertThrows(
                    IllegalStateException.class,
                    () -> itemListaDesejosService.adicionarJogo(
                            usuario.getId(),
                            identificadorIGDB)
            );

            assertEquals(
                    "Não foi possível validar uma correspondência "
                    + "ITAD para o jogo: "
                    + jogoExterno.getNome(),
                    excecao.getMessage()
            );

            assertFalse(
                    jogoRepository
                            .findByIdentificadorIGDB(
                                    identificadorIGDB)
                            .isPresent(),
                    "O jogo incompatível foi cadastrado."
            );

            assertEquals(
                    quantidadeJogosAntes.longValue(),
                    jogoRepository.count()
            );

            assertFalse(
                    itemListaDesejosService.verificarJogoNaLista(
                            usuario.getId(),
                            identificadorIGDB)
            );

            assertTrue(
                    itemListaDesejosService
                            .listarJogos(usuario.getId())
                            .isEmpty()
            );

            System.out.println(
                    "Jogo sem correspondência ITAD rejeitado."
            );

            System.out.println(
                    "Nenhum jogo ou item indevido foi cadastrado."
            );

            System.out.println(
                    "TESTE CONCLUIDO: " + nomeJogo
            );

            return;
        }

        // JOGOS COM CORRESPONDENCIA ITAD

        itemListaDesejosService.adicionarJogo(
                usuario.getId(),
                identificadorIGDB
        );

        itemListaDesejosRepository.flush();

        Jogo jogoSalvo = jogoRepository
                .findByIdentificadorIGDB(identificadorIGDB)
                .orElseThrow();

        assertNotNull(jogoSalvo.getId());

        assertEquals(
                identificadorIGDB,
                jogoSalvo.getIdentificadorIGDB()
        );

        assertEquals(
                jogoExterno.getNome(),
                jogoSalvo.getNome()
        );

        assertNotNull(
                jogoSalvo.getIdentificadorITAD()
        );

        assertFalse(
                jogoSalvo.getIdentificadorITAD().isBlank()
        );

        // VERIFICAR CADASTRO OU REAPROVEITAMENTO

        if (jogoExistente.isPresent()) {

            assertEquals(
                    jogoExistente.get().getId(),
                    jogoSalvo.getId(),
                    "O jogo existente não foi reaproveitado."
            );

            assertEquals(
                    quantidadeJogosAntes.longValue(),
                    jogoRepository.count(),
                    "Um jogo duplicado foi cadastrado."
            );

        } else {

            assertEquals(
                    quantidadeJogosAntes + 1L,
                    jogoRepository.count(),
                    "O novo jogo não foi cadastrado corretamente."
            );
        }

        System.out.println("ID interno do jogo: "
                + jogoSalvo.getId());

        System.out.println(
                "\n===== VALIDACAO DA ASSOCIACAO ====="
        );

        System.out.println("Identificador ITAD esperado: "
                + identificadorITADEsperado);

        System.out.println("Identificador ITAD encontrado: "
                + jogoSalvo.getIdentificadorITAD());

        assertEquals(
                identificadorITADEsperado,
                jogoSalvo.getIdentificadorITAD(),
                "Identificador ITAD diferente do esperado para: "
                        + nomeJogo
        );

        System.out.println(
                "Associacao com a ITAD confirmada."
        );

        // VERIFICAR LISTA DE DESEJOS

        assertTrue(
                itemListaDesejosService.verificarJogoNaLista(
                        usuario.getId(),
                        identificadorIGDB)
        );

        List<ItemListaDesejosDTO> lista =
                itemListaDesejosService.listarJogos(
                        usuario.getId());

        assertEquals(1, lista.size());

        ItemListaDesejosDTO item = lista.get(0);

        assertNotNull(item.getId());

        assertEquals(
                identificadorIGDB,
                item.getIdentificadorIGDB()
        );

        assertEquals(
                identificadorITADEsperado,
                item.getIdentificadorITAD()
        );

        assertEquals(
                jogoSalvo.getId(),
                item.getJogoId()
        );

        assertEquals(
                jogoSalvo.getNome(),
                item.getNome()
        );

        assertEquals(
                jogoSalvo.getImagemURL(),
                item.getImagemUrl()
        );

        assertNotNull(item.getDataAdicao());

        System.out.println("Jogo adicionado à lista: "
                + item.getNome());

        System.out.println("Imagem: "
                + item.getImagemUrl());

        System.out.println("Data de adição: "
                + item.getDataAdicao());

        // REMOVER JOGO DA LISTA

        itemListaDesejosService.removerJogo(
                usuario.getId(),
                identificadorIGDB
        );

        itemListaDesejosRepository.flush();

        assertFalse(
                itemListaDesejosService.verificarJogoNaLista(
                        usuario.getId(),
                        identificadorIGDB)
        );

        assertTrue(
                itemListaDesejosService
                        .listarJogos(usuario.getId())
                        .isEmpty()
        );

        assertTrue(
                jogoRepository
                        .findById(jogoSalvo.getId())
                        .isPresent()
        );

        System.out.println("\n========================================");
        System.out.println("TESTE CONCLUIDO: " + nomeJogo);
        System.out.println("Fluxo completo executado com sucesso.");
        System.out.println("========================================");
    }
}
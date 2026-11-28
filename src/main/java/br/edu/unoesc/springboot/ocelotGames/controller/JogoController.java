
package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.service.JogoService;

/**
 * Expõe consultas de jogos e detalhes do catálogo IGDB.
 */
@RestController
@RequestMapping("/jogos")
public class JogoController {

    private final JogoService jogoService;

    public JogoController(JogoService jogoService) {
        this.jogoService = jogoService;
    }

    /**
     * Consulta um registro pelo identificador informado.
     *
     * @param id identificador do registro
     * @return resposta HTTP da operação
     */
    @GetMapping("/{id}")
    public ResponseEntity<JogoPesquisaDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                jogoService.buscarPorId(id)
        );
    }

    /**
     * Pesquisa registros pelo nome informado.
     *
     * @param nome nome utilizado na consulta
     * @return resposta HTTP da operação
     */
    @GetMapping
    public ResponseEntity<List<JogoPesquisaDTO>> buscarPorNome(
            @RequestParam String nome) {

        return ResponseEntity.ok(
                jogoService.buscarPorNome(nome)
        );
    }

    /**
     * Consulta os detalhes de um jogo no catálogo IGDB.
     *
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resposta HTTP da operação
     */
    @GetMapping("/igdb/{identificadorIGDB}")
    public ResponseEntity<JogoPesquisaDTO> buscarDetalhesIGDB(
            @PathVariable Long identificadorIGDB) {

        return ResponseEntity.ok(
                jogoService.buscarDetalhesIGDB(
                        identificadorIGDB
                )
        );
    }
}

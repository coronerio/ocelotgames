package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.service.PesquisaJogoService;

/**
 * Expõe a pesquisa de jogos e a validação de correspondências entre catálogos.
 */
@RestController
@RequestMapping("/pesquisa")
public class PesquisaJogoController {

    private final PesquisaJogoService pesquisaJogoService;

    public PesquisaJogoController(PesquisaJogoService pesquisaJogoService) {
        this.pesquisaJogoService = pesquisaJogoService;
    }

    /**
     * Pesquisa jogos pelo nome informado.
     *
     * @param nome nome utilizado na consulta
     * @return resposta HTTP da operação
     */
    @GetMapping("/jogos")
    public ResponseEntity<List<JogoPesquisaDTO>> pesquisarJogos(@RequestParam("nome") String nome) {
        return ResponseEntity.ok(pesquisaJogoService.pesquisarJogos(nome));
    }

    /**
     * Valida a correspondência dos jogos informados.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return resposta HTTP da operação
     */
    @GetMapping("/validar")
    public ResponseEntity<List<JogoResultadoPesquisaDTO>> validarJogos(
            @RequestParam("identificadoresIGDB") List<Long> identificadoresIGDB) {
        try {
            return ResponseEntity.ok(pesquisaJogoService.validarJogos(identificadoresIGDB));
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Executa a etapa rápida de validação dos jogos.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return resposta HTTP da operação
     */
    @GetMapping("/validar-rapido")
    public ResponseEntity<List<JogoResultadoPesquisaDTO>> validarJogosRapido(
            @RequestParam("identificadoresIGDB") List<Long> identificadoresIGDB) {
        try {
            return ResponseEntity.ok(pesquisaJogoService.validarJogosRapido(identificadoresIGDB));
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Executa a etapa complementar de validação dos jogos.
     *
     * @param identificadoresIGDB identificadores dos jogos na IGDB
     * @return resposta HTTP da operação
     */
    @GetMapping("/validar-complementar")
    public ResponseEntity<List<JogoResultadoPesquisaDTO>> validarJogosComplementar(
            @RequestParam("identificadoresIGDB") List<Long> identificadoresIGDB) {
        try {
            return ResponseEntity.ok(pesquisaJogoService.validarJogosComplementar(identificadoresIGDB));
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.badRequest().build();
        }
    }
}

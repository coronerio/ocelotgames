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

@RestController
@RequestMapping("/pesquisa")
public class PesquisaJogoController {

    private final PesquisaJogoService pesquisaJogoService;

    public PesquisaJogoController(PesquisaJogoService pesquisaJogoService) {
        this.pesquisaJogoService = pesquisaJogoService;
    }

    @GetMapping("/jogos")
    public ResponseEntity<List<JogoPesquisaDTO>> pesquisarJogos(@RequestParam("nome") String nome) {
        return ResponseEntity.ok(pesquisaJogoService.pesquisarJogos(nome));
    }

    @GetMapping("/validar")
    public ResponseEntity<List<JogoResultadoPesquisaDTO>> validarJogos(
            @RequestParam("identificadoresIGDB") List<Long> identificadoresIGDB) {
        try {
            return ResponseEntity.ok(pesquisaJogoService.validarJogos(identificadoresIGDB));
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/validar-rapido")
    public ResponseEntity<List<JogoResultadoPesquisaDTO>> validarJogosRapido(
            @RequestParam("identificadoresIGDB") List<Long> identificadoresIGDB) {
        try {
            return ResponseEntity.ok(pesquisaJogoService.validarJogosRapido(identificadoresIGDB));
        } catch (IllegalArgumentException erro) {
            return ResponseEntity.badRequest().build();
        }
    }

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

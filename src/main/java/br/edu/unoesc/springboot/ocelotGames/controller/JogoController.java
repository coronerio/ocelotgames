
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

@RestController
@RequestMapping("/jogos")
public class JogoController {

    private final JogoService jogoService;

    public JogoController(JogoService jogoService) {
        this.jogoService = jogoService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<JogoPesquisaDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                jogoService.buscarPorId(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<JogoPesquisaDTO>> buscarPorNome(
            @RequestParam String nome) {

        return ResponseEntity.ok(
                jogoService.buscarPorNome(nome)
        );
    }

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

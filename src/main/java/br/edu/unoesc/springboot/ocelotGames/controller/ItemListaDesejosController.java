package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.ItemListaDesejosDTO;
import br.edu.unoesc.springboot.ocelotGames.service.ItemListaDesejosService;

/**
 * Disponibiliza operações sobre a lista de desejos do usuário.
 */
@RestController
@RequestMapping("/usuarios/{usuarioId}/lista-desejos")
public class ItemListaDesejosController {

    private final ItemListaDesejosService itemListaDesejosService;

    public ItemListaDesejosController(
            ItemListaDesejosService itemListaDesejosService) {

        this.itemListaDesejosService = itemListaDesejosService;
    }

    /**
     * Adiciona um jogo à lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resposta HTTP da operação
     */
    @PostMapping("/{identificadorIGDB}")
    public ResponseEntity<Void> adicionarJogo(
            @PathVariable Long usuarioId,
            @PathVariable Long identificadorIGDB) {

        itemListaDesejosService.adicionarJogo(
                usuarioId, identificadorIGDB);

        return ResponseEntity.noContent().build();
    }

    /**
     * Remove um jogo da lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resposta HTTP da operação
     */
    @DeleteMapping("/{identificadorIGDB}")
    public ResponseEntity<Void> removerJogo(
            @PathVariable Long usuarioId,
            @PathVariable Long identificadorIGDB) {

        itemListaDesejosService.removerJogo(
                usuarioId, identificadorIGDB);

        return ResponseEntity.noContent().build();
    }

    /**
     * Consulta os jogos da lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @return resposta HTTP da operação
     */
    @GetMapping
    public ResponseEntity<List<ItemListaDesejosDTO>> listarJogos(
            @PathVariable Long usuarioId) {

        return ResponseEntity.ok(
                itemListaDesejosService.listarJogos(usuarioId));
    }

    /**
     * Verifica se o jogo está na lista de desejos do usuário.
     *
     * @param usuarioId identificador interno do usuário
     * @param identificadorIGDB identificador do jogo na IGDB
     * @return resposta HTTP da operação
     */
    @GetMapping("/{identificadorIGDB}/existe")
    public ResponseEntity<Boolean> verificarJogoNaLista(
            @PathVariable Long usuarioId,
            @PathVariable Long identificadorIGDB) {

        return ResponseEntity.ok(
                itemListaDesejosService.verificarJogoNaLista(
                        usuarioId, identificadorIGDB));
    }
}
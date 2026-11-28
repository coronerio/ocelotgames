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

@RestController
@RequestMapping("/usuarios/{usuarioId}/lista-desejos")
public class ItemListaDesejosController {

    private final ItemListaDesejosService itemListaDesejosService;

    public ItemListaDesejosController(
            ItemListaDesejosService itemListaDesejosService) {

        this.itemListaDesejosService = itemListaDesejosService;
    }

    @PostMapping("/{identificadorIGDB}")
    public ResponseEntity<Void> adicionarJogo(
            @PathVariable Long usuarioId,
            @PathVariable Long identificadorIGDB) {

        itemListaDesejosService.adicionarJogo(
                usuarioId, identificadorIGDB);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{identificadorIGDB}")
    public ResponseEntity<Void> removerJogo(
            @PathVariable Long usuarioId,
            @PathVariable Long identificadorIGDB) {

        itemListaDesejosService.removerJogo(
                usuarioId, identificadorIGDB);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ItemListaDesejosDTO>> listarJogos(
            @PathVariable Long usuarioId) {

        return ResponseEntity.ok(
                itemListaDesejosService.listarJogos(usuarioId));
    }

    @GetMapping("/{identificadorIGDB}/existe")
    public ResponseEntity<Boolean> verificarJogoNaLista(
            @PathVariable Long usuarioId,
            @PathVariable Long identificadorIGDB) {

        return ResponseEntity.ok(
                itemListaDesejosService.verificarJogoNaLista(
                        usuarioId, identificadorIGDB));
    }
}
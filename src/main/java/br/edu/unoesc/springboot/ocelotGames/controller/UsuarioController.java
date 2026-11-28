
package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioAtualizacaoDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioCadastroDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioDTO;
import br.edu.unoesc.springboot.ocelotGames.service.UsuarioService;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> cadastrarUsuario(
            @RequestBody UsuarioCadastroDTO dados) {

        UsuarioDTO usuario = usuarioService.cadastrar(dados);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> buscarUsuario(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                usuarioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> alterarUsuario(
            @PathVariable Long id,
            @RequestBody UsuarioAtualizacaoDTO dados) {

        return ResponseEntity.ok(
                usuarioService.alterarUsuario(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirUsuario(
            @PathVariable Long id) {

        usuarioService.desativarUsuario(id);

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> tratarErroValidacao(
            IllegalArgumentException erro) {

        String mensagem = erro.getMessage();

        HttpStatus status = "Nome de usuário já cadastrado."
                .equals(mensagem)
                ? HttpStatus.CONFLICT
                : HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status)
                .body(Map.of("mensagem", mensagem));
    }
}

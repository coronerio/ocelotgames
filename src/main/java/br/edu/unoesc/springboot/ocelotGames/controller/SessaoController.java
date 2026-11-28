
package br.edu.unoesc.springboot.ocelotGames.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioDTO;
import br.edu.unoesc.springboot.ocelotGames.service.UsuarioService;

@RestController
public class SessaoController {

    private final UsuarioService usuarioService;

    public SessaoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/sessao")
    public ResponseEntity<?> consultarSessao(Principal principal) {

        if (principal == null) {
            return ResponseEntity.ok(
                    Map.of("autenticado", false)
            );
        }

        UsuarioDTO usuario = usuarioService.buscarPorNome(
                principal.getName()
        );

        return ResponseEntity.ok(
                Map.of(
                    "autenticado", true,
                    "usuario", usuario
                )
        );
    }
}

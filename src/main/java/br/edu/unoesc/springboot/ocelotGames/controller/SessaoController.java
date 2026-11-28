
package br.edu.unoesc.springboot.ocelotGames.controller;

import java.security.Principal;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.UsuarioDTO;
import br.edu.unoesc.springboot.ocelotGames.service.UsuarioService;

/**
 * Disponibiliza informações sobre a sessão do usuário.
 */
@RestController
public class SessaoController {

    private final UsuarioService usuarioService;

    public SessaoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Consulta as informações da sessão atual.
     *
     * @param principal identidade autenticada na sessão
     * @return resposta HTTP da operação
     */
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

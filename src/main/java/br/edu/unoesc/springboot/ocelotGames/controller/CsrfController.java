package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.Map;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Disponibiliza o token CSRF para as requisições do frontend.
 */
@RestController
public class CsrfController {

    /**
     * Retorna os dados do token CSRF da requisição.
     *
     * @param token token CSRF da requisição
     * @return resultado da operação
     */
    @GetMapping("/csrf")
    public Map<String, String> consultarCsrf(CsrfToken token) {
        return Map.of(
                "headerName", token.getHeaderName(),
                "token", token.getToken()
        );
    }
}

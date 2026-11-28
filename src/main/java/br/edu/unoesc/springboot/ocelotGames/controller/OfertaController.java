
package br.edu.unoesc.springboot.ocelotGames.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.springboot.ocelotGames.dto.HistoricoPrecoDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaVitrineDTO;
import br.edu.unoesc.springboot.ocelotGames.service.HistoricoPrecoService;
import br.edu.unoesc.springboot.ocelotGames.service.OfertaService;

@RestController
@RequestMapping("/ofertas")
public class OfertaController {

    private final OfertaService ofertaService;
    private final HistoricoPrecoService historicoPrecoService;

    public OfertaController(
            OfertaService ofertaService,
            HistoricoPrecoService historicoPrecoService) {

        this.ofertaService = ofertaService;
        this.historicoPrecoService = historicoPrecoService;
    }

    @GetMapping("/melhores")
    public ResponseEntity<List<OfertaDTO>> listarMelhoresOfertas() {

        return ResponseEntity.ok(
                ofertaService.listarMelhoresOfertas()
        );
    }

    @GetMapping("/loja/{lojaId}")
    public ResponseEntity<List<OfertaDTO>> listarOfertasPorLoja(
            @PathVariable Long lojaId) {

        return ResponseEntity.ok(
                ofertaService.listarOfertasPorLoja(lojaId)
        );
    }

    @GetMapping("/jogo/{jogoId}")
    public ResponseEntity<List<OfertaDTO>> buscarOfertasPorJogo(
            @PathVariable Long jogoId) {

        return ResponseEntity.ok(
                ofertaService.listarOfertasPorJogo(jogoId)
        );
    }

    @GetMapping("/{ofertaId}/historico")
    public ResponseEntity<List<HistoricoPrecoDTO>> buscarHistoricoPreco(
            @PathVariable Long ofertaId) {

        return ResponseEntity.ok(
                historicoPrecoService.buscarHistorico(ofertaId)
        );
    }

    @GetMapping("/vitrine/melhores")
    public ResponseEntity<List<OfertaPesquisaITADDTO>>
            listarMelhoresOfertasVitrine() {

        return ResponseEntity.ok(
                ofertaService.listarMelhoresOfertasVitrine()
        );
    }

    @GetMapping("/vitrine/loja/{identificadorLojaITAD}")
    public ResponseEntity<List<OfertaPesquisaITADDTO>>
            listarOfertasVitrinePorLoja(
                    @PathVariable Integer identificadorLojaITAD) {

        return ResponseEntity.ok(
                ofertaService.listarOfertasVitrinePorLoja(
                        identificadorLojaITAD
                )
        );
    }

    @GetMapping("/vitrine/completa/melhores")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarMelhoresOfertasVitrineCompleta() {

        return ResponseEntity.ok(
                ofertaService.listarMelhoresOfertasVitrineCompleta()
        );
    }

    @GetMapping("/vitrine/completa/loja/{identificadorLojaITAD}")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarOfertasVitrineCompletaPorLoja(
                    @PathVariable Integer identificadorLojaITAD) {

        return ResponseEntity.ok(
                ofertaService.listarOfertasVitrineCompletaPorLoja(
                        identificadorLojaITAD
                )
        );
    }

    @GetMapping("/vitrine/jogo/{identificadorITAD}")
    public ResponseEntity<List<OfertaLojaITADDTO>>
            listarOfertasVitrinePorJogo(
                    @PathVariable String identificadorITAD) {

        return ResponseEntity.ok(
                ofertaService.listarOfertasVitrinePorJogo(
                        identificadorITAD
                )
        );
    }

    @GetMapping("/vitrine/categorias/lancamentos")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarLancamentosEmPromocao() {

        return ResponseEntity.ok(
                ofertaService.listarLancamentosEmPromocao()
        );
    }

    @GetMapping("/vitrine/categorias/aclamados")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarJogosAclamados() {

        return ResponseEntity.ok(
                ofertaService.listarJogosAclamados()
        );
    }

    @GetMapping("/vitrine/categorias/classicos")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarClassicosEmPromocao() {

        return ResponseEntity.ok(
                ofertaService.listarClassicosEmPromocao()
        );
    }

    @GetMapping("/vitrine/categorias/em-alta")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarJogosEmAlta() {

        return ResponseEntity.ok(
                ofertaService.listarJogosEmAlta()
        );
    }
}

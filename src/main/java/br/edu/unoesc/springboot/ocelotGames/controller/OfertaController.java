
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

/**
 * Disponibiliza ofertas, vitrines e consultas de histórico.
 */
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

    /**
     * Consulta as ofertas disponíveis ordenadas pela economia absoluta.
     *
     * @return resposta HTTP da operação
     */
    @GetMapping("/melhores")
    public ResponseEntity<List<OfertaDTO>> listarMelhoresOfertas() {

        return ResponseEntity.ok(
                ofertaService.listarMelhoresOfertas()
        );
    }

    /**
     * Consulta as ofertas associadas à loja informada.
     *
     * @param lojaId identificador interno da loja
     * @return resposta HTTP da operação
     */
    @GetMapping("/loja/{lojaId}")
    public ResponseEntity<List<OfertaDTO>> listarOfertasPorLoja(
            @PathVariable Long lojaId) {

        return ResponseEntity.ok(
                ofertaService.listarOfertasPorLoja(lojaId)
        );
    }

    /**
     * Consulta as ofertas do jogo nas lojas.
     *
     * @param jogoId identificador do jogo
     * @return resposta HTTP da operação
     */
    @GetMapping("/jogo/{jogoId}")
    public ResponseEntity<List<OfertaDTO>> buscarOfertasPorJogo(
            @PathVariable Long jogoId) {

        return ResponseEntity.ok(
                ofertaService.listarOfertasPorJogo(jogoId)
        );
    }

    /**
     * Consulta o histórico de preços da oferta.
     *
     * @param ofertaId identificador interno da oferta
     * @return resposta HTTP da operação
     */
    @GetMapping("/{ofertaId}/historico")
    public ResponseEntity<List<HistoricoPrecoDTO>> buscarHistoricoPreco(
            @PathVariable Long ofertaId) {

        return ResponseEntity.ok(
                historicoPrecoService.buscarHistorico(ofertaId)
        );
    }

    /**
     * Consulta as melhores ofertas da vitrine.
     *
     * @return resposta HTTP da operação
     */
    @GetMapping("/vitrine/melhores")
    public ResponseEntity<List<OfertaPesquisaITADDTO>>
            listarMelhoresOfertasVitrine() {

        return ResponseEntity.ok(
                ofertaService.listarMelhoresOfertasVitrine()
        );
    }

    /**
     * Consulta as ofertas da vitrine para uma loja da ITAD.
     *
     * @param identificadorLojaITAD identificador da loja na ITAD
     * @return resposta HTTP da operação
     */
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

    /**
     * Consulta as melhores ofertas com os dados de exibição dos jogos.
     *
     * @return resposta HTTP da operação
     */
    @GetMapping("/vitrine/completa/melhores")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarMelhoresOfertasVitrineCompleta() {

        return ResponseEntity.ok(
                ofertaService.listarMelhoresOfertasVitrineCompleta()
        );
    }

    /**
     * Consulta as ofertas de uma loja com os dados de exibição dos jogos.
     *
     * @param identificadorLojaITAD identificador da loja na ITAD
     * @return resposta HTTP da operação
     */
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

    /**
     * Consulta os preços do jogo nas lojas da ITAD.
     *
     * @param identificadorITAD identificador do jogo na ITAD
     * @return resposta HTTP da operação
     */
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

    /**
     * Consulta a vitrine de lançamentos em promoção.
     *
     * @return resposta HTTP da operação
     */
    @GetMapping("/vitrine/categorias/lancamentos")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarLancamentosEmPromocao() {

        return ResponseEntity.ok(
                ofertaService.listarLancamentosEmPromocao()
        );
    }

    /**
     * Consulta a vitrine de jogos aclamados.
     *
     * @return resposta HTTP da operação
     */
    @GetMapping("/vitrine/categorias/aclamados")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarJogosAclamados() {

        return ResponseEntity.ok(
                ofertaService.listarJogosAclamados()
        );
    }

    /**
     * Consulta a vitrine de clássicos em promoção.
     *
     * @return resposta HTTP da operação
     */
    @GetMapping("/vitrine/categorias/classicos")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarClassicosEmPromocao() {

        return ResponseEntity.ok(
                ofertaService.listarClassicosEmPromocao()
        );
    }

    /**
     * Consulta a vitrine de jogos em alta.
     *
     * @return resposta HTTP da operação
     */
    @GetMapping("/vitrine/categorias/em-alta")
    public ResponseEntity<List<OfertaVitrineDTO>>
            listarJogosEmAlta() {

        return ResponseEntity.ok(
                ofertaService.listarJogosEmAlta()
        );
    }
}

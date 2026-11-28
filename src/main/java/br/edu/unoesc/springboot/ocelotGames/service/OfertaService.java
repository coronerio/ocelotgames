
package br.edu.unoesc.springboot.ocelotGames.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import br.edu.unoesc.springboot.ocelotGames.dto.OfertaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaVitrineDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.JogoRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;

/**
 * Centraliza consultas de ofertas persistidas e ofertas das vitrines.
 */
@Service
public class OfertaService {

    private static final int MAXIMO_CANDIDATOS = 10;

    private final OfertaRepository ofertaRepository;
    private final JogoRepository jogoRepository;
    private final LojaRepository lojaRepository;
    private final IsThereAnyDealProvider isThereAnyDealProvider;
    private final VitrineService vitrineService;

    public OfertaService(
            OfertaRepository ofertaRepository,
            JogoRepository jogoRepository,
            LojaRepository lojaRepository,
            IsThereAnyDealProvider isThereAnyDealProvider,
            VitrineService vitrineService) {

        this.ofertaRepository = ofertaRepository;
        this.jogoRepository = jogoRepository;
        this.lojaRepository = lojaRepository;
        this.isThereAnyDealProvider = isThereAnyDealProvider;
        this.vitrineService = vitrineService;
    }

    private OfertaDTO converterParaDTO(Oferta oferta) {

        return new OfertaDTO(
                oferta.getIdentificadorExterno(),
                oferta.getJogo().getId(),
                oferta.getLoja().getId(),
                oferta.getJogo().getNome(),
                oferta.getLoja().getNome(),
                oferta.getPrecoAtual(),
                oferta.getPrecoOriginal(),
                oferta.getPercentualDesconto(),
                oferta.getMoeda(),
                oferta.getUrlOferta(),
                oferta.getJogo().getImagemURL()
        );
    }

    /**
     * Consulta as ofertas disponíveis ordenadas pela economia absoluta.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaDTO> listarMelhoresOfertas() {

        List<Oferta> ofertas =
                ofertaRepository.listarMelhoresOfertas(
                        PageRequest.of(0, 5)
                );

        List<OfertaDTO> resultado = new ArrayList<>();

        for (Oferta oferta : ofertas) {
            resultado.add(converterParaDTO(oferta));
        }

        return resultado;
    }

    /**
     * Consulta as ofertas associadas à loja informada.
     *
     * @param lojaId identificador interno da loja
     * @return lista de resultados da consulta
     */
    public List<OfertaDTO> listarOfertasPorLoja(Long lojaId) {

        if (!lojaRepository.existsById(lojaId)) {
            throw new RuntimeException("Loja não existe.");
        }

        List<Oferta> ofertas =
                ofertaRepository.findByLojaId(lojaId);

        if (ofertas.isEmpty()) {
            throw new RuntimeException(
                    "Nenhuma oferta encontrada para essa loja."
            );
        }

        List<OfertaDTO> resultado = new ArrayList<>();

        for (Oferta oferta : ofertas) {
            resultado.add(converterParaDTO(oferta));
        }

        return resultado;
    }

    /**
     * Consulta as ofertas associadas ao jogo informado.
     *
     * @param jogoId identificador do jogo
     * @return lista de resultados da consulta
     */
    public List<OfertaDTO> listarOfertasPorJogo(Long jogoId) {

        if (!jogoRepository.existsById(jogoId)) {
            throw new RuntimeException("Jogo não encontrado.");
        }

        List<Oferta> ofertas =
                ofertaRepository.findByJogoId(jogoId);

        if (ofertas.isEmpty()) {
            throw new RuntimeException(
                    "Nenhuma oferta encontrada para esse jogo."
            );
        }

        List<OfertaDTO> resultado = new ArrayList<>();

        for (Oferta oferta : ofertas) {
            resultado.add(converterParaDTO(oferta));
        }

        return resultado;
    }

    /**
     * Consulta as melhores ofertas da vitrine.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaPesquisaITADDTO> listarMelhoresOfertasVitrine() {

        return isThereAnyDealProvider.buscarMelhoresOfertas();
    }

    /**
     * Consulta as ofertas da vitrine para uma loja da ITAD.
     *
     * @param identificadorLojaITAD identificador da loja na ITAD
     * @return lista de resultados da consulta
     */
    public List<OfertaPesquisaITADDTO> listarOfertasVitrinePorLoja(
            Integer identificadorLojaITAD) {

        return isThereAnyDealProvider.buscarOfertasPorLoja(
                identificadorLojaITAD
        );
    }

    /**
     * Consulta as melhores ofertas com os dados de exibição dos jogos.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarMelhoresOfertasVitrineCompleta() {

        return vitrineService.listarMelhores();
    }

    /**
     * Consulta as ofertas de uma loja com os dados de exibição dos jogos.
     *
     * @param identificadorLojaITAD identificador da loja na ITAD
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarOfertasVitrineCompletaPorLoja(
            Integer identificadorLojaITAD) {

        List<OfertaPesquisaITADDTO> candidatos =
                isThereAnyDealProvider.buscarOfertasPorLoja(
                        identificadorLojaITAD,
                        MAXIMO_CANDIDATOS
                );

        return vitrineService.selecionarOfertasValidas(
                candidatos
        );
    }

    /**
     * Consulta os preços do jogo nas lojas da ITAD.
     *
     * @param identificadorITAD identificador do jogo na ITAD
     * @return lista de resultados da consulta
     */
    public List<OfertaLojaITADDTO> listarOfertasVitrinePorJogo(
            String identificadorITAD) {

        return isThereAnyDealProvider.buscarOfertasPorJogo(
                identificadorITAD
        );
    }

    /**
     * Consulta a vitrine de lançamentos em promoção.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarLancamentosEmPromocao() {

        return vitrineService.listarLancamentos();
    }

    /**
     * Consulta a vitrine de jogos aclamados.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarJogosAclamados() {

        return vitrineService.listarAclamados();
    }

    /**
     * Consulta a vitrine de clássicos em promoção.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarClassicosEmPromocao() {

        return vitrineService.listarClassicos();
    }

    /**
     * Consulta a vitrine de jogos em alta.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarJogosEmAlta() {

        return vitrineService.listarEmAlta();
    }
}
	
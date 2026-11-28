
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

    public List<OfertaPesquisaITADDTO> listarMelhoresOfertasVitrine() {

        return isThereAnyDealProvider.buscarMelhoresOfertas();
    }

    public List<OfertaPesquisaITADDTO> listarOfertasVitrinePorLoja(
            Integer identificadorLojaITAD) {

        return isThereAnyDealProvider.buscarOfertasPorLoja(
                identificadorLojaITAD
        );
    }

    public List<OfertaVitrineDTO> listarMelhoresOfertasVitrineCompleta() {

        return vitrineService.listarMelhores();
    }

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

    public List<OfertaLojaITADDTO> listarOfertasVitrinePorJogo(
            String identificadorITAD) {

        return isThereAnyDealProvider.buscarOfertasPorJogo(
                identificadorITAD
        );
    }

    public List<OfertaVitrineDTO> listarLancamentosEmPromocao() {

        return vitrineService.listarLancamentos();
    }

    public List<OfertaVitrineDTO> listarJogosAclamados() {

        return vitrineService.listarAclamados();
    }

    public List<OfertaVitrineDTO> listarClassicosEmPromocao() {

        return vitrineService.listarClassicos();
    }

    public List<OfertaVitrineDTO> listarJogosEmAlta() {

        return vitrineService.listarEmAlta();
    }
}
	
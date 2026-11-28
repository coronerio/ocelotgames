package br.edu.unoesc.springboot.ocelotGames.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.model.Jogo;
import br.edu.unoesc.springboot.ocelotGames.model.Loja;
import br.edu.unoesc.springboot.ocelotGames.model.Oferta;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;
import br.edu.unoesc.springboot.ocelotGames.repository.ItemListaDesejosRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.LojaRepository;
import br.edu.unoesc.springboot.ocelotGames.repository.OfertaRepository;

/**
 * Atualiza as ofertas dos jogos presentes nas listas de desejos.
 */
@Service
public class MonitoramentoService {

    private final ItemListaDesejosRepository itemListaDesejosRepository;
    private final IsThereAnyDealProvider isThereAnyDealProvider;
    private final OfertaRepository ofertaRepository;
    private final LojaRepository lojaRepository;

    public MonitoramentoService(
            ItemListaDesejosRepository itemListaDesejosRepository,
            IsThereAnyDealProvider isThereAnyDealProvider,
            OfertaRepository ofertaRepository,
            LojaRepository lojaRepository) {

        this.itemListaDesejosRepository = itemListaDesejosRepository;
        this.isThereAnyDealProvider = isThereAnyDealProvider;
        this.ofertaRepository = ofertaRepository;
        this.lojaRepository = lojaRepository;
    }

    /**
     * Consulta os jogos distintos presentes nas listas de desejos.
     *
     * @return lista de resultados da consulta
     */
    public List<Jogo> buscarJogosMonitorados() {
        return itemListaDesejosRepository.buscarJogosMonitorados();
    }

    private List<OfertaLojaITADDTO> selecionarMenoresPrecosPorLoja(
            List<OfertaLojaITADDTO> ofertasAtuais) {

        Map<String, OfertaLojaITADDTO> melhoresOfertas =
                new LinkedHashMap<>();

        for (OfertaLojaITADDTO oferta : ofertasAtuais) {

            String identificadorLoja =
                    oferta.getShop().get("id").toString();

            BigDecimal precoAtual = new BigDecimal(
                    oferta.getPrice().get("amount").toString()
            );

            OfertaLojaITADDTO ofertaExistente =
                    melhoresOfertas.get(identificadorLoja);

            if (ofertaExistente == null) {

                melhoresOfertas.put(
                        identificadorLoja,
                        oferta
                );

            } else {

                BigDecimal precoExistente = new BigDecimal(
                        ofertaExistente.getPrice()
                                .get("amount").toString()
                );

                if (precoAtual.compareTo(precoExistente) < 0) {

                    melhoresOfertas.put(
                            identificadorLoja,
                            oferta
                    );
                }
            }
        }

        return List.copyOf(melhoresOfertas.values());
    }

    /**
     * Atualiza os preços e a disponibilidade das ofertas dos jogos monitorados.
     *
     * @param jogosMonitorados jogos que devem ter os preços atualizados
     */
    @Transactional
    public void atualizarPrecos(List<Jogo> jogosMonitorados) {

        for (Jogo jogo : jogosMonitorados) {

            if (jogo.getIdentificadorITAD() == null
                    || jogo.getIdentificadorITAD().isBlank()) {
                continue;
            }

            List<OfertaLojaITADDTO> ofertasAtuais =
                    isThereAnyDealProvider.buscarOfertasPorJogo(
                            jogo.getIdentificadorITAD()
                    );

            if (ofertasAtuais == null) {
                throw new IllegalStateException(
                        "Consulta de ofertas retornou null para: "
                                + jogo.getNome()
                );
            }

            ofertasAtuais =
                    selecionarMenoresPrecosPorLoja(ofertasAtuais);

            Set<Long> lojasComOfertasAtuais = new HashSet<>();

            LocalDateTime dataConsulta = LocalDateTime.now();

            for (OfertaLojaITADDTO ofertaITAD : ofertasAtuais) {

                String identificadorExterno =
                        ofertaITAD.getShop()
                                .get("id")
                                .toString();

                Loja loja = lojaRepository
                        .findByIdentificadorExterno(identificadorExterno)
                        .orElseThrow(() -> new RuntimeException(
                                "Loja não encontrada: "
                                        + identificadorExterno
                        ));

                lojasComOfertasAtuais.add(loja.getId());

                Optional<Oferta> ofertaOptional =
                        ofertaRepository.findByJogoIdAndLojaId(
                                jogo.getId(),
                                loja.getId()
                        );

                Oferta oferta;

                if (ofertaOptional.isPresent()) {
                    oferta = ofertaOptional.get();
                } else {
                    oferta = new Oferta();
                    oferta.setJogo(jogo);
                    oferta.setLoja(loja);
                }

                oferta.setIdentificadorExterno(
                        ofertaITAD.getUrl()
                );

                oferta.setPrecoAtual(
                        new BigDecimal(
                                ofertaITAD.getPrice()
                                        .get("amount")
                                        .toString()
                        )
                );

                oferta.setPrecoOriginal(
                        new BigDecimal(
                                ofertaITAD.getRegular()
                                        .get("amount")
                                        .toString()
                        )
                );

                oferta.setPercentualDesconto(
                        BigDecimal.valueOf(
                                ofertaITAD.getCut()
                        )
                );

                oferta.setMoeda(
                        ofertaITAD.getPrice()
                                .get("currency")
                                .toString()
                );

                oferta.setUrlOferta(
                        ofertaITAD.getUrl()
                );

                oferta.setDataConsulta(dataConsulta);

                oferta.setDisponivel(true);

                ofertaRepository.save(oferta);
            }

            List<Oferta> ofertasCadastradas =
                    ofertaRepository.findByJogoId(jogo.getId());

            for (Oferta ofertaCadastrada : ofertasCadastradas) {

                Long lojaId = ofertaCadastrada.getLoja().getId();

                if (!lojasComOfertasAtuais.contains(lojaId)
                        && Boolean.TRUE.equals(
                                ofertaCadastrada.getDisponivel()
                        )) {

                    ofertaCadastrada.setDisponivel(false);
                    ofertaRepository.save(ofertaCadastrada);
                }
            }
        }
    }

    /**
     * Executa o processo de consulta e atualização das ofertas monitoradas.
     */
    @Transactional
    public void monitorarOfertas() {

        List<Jogo> jogos = buscarJogosMonitorados();

        atualizarPrecos(jogos);
    }
}
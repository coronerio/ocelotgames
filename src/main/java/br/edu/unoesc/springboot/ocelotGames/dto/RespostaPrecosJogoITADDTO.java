package br.edu.unoesc.springboot.ocelotGames.dto;

import java.util.List;

/**
 * Representa a resposta de preços de um jogo na ITAD.
 */
public class RespostaPrecosJogoITADDTO {

    private String id;

    private List<OfertaLojaITADDTO> deals;

    public RespostaPrecosJogoITADDTO() {
        super();
    }

    public RespostaPrecosJogoITADDTO(String id, List<OfertaLojaITADDTO> deals) {
        super();
        this.id = id;
        this.deals = deals;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<OfertaLojaITADDTO> getDeals() {
        return deals;
    }

    public void setDeals(List<OfertaLojaITADDTO> deals) {
        this.deals = deals;
    }
}
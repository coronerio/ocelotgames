package br.edu.unoesc.springboot.ocelotGames.dto;

import java.util.Map;

/**
 * Representa uma oferta de uma loja retornada pela ITAD.
 */
public class OfertaLojaITADDTO {

    private Map<String, Object> shop;

    private Map<String, Object> price;

    private Map<String, Object> regular;

    private Integer cut;

    private String url;

    public OfertaLojaITADDTO() {
        super();
    }

    public OfertaLojaITADDTO(Map<String, Object> shop, Map<String, Object> price,
            Map<String, Object> regular, Integer cut, String url) {

        super();

        this.shop = shop;
        this.price = price;
        this.regular = regular;
        this.cut = cut;
        this.url = url;
    }

    public Map<String, Object> getShop() {
        return shop;
    }

    public void setShop(Map<String, Object> shop) {
        this.shop = shop;
    }

    public Map<String, Object> getPrice() {
        return price;
    }

    public void setPrice(Map<String, Object> price) {
        this.price = price;
    }

    public Map<String, Object> getRegular() {
        return regular;
    }

    public void setRegular(Map<String, Object> regular) {
        this.regular = regular;
    }

    public Integer getCut() {
        return cut;
    }

    public void setCut(Integer cut) {
        this.cut = cut;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
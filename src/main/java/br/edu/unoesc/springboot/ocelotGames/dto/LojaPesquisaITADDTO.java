package br.edu.unoesc.springboot.ocelotGames.dto;

/**
 * Representa os dados de uma loja retornados pela ITAD.
 */
public class LojaPesquisaITADDTO {

    private Integer id;
    private String title;
    private Integer deals;
    private Integer games;
    private String update;

    public LojaPesquisaITADDTO() {
        super();
    }

    public LojaPesquisaITADDTO(Integer id, String title, Integer deals, Integer games, String update) {
        super();
        this.id = id;
        this.title = title;
        this.deals = deals;
        this.games = games;
        this.update = update;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getDeals() {
        return deals;
    }

    public void setDeals(Integer deals) {
        this.deals = deals;
    }

    public Integer getGames() {
        return games;
    }

    public void setGames(Integer games) {
        this.games = games;
    }

    public String getUpdate() {
        return update;
    }

    public void setUpdate(String update) {
        this.update = update;
    }
}
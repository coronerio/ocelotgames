package br.edu.unoesc.springboot.ocelotGames.dto;

/**
 * Representa um jogo encontrado na pesquisa da ITAD.
 */
public class JogoPesquisaITADDTO {

    private String id;
    private String slug;
    private String title;
    private String type;

    public JogoPesquisaITADDTO() {
        super();
    }

    public JogoPesquisaITADDTO(
            String id, String slug, String title) {

        super();
        this.id = id;
        this.slug = slug;
        this.title = title;
    }

    public JogoPesquisaITADDTO(
            String id, String slug, String title, String type) {

        super();
        this.id = id;
        this.slug = slug;
        this.title = title;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
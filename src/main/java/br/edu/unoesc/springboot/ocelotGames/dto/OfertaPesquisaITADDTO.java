package br.edu.unoesc.springboot.ocelotGames.dto;

import java.util.Map;

/**
 * Representa uma oferta encontrada na consulta de promoções da ITAD.
 */
public class OfertaPesquisaITADDTO {

	private String id;
	
	private String slug;
	
	private String title;
	
	private String type;
	
	private Map<String, Object> deal;

	public OfertaPesquisaITADDTO() {
		super();
	}

	public OfertaPesquisaITADDTO(String id, String slug, String title, String type, Map<String, Object> deal) {
		super();
		this.id = id;
		this.slug = slug;
		this.title = title;
		this.type = type;
		this.deal = deal;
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

	public Map<String, Object> getDeal() {
		return deal;
	}

	public void setDeal(Map<String, Object> deal) {
		this.deal = deal;
	}	
}

package br.edu.unoesc.springboot.ocelotGames.dto;

import java.util.List;

/**
 * Representa a resposta paginada da consulta de ofertas da ITAD.
 */
public class RespostaOfertasITADDTO {

	private Integer nextOffset;
	
	private Boolean hasMore;
	
	private List<OfertaPesquisaITADDTO> list;

	public RespostaOfertasITADDTO() {
		super();
	}

	public RespostaOfertasITADDTO(Integer nextOffset, Boolean hasMore, List<OfertaPesquisaITADDTO> list) {
		super();
		this.nextOffset = nextOffset;
		this.hasMore = hasMore;
		this.list = list;
	}

	public Integer getNextOffset() {
		return nextOffset;
	}

	public void setNextOffset(Integer nextOffset) {
		this.nextOffset = nextOffset;
	}

	public Boolean getHasMore() {
		return hasMore;
	}

	public void setHasMore(Boolean hasMore) {
		this.hasMore = hasMore;
	}

	public List<OfertaPesquisaITADDTO> getList() {
		return list;
	}

	public void setList(List<OfertaPesquisaITADDTO> list) {
		this.list = list;
	}
	
}

package br.edu.unoesc.springboot.ocelotGames.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;

import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.JogoResultadoPesquisaDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaLojaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaPesquisaITADDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.OfertaVitrineDTO;
import br.edu.unoesc.springboot.ocelotGames.dto.RespostaPrecosJogoITADDTO;
import br.edu.unoesc.springboot.ocelotGames.provider.IGDBProvider;
import br.edu.unoesc.springboot.ocelotGames.provider.IsThereAnyDealProvider;

@Service

/**
 * Seleciona e mantém as ofertas exibidas nas cinco vitrines do sistema.
 */
public class VitrineService {

    private static final int MAXIMO_CANDIDATOS = 100;

    private static final int MAXIMO_CANDIDATOS_MELHORES = 40;

    private static final int MAXIMO_OFERTAS = 5;

    private final IGDBProvider igdbProvider;

    private final IsThereAnyDealProvider isThereAnyDealProvider;

    private final JogoService jogoService;

    private final Map<Long, String> cacheIdentificadoresITAD =

            new ConcurrentHashMap<>();

    private final Map<String, LocalDate> cacheDatasLancamentoITAD =

            new ConcurrentHashMap<>();

    private volatile Map<String, List<OfertaVitrineDTO>> cacheVitrines =

            criarCacheVazio();

    public VitrineService(IGDBProvider igdbProvider,

            IsThereAnyDealProvider isThereAnyDealProvider,

            JogoService jogoService) {

        this.igdbProvider = igdbProvider;

        this.isThereAnyDealProvider = isThereAnyDealProvider;

        this.jogoService = jogoService;

    }

    /**
     * Atualiza as ofertas das cinco vitrines do sistema.
     */
    public synchronized void atualizarVitrines() {

        atualizarMelhoresOfertas();

        atualizarCategoria("lancamentos",

                () -> igdbProvider.buscarLancamentosRecentes(MAXIMO_CANDIDATOS));

        atualizarCategoria("aclamados",

                () -> igdbProvider.buscarJogosAclamados(MAXIMO_CANDIDATOS));

        atualizarCategoria("classicos",

                () -> igdbProvider.buscarJogosClassicos(MAXIMO_CANDIDATOS));

        atualizarCategoria("em-alta", this::buscarJogosPopulares);

    }

    private void atualizarMelhoresOfertas() {

        try {

            List<OfertaPesquisaITADDTO> candidatos =

                    isThereAnyDealProvider.buscarMelhoresOfertas(

                            MAXIMO_CANDIDATOS_MELHORES);

            List<OfertaVitrineDTO> ofertas = selecionarOfertasValidas(candidatos);

            publicarCache("melhores", ofertas);

            System.out.println("Vitrine melhores atualizada: "

                    + ofertas.size() + " ofertas.");

        } catch (Exception erro) {

            System.err.println("Erro ao atualizar vitrine melhores: "

                    + erro.getMessage());

        }

    }

    private void atualizarCategoria(String categoria,

            Supplier<List<JogoPesquisaDTO>> busca) {

        try {

            List<JogoPesquisaDTO> jogos = busca.get();

            List<OfertaVitrineDTO> ofertas = buscarOfertasCategoria(jogos);

            publicarCache(categoria, ofertas);

            System.out.println("Vitrine " + categoria + " atualizada: "

                    + ofertas.size() + " ofertas.");

        } catch (Exception erro) {

            System.err.println("Erro ao atualizar vitrine " + categoria

                    + ": " + erro.getMessage());

        }

    }

    private void publicarCache(String categoria, List<OfertaVitrineDTO> ofertas) {

        Map<String, List<OfertaVitrineDTO>> novoCache =

                new HashMap<>(cacheVitrines);

        novoCache.put(categoria, List.copyOf(ofertas));

        cacheVitrines = Map.copyOf(novoCache);

    }

    private List<JogoPesquisaDTO> buscarJogosPopulares() {

        Set<Long> identificadores = igdbProvider.buscarJogosEmAlta();

        if (identificadores == null || identificadores.isEmpty()) {

            return List.of();

        }

        List<Long> candidatos = identificadores.stream()

                .filter(id -> id != null && id > 0)

                .limit(MAXIMO_CANDIDATOS)

                .toList();

        if (candidatos.isEmpty()) {

            return List.of();

        }

        List<JogoPesquisaDTO> jogos =

                igdbProvider.buscarJogosPorIdentificadores(candidatos);

        return jogos == null ? List.of() : jogos;

    }

    private List<OfertaVitrineDTO> buscarOfertasCategoria(

            List<JogoPesquisaDTO> jogos) {

        if (jogos == null || jogos.isEmpty()) {

            return List.of();

        }

        List<Long> ids = jogos.stream()

                .filter(j -> j != null && j.getIdentificadorIGDB() != null)

                .map(JogoPesquisaDTO::getIdentificadorIGDB)

                .distinct()

                .toList();

        if (ids.isEmpty()) {

            return List.of();

        }

        Map<Long, Set<Integer>> anosPC = igdbProvider.buscarAnosLancamentoPC(ids);

        if (anosPC == null) {

            anosPC = Map.of();

        }

        Map<String, JogoPesquisaDTO> correspondencias =

                buscarCorrespondenciasITAD(jogos, anosPC);

        if (correspondencias.isEmpty()) {

            return List.of();

        }

        List<RespostaPrecosJogoITADDTO> resultados =

                isThereAnyDealProvider.buscarPrecosEmLote(

                        new ArrayList<>(correspondencias.keySet()));

        return selecionarMelhoresOfertas(resultados, correspondencias);

    }

    private Map<String, JogoPesquisaDTO> buscarCorrespondenciasITAD(

            List<JogoPesquisaDTO> jogos,

            Map<Long, Set<Integer>> anosPC) {

        Map<String, JogoPesquisaDTO> correspondencias = new LinkedHashMap<>();

        for (JogoPesquisaDTO jogoIGDB : jogos) {

            if (jogoIGDB == null

                    || jogoIGDB.getNome() == null

                    || jogoIGDB.getNome().isBlank()

                    || jogoIGDB.getIdentificadorIGDB() == null) {

                continue;

            }

            String nome = jogoIGDB.getNome().trim();

            Long idIGDB = jogoIGDB.getIdentificadorIGDB();

            String identificadorITAD = cacheIdentificadoresITAD.get(idIGDB);

            if (identificadorITAD == null) {

                List<JogoPesquisaITADDTO> jogosITAD;

                try {

                    jogosITAD = isThereAnyDealProvider.pesquisarJogoPorNome(nome);

                } catch (Exception erro) {

                    System.err.println("Erro ao pesquisar jogo na ITAD: "

                            + nome + " - " + erro.getMessage());

                    continue;

                }

                if (jogosITAD == null || jogosITAD.isEmpty()) {

                    continue;

                }

                JogoPesquisaITADDTO correspondente = null;

                boolean ambiguo = false;

                for (JogoPesquisaITADDTO jogoITAD : jogosITAD) {

                    if (jogoITAD == null || jogoITAD.getTitle() == null

                            || jogoITAD.getId() == null

                            || jogoITAD.getId().isBlank()) {

                        continue;

                    }

                    if (jogoITAD.getTitle().trim().equalsIgnoreCase(nome)) {

                        if (correspondente != null

                                && !correspondente.getId().equals(jogoITAD.getId())) {

                            ambiguo = true;

                            break;

                        }

                        correspondente = jogoITAD;

                    }

                }

                if (ambiguo || correspondente == null) {

                    continue;

                }

                identificadorITAD = correspondente.getId();

            }

            if (!validarAnoLancamentoPC(jogoIGDB, identificadorITAD, anosPC)) {

                continue;

            }

            // O mesmo identificador ITAD não pode representar dois jogos IGDB

            // diferentes no mesmo lote de resultados.

            if (correspondencias.containsKey(identificadorITAD)) {

                continue;

            }

            correspondencias.put(identificadorITAD, jogoIGDB);

            cacheIdentificadoresITAD.put(idIGDB, identificadorITAD);

        }

        return correspondencias;

    }

    private boolean validarAnoLancamentoPC(

            JogoPesquisaDTO jogoIGDB,

            String identificadorITAD,

            Map<Long, Set<Integer>> anosPC) {

        Set<Integer> anos = anosPC.get(jogoIGDB.getIdentificadorIGDB());

        if (anos == null || anos.isEmpty()) {

            System.out.println("Jogo descartado (sem lançamento PC na IGDB): "

                    + jogoIGDB.getNome());

            return false;

        }

        LocalDate dataITAD = cacheDatasLancamentoITAD.get(identificadorITAD);

        if (dataITAD == null) {

            try {

                dataITAD = isThereAnyDealProvider.buscarDataLancamento(identificadorITAD);

                if (dataITAD != null) {

                    cacheDatasLancamentoITAD.put(identificadorITAD, dataITAD);

                }

            } catch (Exception erro) {

                System.err.println("Erro ao consultar lançamento ITAD de "

                        + jogoIGDB.getNome() + ": " + erro.getMessage());

                return false;

            }

        }

        if (dataITAD == null) {

            System.out.println("Jogo descartado (sem data ITAD): "

                    + jogoIGDB.getNome());

            return false;

        }

        boolean corresponde = anos.contains(dataITAD.getYear());

        if (!corresponde) {

            System.out.println("Jogo descartado (lançamento PC diferente): "

                    + jogoIGDB.getNome() + " - IGDB PC: " + anos

                    + ", ITAD: " + dataITAD.getYear());

        }

        return corresponde;

    }

    private List<OfertaVitrineDTO> selecionarMelhoresOfertas(

            List<RespostaPrecosJogoITADDTO> resultados,

            Map<String, JogoPesquisaDTO> correspondencias) {

        if (resultados == null || resultados.isEmpty()) {

            return List.of();

        }

        Map<Long, OfertaVitrineDTO> melhoresPorJogo = new HashMap<>();

        for (RespostaPrecosJogoITADDTO resultado : resultados) {

            if (resultado == null || resultado.getId() == null

                    || resultado.getDeals() == null) {

                continue;

            }

            JogoPesquisaDTO jogoIGDB = correspondencias.get(resultado.getId());

            if (jogoIGDB == null || jogoIGDB.getIdentificadorIGDB() == null) {

                continue;

            }

            for (OfertaLojaITADDTO oferta : resultado.getDeals()) {

                OfertaVitrineDTO dto = converterOferta(

                        resultado.getId(), jogoIGDB, oferta);

                if (dto == null) {

                    continue;

                }

                Long idIGDB = jogoIGDB.getIdentificadorIGDB();

                OfertaVitrineDTO anterior = melhoresPorJogo.get(idIGDB);

                if (anterior == null

                        || dto.getEconomiaAbsoluta().compareTo(

                                anterior.getEconomiaAbsoluta()) > 0) {

                    melhoresPorJogo.put(idIGDB, dto);

                }

            }

        }

        List<OfertaVitrineDTO> ofertas =

                new ArrayList<>(melhoresPorJogo.values());

        ofertas.sort(Comparator.comparing(

                OfertaVitrineDTO::getEconomiaAbsoluta).reversed());

        if (ofertas.size() > MAXIMO_OFERTAS) {

            return new ArrayList<>(ofertas.subList(0, MAXIMO_OFERTAS));

        }

        return ofertas;

    }

    private OfertaVitrineDTO converterOferta(

            String identificadorITAD,

            JogoPesquisaDTO jogoIGDB,

            OfertaLojaITADDTO oferta) {

        if (oferta == null || oferta.getPrice() == null

                || oferta.getRegular() == null) {

            return null;

        }

        Map<String, Object> preco = oferta.getPrice();

        Map<String, Object> regular = oferta.getRegular();

        if (!"BRL".equals(preco.get("currency"))) {

            return null;

        }

        BigDecimal precoAtual = obterDecimal(preco.get("amount"));

        BigDecimal precoOriginal = obterDecimal(regular.get("amount"));

        if (precoAtual == null || precoOriginal == null

                || precoAtual.compareTo(BigDecimal.ZERO) <= 0) {

            return null;

        }

        BigDecimal economia = precoOriginal.subtract(precoAtual);

        if (economia.compareTo(BigDecimal.ZERO) <= 0) {

            return null;

        }

        OfertaVitrineDTO dto = new OfertaVitrineDTO();

        dto.setIdentificadorITAD(identificadorITAD);

        dto.setIdentificadorIGDB(jogoIGDB.getIdentificadorIGDB());

        dto.setTitulo(jogoIGDB.getNome());

        dto.setImagemURL(jogoIGDB.getImagemUrl());

        dto.setPrecoAtual(precoAtual);

        dto.setPrecoOriginal(precoOriginal);

        dto.setEconomiaAbsoluta(economia);

        dto.setMoeda("BRL");

        BigDecimal percentual = obterDecimal(oferta.getCut());

        if (percentual == null) {

            percentual = BigDecimal.valueOf(100)

                    .multiply(economia)

                    .divide(precoOriginal, 2, RoundingMode.HALF_UP);

        }

        dto.setPercentualDesconto(percentual);

        if (oferta.getShop() != null) {

            Map<String, Object> loja = oferta.getShop();

            Object nomeLoja = loja.get("name");

            Object identificadorLoja = loja.get("id");

            if (nomeLoja != null) {

                dto.setNomeLoja(nomeLoja.toString());

            }

            if (identificadorLoja instanceof Number numero) {

                dto.setIdentificadorLojaITAD(numero.intValue());

            }

        }

        dto.setUrlOferta(oferta.getUrl());

        dto.setLogoLojaURL(null);

        return dto;

    }

    /**
     * Seleciona ofertas com correspondência válida para exibição.
     *
     * @param candidatos ofertas candidatas à seleção
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> selecionarOfertasValidas(

            List<OfertaPesquisaITADDTO> candidatos) {

        List<OfertaVitrineDTO> resultado = new ArrayList<>();

        if (candidatos == null || candidatos.isEmpty()) {

            return resultado;

        }

        // A vitrine "melhores" parte das ofertas da ITAD, diferentemente

        // das outras categorias, que partem da lista de jogos da IGDB.

        Map<String, JogoPesquisaDTO> correspondencias = new HashMap<>();

        Set<Long> idsJaSelecionados = new java.util.HashSet<>();

        int analisados = 0;

        for (OfertaPesquisaITADDTO oferta : candidatos) {

            if (analisados >= MAXIMO_CANDIDATOS_MELHORES

                    || resultado.size() >= MAXIMO_OFERTAS) {

                break;

            }

            analisados++;

            if (oferta == null || oferta.getId() == null

                    || oferta.getId().isBlank()

                    || oferta.getTitle() == null

                    || oferta.getTitle().isBlank()

                    || oferta.getDeal() == null) {

                continue;

            }

            String titulo = oferta.getTitle().trim();

            JogoPesquisaDTO jogoIGDB;

            if (correspondencias.containsKey(titulo)) {

                jogoIGDB = correspondencias.get(titulo);

            } else {

                jogoIGDB = jogoService.buscarCorrespondenciaIGDB(titulo);

                correspondencias.put(titulo, jogoIGDB);

            }

            if (jogoIGDB == null || jogoIGDB.getIdentificadorIGDB() == null

                    || jogoIGDB.getNome() == null

                    || !jogoIGDB.getNome().trim().equalsIgnoreCase(titulo)) {

                continue;

            }

            Long idIGDB = jogoIGDB.getIdentificadorIGDB();

            if (idsJaSelecionados.contains(idIGDB)) {

                continue;

            }

            OfertaVitrineDTO dto = converterParaVitrineDTO(oferta, jogoIGDB);

            if (dto.getPrecoAtual() == null

                    || dto.getPrecoOriginal() == null

                    || dto.getEconomiaAbsoluta() == null

                    || dto.getPrecoAtual().compareTo(BigDecimal.ZERO) <= 0

                    || dto.getEconomiaAbsoluta().compareTo(BigDecimal.ZERO) <= 0

                    || !"BRL".equals(dto.getMoeda())) {

                continue;

            }

            resultado.add(dto);

            idsJaSelecionados.add(idIGDB);

        }

        return resultado;

    }

    private OfertaVitrineDTO converterParaVitrineDTO(

            OfertaPesquisaITADDTO oferta, JogoPesquisaDTO jogoIGDB) {

        OfertaVitrineDTO dto = new OfertaVitrineDTO();

        dto.setIdentificadorITAD(oferta.getId());

        dto.setTitulo(oferta.getTitle());

        dto.setIdentificadorIGDB(jogoIGDB.getIdentificadorIGDB());

        dto.setImagemURL(jogoIGDB.getImagemUrl());

        Map<String, Object> deal = oferta.getDeal();

        Map<String, Object> preco = obterMapa(deal.get("price"));

        Map<String, Object> precoRegular = obterMapa(deal.get("regular"));

        Map<String, Object> loja = obterMapa(deal.get("shop"));

        BigDecimal precoAtual = obterDecimal(preco.get("amount"));

        BigDecimal precoOriginal = obterDecimal(precoRegular.get("amount"));

        BigDecimal percentualDesconto = obterDecimal(deal.get("cut"));

        dto.setPrecoAtual(precoAtual);

        dto.setPrecoOriginal(precoOriginal);

        dto.setPercentualDesconto(percentualDesconto);

        if (precoAtual != null && precoOriginal != null) {

            dto.setEconomiaAbsoluta(precoOriginal.subtract(precoAtual));

        }

        Object moeda = preco.get("currency");

        if (moeda != null) {

            dto.setMoeda(moeda.toString());

        }

        Object identificadorLoja = loja.get("id");

        if (identificadorLoja instanceof Number numero) {

            dto.setIdentificadorLojaITAD(numero.intValue());

        }

        Object nomeLoja = loja.get("name");

        if (nomeLoja != null) {

            dto.setNomeLoja(nomeLoja.toString());

        }

        Object urlOferta = deal.get("url");

        if (urlOferta != null) {

            dto.setUrlOferta(urlOferta.toString());

        }

        dto.setLogoLojaURL(null);

        return dto;

    }

    private Map<String, Object> obterMapa(Object objeto) {

        if (!(objeto instanceof Map<?, ?> mapa)) {

            return Map.of();

        }

        Map<String, Object> resultado = new HashMap<>();

        for (Map.Entry<?, ?> entrada : mapa.entrySet()) {

            if (entrada.getKey() instanceof String chave) {

                resultado.put(chave, entrada.getValue());

            }

        }

        return resultado;

    }

    private BigDecimal obterDecimal(Object valor) {

        if (valor == null) {

            return null;

        }

        try {

            return new BigDecimal(valor.toString());

        } catch (NumberFormatException erro) {

            return null;

        }

    }

    private static Map<String, List<OfertaVitrineDTO>> criarCacheVazio() {

        return Map.of(

                "melhores", List.of(),

                "lancamentos", List.of(),

                "aclamados", List.of(),

                "classicos", List.of(),

                "em-alta", List.of());

    }


public List<JogoResultadoPesquisaDTO> validarJogosPesquisa(
        List<JogoPesquisaDTO> jogos) {

    if (jogos == null || jogos.isEmpty()) {
        return List.of();
    }

    List<Long> identificadores = jogos.stream()
            .filter(jogo -> jogo != null
                    && jogo.getIdentificadorIGDB() != null)
            .map(JogoPesquisaDTO::getIdentificadorIGDB)
            .distinct()
            .toList();

    if (identificadores.isEmpty()) {
        return List.of();
    }

    Map<Long, Set<Integer>> anosPC =
            igdbProvider.buscarAnosLancamentoPC(identificadores);

    if (anosPC == null) {
        anosPC = Map.of();
    }

    Map<String, JogoPesquisaDTO> correspondencias =
            buscarCorrespondenciasITAD(jogos, anosPC);

    Map<Long, String> identificadoresITAD = new HashMap<>();

    for (Map.Entry<String, JogoPesquisaDTO> entrada
            : correspondencias.entrySet()) {

        identificadoresITAD.put(
                entrada.getValue().getIdentificadorIGDB(),
                entrada.getKey()
        );
    }

    List<JogoResultadoPesquisaDTO> resultados = new ArrayList<>();

    for (JogoPesquisaDTO jogo : jogos) {

        if (jogo == null
                || jogo.getIdentificadorIGDB() == null
                || jogo.getNome() == null
                || jogo.getNome().isBlank()) {
            continue;
        }

        String identificadorITAD =
                identificadoresITAD.get(jogo.getIdentificadorIGDB());

        JogoResultadoPesquisaDTO resultado =
                new JogoResultadoPesquisaDTO();

        resultado.setIdentificadorIGDB(
                jogo.getIdentificadorIGDB());

        resultado.setIdentificadorITAD(identificadorITAD);
        resultado.setNome(jogo.getNome());
        resultado.setImagemUrl(jogo.getImagemUrl());
        resultado.setDataLancamento(jogo.getDataLancamento());

        resultado.setCorrespondenciaValidada(
                identificadorITAD != null);

        resultados.add(resultado);
    }

    return resultados;
}

    
    /**
     * Retorna a vitrine de melhores ofertas.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarMelhores() {

        return cacheVitrines.get("melhores");

    }

    /**
     * Retorna a vitrine de lançamentos.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarLancamentos() {

        return cacheVitrines.get("lancamentos");

    }

    /**
     * Retorna a vitrine de jogos aclamados.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarAclamados() {

        return cacheVitrines.get("aclamados");

    }

    /**
     * Retorna a vitrine de clássicos.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarClassicos() {

        return cacheVitrines.get("classicos");

    }

    /**
     * Retorna a vitrine de jogos em alta.
     *
     * @return lista de resultados da consulta
     */
    public List<OfertaVitrineDTO> listarEmAlta() {

        return cacheVitrines.get("em-alta");

    }

}

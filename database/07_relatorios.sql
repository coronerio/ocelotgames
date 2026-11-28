-- =====================================================
-- OCELOT GAMES
-- Banco de Dados II
-- Script de consultas para relatorios de negocio
-- =====================================================

-- Os relatorios utilizam views e juncoes entre tabelas
-- para fornecer informacoes relevantes ao negocio.


-- =====================================================
-- 1. RELATORIO DAS MELHORES OFERTAS
-- =====================================================
-- Objetivo:
-- Identificar as dez ofertas que proporcionam a maior
-- economia financeira aos usuarios.
--
-- Criterio:
-- Diferenca entre o preco original e o preco atual.
--
-- A juncao com a tabela jogo permite apresentar
-- tambem a avaliacao e a data de lancamento do jogo.
-- =====================================================

SELECT
    v.jogo,
    v.loja,
    j.avaliacao,
    j.data_lancamento,
    v.preco_original,
    v.preco_atual,
    v.percentual_desconto,
    v.economia,
    v.moeda
FROM public.vw_ofertas_disponiveis v
INNER JOIN public.jogo j
    ON v.jogo_id = j.id
WHERE v.moeda = 'BRL'
    AND v.economia > 0
ORDER BY v.economia DESC,
         v.oferta_id ASC
LIMIT 10;


-- =====================================================
-- 2. RELATORIO DOS JOGOS MAIS MONITORADOS
-- =====================================================
-- Objetivo:
-- Identificar os jogos que possuem a maior quantidade
-- de usuarios interessados em acompanhar seus precos.
--
-- Criterio:
-- Quantidade de usuarios que adicionaram cada jogo
-- a sua lista de desejos.
--
-- A juncao com a tabela jogo complementa o relatorio
-- com a avaliacao e a data de lancamento.
-- =====================================================

SELECT
    v.jogo_id,
    v.jogo,
    j.avaliacao,
    j.quantidade_avaliacoes,
    j.data_lancamento,
    v.quantidade_usuarios,
    v.primeira_adicao,
    v.ultima_adicao
FROM public.vw_jogos_monitorados v
INNER JOIN public.jogo j
    ON v.jogo_id = j.id
ORDER BY v.quantidade_usuarios DESC,
         v.jogo ASC,
         v.jogo_id ASC;


-- =====================================================
-- 3. RELATORIO DE ANALISE DO HISTORICO DE PRECOS
-- =====================================================
-- Objetivo:
-- Analisar o comportamento dos precos dos jogos
-- comercializados pelas diferentes lojas.
--
-- Criterio:
-- Quantidade de registros historicos armazenados.
--
-- A juncao com a tabela loja permite identificar
-- o endereco e a situacao cadastral da loja.
--
-- O preco medio considera os registros historicos,
-- e nao o tempo de permanencia de cada preco.
-- =====================================================

SELECT
    v.jogo,
    v.loja,
    l.url AS url_loja,
    l.ativo AS loja_ativa,
    v.moeda,
    v.menor_preco,
    v.maior_preco,
    v.preco_medio,
    v.maior_preco - v.menor_preco AS amplitude_preco,
    v.quantidade_registros,
    v.primeiro_registro,
    v.ultimo_registro
FROM public.vw_resumo_historico_precos v
INNER JOIN public.loja l
    ON v.loja_id = l.id
ORDER BY v.quantidade_registros DESC,
         v.jogo ASC,
         v.jogo_id ASC,
         v.loja_id ASC,
         v.moeda ASC
LIMIT 15;
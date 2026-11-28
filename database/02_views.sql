-- =============================================
-- OCELOT GAMES
-- Banco de Dados II
-- Script de criacao das views
-- =============================================


-- =============================================
-- 1. OFERTAS DISPONIVEIS
-- =============================================

CREATE OR REPLACE VIEW vw_ofertas_disponiveis AS
SELECT
    o.id AS oferta_id,
    j.id AS jogo_id,
    j.nome AS jogo,
    l.id AS loja_id,
    l.nome AS loja,
    o.preco_original,
    o.preco_atual,
    o.percentual_desconto,
    (o.preco_original - o.preco_atual) AS economia,
    o.moeda,
    o.url_oferta,
    o.data_consulta
FROM oferta o
INNER JOIN jogo j ON o.jogo_id = j.id
INNER JOIN loja l ON o.loja_id = l.id
WHERE o.disponivel = TRUE;


-- =============================================
-- 2. JOGOS MONITORADOS
-- =============================================

CREATE OR REPLACE VIEW vw_jogos_monitorados AS
SELECT
    j.id AS jogo_id,
    j.nome AS jogo,
    j.identificadorigdb,
    j.identificadoritad,
    COUNT(DISTINCT i.usuario_id) AS quantidade_usuarios,
    MIN(i.data_adicao) AS primeira_adicao,
    MAX(i.data_adicao) AS ultima_adicao
FROM jogo j
INNER JOIN item_lista_desejos i ON i.jogo_id = j.id
GROUP BY
    j.id,
    j.nome,
    j.identificadorigdb,
    j.identificadoritad;


-- =============================================
-- 3. RESUMO DO HISTORICO DE PRECOS
-- =============================================

CREATE OR REPLACE VIEW vw_resumo_historico_precos AS
SELECT
    j.id AS jogo_id,
    j.nome AS jogo,
    l.id AS loja_id,
    l.nome AS loja,
    h.moeda,
    MIN(h.preco) AS menor_preco,
    MAX(h.preco) AS maior_preco,
    ROUND(AVG(h.preco), 2) AS preco_medio,
    COUNT(h.id) AS quantidade_registros,
    MIN(h.data_registro) AS primeiro_registro,
    MAX(h.data_registro) AS ultimo_registro
FROM historico_preco h
INNER JOIN oferta o ON h.oferta_id = o.id
INNER JOIN jogo j ON o.jogo_id = j.id
INNER JOIN loja l ON o.loja_id = l.id
GROUP BY
    j.id,
    j.nome,
    l.id,
    l.nome,
    h.moeda;
-- =============================================
-- OCELOT GAMES
-- Banco de Dados II
-- Script de criacao dos indices
-- =============================================


-- =============================================
-- 1. INDICE DE OFERTAS POR JOGO E LOJA
-- Otimiza a busca de ofertas durante o
-- monitoramento e a atualizacao dos precos.
-- =============================================

CREATE INDEX IF NOT EXISTS idx_oferta_jogo_loja
ON oferta (jogo_id, loja_id);


-- =============================================
-- 2. INDICE DE OFERTAS POR LOJA
-- Otimiza a consulta de ofertas associadas
-- a uma determinada loja.
-- =============================================

CREATE INDEX IF NOT EXISTS idx_oferta_loja
ON oferta (loja_id);


-- =============================================
-- 3. INDICE DE HISTORICO POR OFERTA E DATA
-- Otimiza a consulta cronologica do historico
-- de precos de uma determinada oferta.
-- =============================================

CREATE INDEX IF NOT EXISTS idx_historico_oferta_data
ON historico_preco (oferta_id, data_registro);


-- =============================================
-- 4. INDICE DE HISTORICO POR OFERTA E PRECO
-- Otimiza a identificacao do menor preco
-- historico registrado para uma oferta.
-- =============================================

CREATE INDEX IF NOT EXISTS idx_historico_oferta_preco
ON historico_preco (oferta_id, preco);


-- =============================================
-- 5. INDICE DE LISTA DE DESEJOS POR JOGO
-- Otimiza a verificacao de jogos monitorados
-- e a consulta de usuarios interessados.
-- =============================================

CREATE INDEX IF NOT EXISTS idx_lista_desejos_jogo
ON item_lista_desejos (jogo_id);
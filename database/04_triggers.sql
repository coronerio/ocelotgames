-- =============================================
-- OCELOT GAMES
-- Banco de Dados II
-- Script de criacao dos triggers
-- =============================================


-- =============================================
-- 1. FUNCAO DE REGISTRO DO HISTORICO DE PRECOS
-- Registra automaticamente o preco inicial
-- de uma oferta e suas alteracoes posteriores.
-- =============================================

CREATE OR REPLACE FUNCTION public.registrar_historico_preco()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN

    IF TG_OP = 'INSERT' THEN

        INSERT INTO historico_preco (
            oferta_id,
            preco,
            percentual_desconto,
            moeda,
            data_registro
        )
        VALUES (
            NEW.id,
            NEW.preco_atual,
            NEW.percentual_desconto,
            NEW.moeda,
            NEW.data_consulta
        );

    ELSIF OLD.preco_atual IS DISTINCT FROM NEW.preco_atual
       OR OLD.percentual_desconto IS DISTINCT FROM NEW.percentual_desconto
       OR OLD.moeda IS DISTINCT FROM NEW.moeda THEN

        INSERT INTO historico_preco (
            oferta_id,
            preco,
            percentual_desconto,
            moeda,
            data_registro
        )
        VALUES (
            NEW.id,
            NEW.preco_atual,
            NEW.percentual_desconto,
            NEW.moeda,
            NEW.data_consulta
        );

    END IF;

    RETURN NEW;

END;
$$;


-- =============================================
-- 2. TRIGGER DE REGISTRO DO HISTORICO DE PRECOS
-- Executado apos a insercao ou atualizacao
-- de um registro na tabela oferta.
-- =============================================

CREATE OR REPLACE TRIGGER trigger_historico_preco
AFTER INSERT OR UPDATE
ON public.oferta
FOR EACH ROW
EXECUTE FUNCTION public.registrar_historico_preco();


-- =============================================
-- 3. FUNCAO DE VALIDACAO DE OFERTAS
-- Garante a integridade dos precos, descontos
-- e moeda das ofertas armazenadas.
-- =============================================

CREATE OR REPLACE FUNCTION public.validar_oferta()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN

    IF NEW.preco_original < 0 THEN
        RAISE EXCEPTION
            'O preco original nao pode ser negativo.';
    END IF;

    IF NEW.preco_atual < 0 THEN
        RAISE EXCEPTION
            'O preco atual nao pode ser negativo.';
    END IF;

    IF NEW.preco_atual > NEW.preco_original THEN
        RAISE EXCEPTION
            'O preco atual nao pode ser superior ao preco original.';
    END IF;

    IF NEW.percentual_desconto < 0
       OR NEW.percentual_desconto > 100 THEN
        RAISE EXCEPTION
            'O percentual de desconto deve estar entre 0 e 100.';
    END IF;

    IF NEW.moeda <> 'BRL' THEN
        RAISE EXCEPTION
            'Somente ofertas em BRL sao permitidas.';
    END IF;

    RETURN NEW;

END;
$$;


-- =============================================
-- 4. TRIGGER DE VALIDACAO DE OFERTAS
-- Executado antes de inserir ou atualizar
-- qualquer registro na tabela oferta.
-- =============================================

CREATE OR REPLACE TRIGGER trigger_validar_oferta
BEFORE INSERT OR UPDATE
ON public.oferta
FOR EACH ROW
EXECUTE FUNCTION public.validar_oferta();
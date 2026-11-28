-- =====================================================
-- PROCEDURE 1: Desativar ofertas desatualizadas
-- =====================================================

CREATE OR REPLACE PROCEDURE public.desativar_ofertas_desatualizadas(
    p_dias INTEGER
)
AS $$
DECLARE
    v_quantidade INTEGER;
BEGIN

    IF p_dias IS NULL OR p_dias <= 0 THEN
        RAISE EXCEPTION 'A quantidade de dias deve ser positiva.';
    END IF;

    UPDATE public.oferta
    SET disponivel = FALSE
    WHERE disponivel = TRUE
      AND data_consulta < LOCALTIMESTAMP
          - (p_dias * INTERVAL '1 day');

    GET DIAGNOSTICS v_quantidade = ROW_COUNT;

    RAISE NOTICE '% oferta(s) desatualizada(s) foram desativadas.',
        v_quantidade;

END;
$$ LANGUAGE plpgsql;


-- =====================================================
-- PROCEDURE 2: Desativar ofertas de jogos nao monitorados
-- =====================================================

CREATE OR REPLACE PROCEDURE public.desativar_ofertas_nao_monitoradas()
AS $$
DECLARE
    v_quantidade INTEGER;
BEGIN

    UPDATE public.oferta o
    SET disponivel = FALSE
    WHERE o.disponivel = TRUE
      AND NOT EXISTS (
          SELECT 1
          FROM public.item_lista_desejos i
          WHERE i.jogo_id = o.jogo_id
      );

    GET DIAGNOSTICS v_quantidade = ROW_COUNT;

    RAISE NOTICE '% oferta(s) nao monitorada(s) foram desativadas.',
        v_quantidade;

END;
$$ LANGUAGE plpgsql;
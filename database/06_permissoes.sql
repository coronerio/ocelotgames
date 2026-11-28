-- =====================================================
-- OCELOT GAMES
-- Banco de Dados II
-- Script de usuarios, grupos e permissoes
-- =====================================================

BEGIN;

-- =====================================================
-- CRIACAO DOS GRUPOS DE ACESSO
-- =====================================================

DO $$
BEGIN

    IF NOT EXISTS (
        SELECT 1 FROM pg_roles
        WHERE rolname = 'grupo_ocelot_admin'
    ) THEN
        CREATE ROLE grupo_ocelot_admin NOLOGIN;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_roles
        WHERE rolname = 'grupo_ocelot_app'
    ) THEN
        CREATE ROLE grupo_ocelot_app NOLOGIN;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_roles
        WHERE rolname = 'grupo_ocelot_consulta'
    ) THEN
        CREATE ROLE grupo_ocelot_consulta NOLOGIN;
    END IF;

END;
$$;


-- =====================================================
-- PERMISSOES GERAIS
-- =====================================================

DO $$
BEGIN

    EXECUTE FORMAT(
        'GRANT CONNECT ON DATABASE %I TO
         grupo_ocelot_admin,
         grupo_ocelot_app,
         grupo_ocelot_consulta',
        CURRENT_DATABASE()
    );

END;
$$;

GRANT USAGE ON SCHEMA public
TO grupo_ocelot_admin,
   grupo_ocelot_app,
   grupo_ocelot_consulta;


-- =====================================================
-- GRUPO ADMINISTRADOR
-- =====================================================

GRANT ALL PRIVILEGES ON SCHEMA public
TO grupo_ocelot_admin;

GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public
TO grupo_ocelot_admin;

GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public
TO grupo_ocelot_admin;

GRANT ALL PRIVILEGES ON ALL ROUTINES IN SCHEMA public
TO grupo_ocelot_admin;


-- =====================================================
-- GRUPO APLICACAO
-- =====================================================

GRANT SELECT, INSERT, UPDATE, DELETE
ON ALL TABLES IN SCHEMA public
TO grupo_ocelot_app;

GRANT USAGE, SELECT
ON ALL SEQUENCES IN SCHEMA public
TO grupo_ocelot_app;


-- =====================================================
-- GRUPO CONSULTA
-- =====================================================

GRANT SELECT ON
    public.vw_ofertas_disponiveis,
    public.vw_jogos_monitorados,
    public.vw_resumo_historico_precos
TO grupo_ocelot_consulta;

-- Permissoes complementares para os relatorios.

GRANT SELECT (
    id,
    avaliacao,
    quantidade_avaliacoes,
    data_lancamento
)
ON public.jogo
TO grupo_ocelot_consulta;

GRANT SELECT (
    id,
    url,
    ativo
)
ON public.loja
TO grupo_ocelot_consulta;


-- =====================================================
-- RESTRICAO DAS PROCEDURES ADMINISTRATIVAS
-- =====================================================

REVOKE EXECUTE ON PROCEDURE
    public.desativar_ofertas_desatualizadas(INTEGER)
FROM PUBLIC;

REVOKE EXECUTE ON PROCEDURE
    public.desativar_ofertas_nao_monitoradas()
FROM PUBLIC;

GRANT EXECUTE ON PROCEDURE
    public.desativar_ofertas_desatualizadas(INTEGER)
TO grupo_ocelot_admin;

GRANT EXECUTE ON PROCEDURE
    public.desativar_ofertas_nao_monitoradas()
TO grupo_ocelot_admin;


-- =====================================================
-- CRIACAO DOS USUARIOS
-- =====================================================

DO $$
BEGIN

    IF NOT EXISTS (
        SELECT 1 FROM pg_roles
        WHERE rolname = 'ocelot_admin'
    ) THEN
        CREATE ROLE ocelot_admin LOGIN;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_roles
        WHERE rolname = 'ocelot_app'
    ) THEN
        CREATE ROLE ocelot_app LOGIN;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM pg_roles
        WHERE rolname = 'ocelot_consulta'
    ) THEN
        CREATE ROLE ocelot_consulta LOGIN;
    END IF;

END;
$$;


-- =====================================================
-- ASSOCIACAO DOS USUARIOS AOS GRUPOS
-- =====================================================

GRANT grupo_ocelot_admin TO ocelot_admin;

GRANT grupo_ocelot_app TO ocelot_app;

GRANT grupo_ocelot_consulta TO ocelot_consulta;


-- =====================================================
-- PROPRIEDADE DAS TABELAS
-- =====================================================

ALTER TABLE public.usuario OWNER TO grupo_ocelot_admin;

ALTER TABLE public.jogo OWNER TO grupo_ocelot_admin;

ALTER TABLE public.loja OWNER TO grupo_ocelot_admin;

ALTER TABLE public.oferta OWNER TO grupo_ocelot_admin;

ALTER TABLE public.historico_preco OWNER TO grupo_ocelot_admin;

ALTER TABLE public.item_lista_desejos OWNER TO grupo_ocelot_admin;


-- =====================================================
-- PROPRIEDADE DAS SEQUENCES
-- =====================================================

ALTER SEQUENCE public.seq_usuario OWNER TO grupo_ocelot_admin;

ALTER SEQUENCE public.seq_jogo OWNER TO grupo_ocelot_admin;

ALTER SEQUENCE public.seq_loja OWNER TO grupo_ocelot_admin;

ALTER SEQUENCE public.seq_oferta OWNER TO grupo_ocelot_admin;

ALTER SEQUENCE public.seq_historico OWNER TO grupo_ocelot_admin;

ALTER SEQUENCE public.seq_item_lista_desejos OWNER TO grupo_ocelot_admin;


-- =====================================================
-- PROPRIEDADE DAS VIEWS
-- =====================================================

ALTER VIEW public.vw_ofertas_disponiveis OWNER TO grupo_ocelot_admin;

ALTER VIEW public.vw_jogos_monitorados OWNER TO grupo_ocelot_admin;

ALTER VIEW public.vw_resumo_historico_precos OWNER TO grupo_ocelot_admin;


-- =====================================================
-- PROPRIEDADE DAS FUNCOES
-- =====================================================

ALTER FUNCTION public.registrar_historico_preco()
OWNER TO grupo_ocelot_admin;

ALTER FUNCTION public.validar_oferta()
OWNER TO grupo_ocelot_admin;


-- =====================================================
-- PROPRIEDADE DAS PROCEDURES
-- =====================================================

ALTER PROCEDURE public.desativar_ofertas_desatualizadas(INTEGER)
OWNER TO grupo_ocelot_admin;

ALTER PROCEDURE public.desativar_ofertas_nao_monitoradas()
OWNER TO grupo_ocelot_admin;


-- =====================================================
-- PRIVILEGIOS PADRAO PARA OBJETOS FUTUROS
-- =====================================================

ALTER DEFAULT PRIVILEGES FOR ROLE grupo_ocelot_admin
IN SCHEMA public
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES
TO grupo_ocelot_app;

ALTER DEFAULT PRIVILEGES FOR ROLE grupo_ocelot_admin
IN SCHEMA public
GRANT USAGE, SELECT ON SEQUENCES
TO grupo_ocelot_app;

ALTER DEFAULT PRIVILEGES FOR ROLE grupo_ocelot_admin
REVOKE EXECUTE ON FUNCTIONS FROM PUBLIC;

COMMIT;
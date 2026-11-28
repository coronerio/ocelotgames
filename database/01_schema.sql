--
-- PostgreSQL database dump
--

\restrict gI2qmLWA0yeU83tPcig7oyuwC297pqtEiAYEFbYLMztRlaaksNuuunNTVatg1FD

-- Dumped from database version 18.7
-- Dumped by pg_dump version 18.7

-- Started on 2026-11-28 11:31:25

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 248 (class 1255 OID 16574)
-- Name: desativar_ofertas_desatualizadas(integer); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE PROCEDURE public.desativar_ofertas_desatualizadas(IN p_dias integer)
    LANGUAGE plpgsql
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
$$;


--
-- TOC entry 246 (class 1255 OID 16575)
-- Name: desativar_ofertas_nao_monitoradas(); Type: PROCEDURE; Schema: public; Owner: -
--

CREATE PROCEDURE public.desativar_ofertas_nao_monitoradas()
    LANGUAGE plpgsql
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
$$;


--
-- TOC entry 247 (class 1255 OID 16531)
-- Name: registrar_historico_preco(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.registrar_historico_preco() RETURNS trigger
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


--
-- TOC entry 245 (class 1255 OID 16571)
-- Name: validar_oferta(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE FUNCTION public.validar_oferta() RETURNS trigger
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


--
-- TOC entry 225 (class 1259 OID 16488)
-- Name: seq_historico; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_historico
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 219 (class 1259 OID 16390)
-- Name: historico_preco; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.historico_preco (
    id bigint DEFAULT nextval('public.seq_historico'::regclass) NOT NULL,
    data_registro timestamp(6) without time zone NOT NULL,
    moeda character varying(3) NOT NULL,
    percentual_desconto numeric(38,2) NOT NULL,
    preco numeric(38,2) NOT NULL,
    oferta_id bigint NOT NULL
);


--
-- TOC entry 220 (class 1259 OID 16401)
-- Name: item_lista_desejos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.item_lista_desejos (
    id bigint NOT NULL,
    data_adicao timestamp(6) without time zone NOT NULL,
    jogo_id bigint NOT NULL,
    usuario_id bigint NOT NULL
);


--
-- TOC entry 221 (class 1259 OID 16410)
-- Name: jogo; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.jogo (
    id bigint NOT NULL,
    avaliacao numeric(38,2),
    data_lancamento date,
    descricao text,
    identificadorigdb bigint NOT NULL,
    imagemurl character varying(255),
    nome character varying(255) NOT NULL,
    quantidade_avaliacoes integer,
    identificadoritad character varying(255) NOT NULL,
    CONSTRAINT chk_jogo_identificadoritad CHECK ((TRIM(BOTH FROM identificadoritad) <> ''::text))
);


--
-- TOC entry 222 (class 1259 OID 16428)
-- Name: loja; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.loja (
    id bigint NOT NULL,
    ativo boolean NOT NULL,
    identificador_externo character varying(255) NOT NULL,
    logo_url character varying(255),
    nome character varying(255) NOT NULL,
    url character varying(255)
);


--
-- TOC entry 223 (class 1259 OID 16439)
-- Name: oferta; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.oferta (
    id bigint NOT NULL,
    data_consulta timestamp(6) without time zone NOT NULL,
    disponivel boolean NOT NULL,
    identificador_externo character varying(255) NOT NULL,
    moeda character varying(3) NOT NULL,
    percentual_desconto numeric(38,2) NOT NULL,
    preco_atual numeric(38,2) NOT NULL,
    preco_original numeric(38,2) NOT NULL,
    url_oferta character varying(255),
    jogo_id bigint NOT NULL,
    loja_id bigint NOT NULL
);


--
-- TOC entry 226 (class 1259 OID 16489)
-- Name: seq_item_lista_desejos; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_item_lista_desejos
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 227 (class 1259 OID 16490)
-- Name: seq_jogo; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_jogo
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 228 (class 1259 OID 16492)
-- Name: seq_loja; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_loja
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 229 (class 1259 OID 16493)
-- Name: seq_oferta; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_oferta
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 230 (class 1259 OID 16495)
-- Name: seq_usuario; Type: SEQUENCE; Schema: public; Owner: -
--

CREATE SEQUENCE public.seq_usuario
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 224 (class 1259 OID 16464)
-- Name: usuario; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.usuario (
    id bigint NOT NULL,
    ativo boolean NOT NULL,
    data_cadastro timestamp(6) without time zone NOT NULL,
    nome character varying(255) NOT NULL,
    senha character varying(255) NOT NULL
);


--
-- TOC entry 232 (class 1259 OID 16553)
-- Name: vw_jogos_monitorados; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_jogos_monitorados AS
 SELECT j.id AS jogo_id,
    j.nome AS jogo,
    j.identificadorigdb,
    j.identificadoritad,
    count(DISTINCT i.usuario_id) AS quantidade_usuarios,
    min(i.data_adicao) AS primeira_adicao,
    max(i.data_adicao) AS ultima_adicao
   FROM (public.jogo j
     JOIN public.item_lista_desejos i ON ((i.jogo_id = j.id)))
  GROUP BY j.id, j.nome, j.identificadorigdb, j.identificadoritad;


--
-- TOC entry 231 (class 1259 OID 16548)
-- Name: vw_ofertas_disponiveis; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_ofertas_disponiveis AS
 SELECT o.id AS oferta_id,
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
   FROM ((public.oferta o
     JOIN public.jogo j ON ((o.jogo_id = j.id)))
     JOIN public.loja l ON ((o.loja_id = l.id)))
  WHERE (o.disponivel = true);


--
-- TOC entry 233 (class 1259 OID 16558)
-- Name: vw_resumo_historico_precos; Type: VIEW; Schema: public; Owner: -
--

CREATE VIEW public.vw_resumo_historico_precos AS
 SELECT j.id AS jogo_id,
    j.nome AS jogo,
    l.id AS loja_id,
    l.nome AS loja,
    h.moeda,
    min(h.preco) AS menor_preco,
    max(h.preco) AS maior_preco,
    round(avg(h.preco), 2) AS preco_medio,
    count(h.id) AS quantidade_registros,
    min(h.data_registro) AS primeiro_registro,
    max(h.data_registro) AS ultimo_registro
   FROM (((public.historico_preco h
     JOIN public.oferta o ON ((h.oferta_id = o.id)))
     JOIN public.jogo j ON ((o.jogo_id = j.id)))
     JOIN public.loja l ON ((o.loja_id = l.id)))
  GROUP BY j.id, j.nome, l.id, l.nome, h.moeda;


--
-- TOC entry 4856 (class 2606 OID 16400)
-- Name: historico_preco historico_preco_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historico_preco
    ADD CONSTRAINT historico_preco_pkey PRIMARY KEY (id);


--
-- TOC entry 4861 (class 2606 OID 16409)
-- Name: item_lista_desejos item_lista_desejos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.item_lista_desejos
    ADD CONSTRAINT item_lista_desejos_pkey PRIMARY KEY (id);


--
-- TOC entry 4865 (class 2606 OID 16419)
-- Name: jogo jogo_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jogo
    ADD CONSTRAINT jogo_pkey PRIMARY KEY (id);


--
-- TOC entry 4869 (class 2606 OID 16438)
-- Name: loja loja_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.loja
    ADD CONSTRAINT loja_pkey PRIMARY KEY (id);


--
-- TOC entry 4875 (class 2606 OID 16455)
-- Name: oferta oferta_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.oferta
    ADD CONSTRAINT oferta_pkey PRIMARY KEY (id);


--
-- TOC entry 4871 (class 2606 OID 16483)
-- Name: loja ukguys8yquau4xke5o82kppncdq; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.loja
    ADD CONSTRAINT ukguys8yquau4xke5o82kppncdq UNIQUE (identificador_externo);


--
-- TOC entry 4863 (class 2606 OID 16477)
-- Name: item_lista_desejos ukitfq5h36qyy97225y5toy0hxb; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.item_lista_desejos
    ADD CONSTRAINT ukitfq5h36qyy97225y5toy0hxb UNIQUE (usuario_id, jogo_id);


--
-- TOC entry 4867 (class 2606 OID 16479)
-- Name: jogo uklhtig6qtlbslsu7j1617xk2w3; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jogo
    ADD CONSTRAINT uklhtig6qtlbslsu7j1617xk2w3 UNIQUE (identificadorigdb);


--
-- TOC entry 4877 (class 2606 OID 16475)
-- Name: usuario usuario_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuario
    ADD CONSTRAINT usuario_pkey PRIMARY KEY (id);


--
-- TOC entry 4857 (class 1259 OID 16567)
-- Name: idx_historico_oferta_data; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historico_oferta_data ON public.historico_preco USING btree (oferta_id, data_registro);


--
-- TOC entry 4858 (class 1259 OID 16568)
-- Name: idx_historico_oferta_preco; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_historico_oferta_preco ON public.historico_preco USING btree (oferta_id, preco);


--
-- TOC entry 4859 (class 1259 OID 16569)
-- Name: idx_lista_desejos_jogo; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_lista_desejos_jogo ON public.item_lista_desejos USING btree (jogo_id);


--
-- TOC entry 4872 (class 1259 OID 16565)
-- Name: idx_oferta_jogo_loja; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_oferta_jogo_loja ON public.oferta USING btree (jogo_id, loja_id);


--
-- TOC entry 4873 (class 1259 OID 16566)
-- Name: idx_oferta_loja; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_oferta_loja ON public.oferta USING btree (loja_id);


--
-- TOC entry 4883 (class 2620 OID 16532)
-- Name: oferta trigger_historico_preco; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trigger_historico_preco AFTER INSERT OR UPDATE ON public.oferta FOR EACH ROW EXECUTE FUNCTION public.registrar_historico_preco();


--
-- TOC entry 4884 (class 2620 OID 16573)
-- Name: oferta trigger_validar_oferta; Type: TRIGGER; Schema: public; Owner: -
--

CREATE TRIGGER trigger_validar_oferta BEFORE INSERT OR UPDATE ON public.oferta FOR EACH ROW EXECUTE FUNCTION public.validar_oferta();


--
-- TOC entry 4879 (class 2606 OID 16506)
-- Name: item_lista_desejos fk25t13mvybs8av3b9ta1gll3u9; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.item_lista_desejos
    ADD CONSTRAINT fk25t13mvybs8av3b9ta1gll3u9 FOREIGN KEY (usuario_id) REFERENCES public.usuario(id);


--
-- TOC entry 4878 (class 2606 OID 16496)
-- Name: historico_preco fk381p0u5tbrt6ck4e8ro8bv2q2; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.historico_preco
    ADD CONSTRAINT fk381p0u5tbrt6ck4e8ro8bv2q2 FOREIGN KEY (oferta_id) REFERENCES public.oferta(id);


--
-- TOC entry 4880 (class 2606 OID 16501)
-- Name: item_lista_desejos fkc3kc8ausmkr9jhgc4myrmpcet; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.item_lista_desejos
    ADD CONSTRAINT fkc3kc8ausmkr9jhgc4myrmpcet FOREIGN KEY (jogo_id) REFERENCES public.jogo(id);


--
-- TOC entry 4881 (class 2606 OID 16526)
-- Name: oferta fkooxedytdqweu4krk4u4jpbujd; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.oferta
    ADD CONSTRAINT fkooxedytdqweu4krk4u4jpbujd FOREIGN KEY (loja_id) REFERENCES public.loja(id);


--
-- TOC entry 4882 (class 2606 OID 16521)
-- Name: oferta fksjalvvv2xmynic3qilmf74vye; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.oferta
    ADD CONSTRAINT fksjalvvv2xmynic3qilmf74vye FOREIGN KEY (jogo_id) REFERENCES public.jogo(id);


-- Completed on 2026-11-28 11:31:25

--
-- PostgreSQL database dump complete
--

\unrestrict gI2qmLWA0yeU83tPcig7oyuwC297pqtEiAYEFbYLMztRlaaksNuuunNTVatg1FD


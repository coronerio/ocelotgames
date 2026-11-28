const formatadorMoeda = new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
});

const formatadorNumero = new Intl.NumberFormat("pt-BR");

const modalJogo = document.getElementById("modal-jogo");
const botaoFecharModal = document.getElementById("modal-jogo-fechar");
const modalImagem = document.getElementById("modal-jogo-imagem");
const modalTitulo = document.getElementById("modal-jogo-titulo");
const modalDescricao = document.getElementById("modal-jogo-descricao");
const modalListaOfertas = document.getElementById("modal-lista-ofertas");
const modalInformacoes = document.querySelector(".modal-jogo-informacoes");

const modalMetadados = document.createElement("div");

modalMetadados.className = "modal-jogo-metadados";
modalMetadados.setAttribute("aria-live", "polite");

if (modalInformacoes && modalDescricao) {
    modalInformacoes.insertBefore(modalMetadados, modalDescricao);
}

let botaoAnteriorModal = null;
let controladorOfertas = null;
let controladorDetalhes = null;
let versaoModal = 0;


/* =========================================
   FORMATAÇÃO E DETALHES DO JOGO
========================================= */

function formatarPreco(valor) {

    if (valor === null || valor === undefined || valor === "") {
        return "Preço indisponível";
    }

    const numero = Number(valor);

    return Number.isFinite(numero)
        ? formatadorMoeda.format(numero)
        : "Preço indisponível";
}

function mostrarMensagemOfertasModal(mensagem) {

    if (!modalListaOfertas) return;

    const paragrafo = document.createElement("p");

    paragrafo.className = "mensagem-ofertas";
    paragrafo.textContent = mensagem;

    modalListaOfertas.replaceChildren(paragrafo);
}

function adicionarDadoJogo(rotulo, valor) {

    const item = document.createElement("div");

    item.className = "modal-jogo-dado";

    const etiqueta = document.createElement("span");

    etiqueta.className = "modal-jogo-dado-rotulo";
    etiqueta.textContent = rotulo;

    const conteudo = document.createElement("strong");

    conteudo.textContent = valor;

    item.append(etiqueta, conteudo);

    modalMetadados.appendChild(item);
}

function preencherDetalhesJogo(jogo) {

    if (jogo.name) {
        modalTitulo.textContent = jogo.name;
    }

    modalDescricao.textContent =
        jogo.summary?.trim() || "Sinopse não disponível na IGDB.";

    modalMetadados.replaceChildren();

    if (jogo.dataLancamento) {

        const partes = jogo.dataLancamento.split("-");

        const data = partes.length === 3
            ? `${partes[2]}/${partes[1]}/${partes[0]}`
            : jogo.dataLancamento;

        adicionarDadoJogo("Lançamento", data);
    }

    if (
        jogo.rating !== null &&
        jogo.rating !== undefined &&
        Number.isFinite(Number(jogo.rating))
    ) {

        const avaliacao = Number(jogo.rating)
            .toFixed(1)
            .replace(".", ",");

        adicionarDadoJogo(
            "Avaliação IGDB",
            `${avaliacao}/100`
        );
    }

    if (
        jogo.rating_count !== null &&
        jogo.rating_count !== undefined
    ) {

        adicionarDadoJogo(
            "Avaliações",
            formatadorNumero.format(jogo.rating_count)
        );
    }

    if (jogo.imagemUrl) {

        modalImagem.src = jogo.imagemUrl;
        modalImagem.hidden = false;
    }
}

async function carregarDetalhesIGDB(identificadorIGDB, versao) {

    if (controladorDetalhes) {
        controladorDetalhes.abort();
    }

    const controlador = new AbortController();

    controladorDetalhes = controlador;

    if (!identificadorIGDB) {

        modalDescricao.textContent =
            "Informações da IGDB indisponíveis para este jogo.";

        controladorDetalhes = null;

        return;
    }

    try {

        const resposta = await fetch(
            `/jogos/igdb/${encodeURIComponent(identificadorIGDB)}`,
            {
                signal: controlador.signal
            }
        );

        if (!resposta.ok) {
            throw new Error(`Erro HTTP IGDB: ${resposta.status}`);
        }

        const jogo = await resposta.json();

        if (
            versao !== versaoModal ||
            controladorDetalhes !== controlador
        ) {
            return;
        }

        preencherDetalhesJogo(jogo);

    } catch (erro) {

        if (erro.name === "AbortError") return;

        console.error(
            "Erro ao carregar detalhes da IGDB:",
            erro
        );

        if (versao === versaoModal) {

            modalDescricao.textContent =
                "Não foi possível carregar a sinopse deste jogo.";
        }

    } finally {

        if (controladorDetalhes === controlador) {
            controladorDetalhes = null;
        }
    }
}


/* =========================================
   MODAL DO JOGO
========================================= */

function abrirModalJogo(oferta) {

    if (!modalJogo || !modalListaOfertas) return;

    versaoModal++;

    botaoAnteriorModal = document.activeElement;

    modalTitulo.textContent = oferta.titulo || "Jogo";

    modalDescricao.textContent =
        "Carregando informações da IGDB...";

    modalMetadados.replaceChildren();

    modalImagem.removeAttribute("src");

    modalImagem.hidden = true;

    modalImagem.alt =
        "Capa de " + (oferta.titulo || "jogo");

    modalImagem.onerror = () => {
        modalImagem.hidden = true;
    };

    if (oferta.imagemURL) {

        modalImagem.src = oferta.imagemURL;
        modalImagem.hidden = false;
    }

    modalJogo.hidden = false;

    window.HistoricoPrecos.iniciar(
        oferta.identificadorIGDB,
        oferta.titulo
    );

    document.body.style.overflow = "hidden";

    botaoFecharModal?.focus();

    carregarDetalhesIGDB(
        oferta.identificadorIGDB,
        versaoModal
    );

    carregarOfertasDoJogo(
        oferta.identificadorITAD,
        versaoModal
    );
}

function fecharModalJogo() {

    if (!modalJogo) return;

    versaoModal++;

    if (controladorOfertas) {
        controladorOfertas.abort();
    }

    if (controladorDetalhes) {
        controladorDetalhes.abort();
    }

    controladorOfertas = null;
    controladorDetalhes = null;

    modalJogo.hidden = true;

    window.HistoricoPrecos.encerrar();

    document.body.style.overflow = "";

    if (botaoAnteriorModal?.isConnected) {
        botaoAnteriorModal.focus();
    }
}

botaoFecharModal?.addEventListener(
    "click",
    fecharModalJogo
);

modalJogo?.addEventListener("click", evento => {

    if (evento.target === modalJogo) {
        fecharModalJogo();
    }
});

document.addEventListener("keydown", evento => {

    if (!modalJogo || modalJogo.hidden) return;

    if (evento.key === "Escape") {

        evento.preventDefault();

        fecharModalJogo();

        return;
    }

    if (evento.key !== "Tab") return;

    const elementos = Array.from(

        modalJogo.querySelectorAll(
            'button:not(:disabled), a[href], [tabindex]:not([tabindex="-1"])'
        )

    ).filter(
        elemento => elemento.getClientRects().length > 0
    );

    if (!elementos.length) return;

    const primeiro = elementos[0];

    const ultimo = elementos[elementos.length - 1];

    if (
        evento.shiftKey &&
        document.activeElement === primeiro
    ) {

        evento.preventDefault();

        ultimo.focus();

    } else if (
        !evento.shiftKey &&
        document.activeElement === ultimo
    ) {

        evento.preventDefault();

        primeiro.focus();

    } else if (
        !elementos.includes(document.activeElement)
    ) {

        evento.preventDefault();

        primeiro.focus();
    }
});


/* =========================================
   CONSULTA DE OFERTAS
========================================= */

async function carregarOfertasDoJogo(
    identificadorITAD,
    versao
) {

    if (controladorOfertas) {
        controladorOfertas.abort();
    }

    const controlador = new AbortController();

    controladorOfertas = controlador;

    mostrarMensagemOfertasModal(
        "Carregando ofertas..."
    );

    if (!identificadorITAD) {

        mostrarMensagemOfertasModal(
            "Identificador ITAD do jogo indisponível."
        );

        controladorOfertas = null;

        return;
    }

    try {

        const resposta = await fetch(
            `/ofertas/vitrine/jogo/${encodeURIComponent(identificadorITAD)}`,
            {
                signal: controlador.signal
            }
        );

        if (!resposta.ok) {
            throw new Error(`Erro HTTP ITAD: ${resposta.status}`);
        }

        const ofertas = await resposta.json();

        if (
            versao !== versaoModal ||
            controladorOfertas !== controlador
        ) {
            return;
        }

        if (!Array.isArray(ofertas) || ofertas.length === 0) {

            mostrarMensagemOfertasModal(
                "Nenhuma oferta disponível para este jogo."
            );

            return;
        }

        modalListaOfertas.replaceChildren(
            ...ofertas.map(criarOfertaDoModal)
        );

    } catch (erro) {

        if (erro.name === "AbortError") return;

        console.error(
            "Erro ao carregar ofertas do jogo:",
            erro
        );

        if (versao === versaoModal) {

            mostrarMensagemOfertasModal(
                "Não foi possível carregar as ofertas deste jogo."
            );
        }

    } finally {

        if (controladorOfertas === controlador) {
            controladorOfertas = null;
        }
    }
}

function criarOfertaDoModal(oferta) {

    const atual = oferta.price?.amount;

    const original = oferta.regular?.amount;

    const valoresValidos =
        atual != null &&
        original != null &&
        Number.isFinite(Number(atual)) &&
        Number.isFinite(Number(original));

    const economia = valoresValidos
        ? Number(original) - Number(atual)
        : 0;

    const promocao = valoresValidos && economia > 0;

    const item = document.createElement("article");

    item.className = "modal-oferta-item";

    const informacoes = document.createElement("div");

    informacoes.className = "modal-oferta-informacoes";

    const loja = document.createElement("h4");

    loja.className = "modal-oferta-loja";

    loja.textContent =
        oferta.shop?.name || "Loja não informada";

    const situacao = document.createElement("span");

    situacao.className = "modal-oferta-desconto";

    situacao.textContent = promocao && Number(oferta.cut) > 0
        ? `${oferta.cut}% OFF`
        : promocao
            ? "Em promoção"
            : "Preço normal";

    informacoes.append(loja, situacao);

    const precos = document.createElement("div");

    precos.className = "modal-oferta-precos";

    if (promocao) {

        const antigo = document.createElement("p");

        antigo.className = "modal-oferta-preco-antigo";

        antigo.textContent = formatarPreco(original);

        precos.appendChild(antigo);
    }

    const preco = document.createElement("p");

    preco.className = "modal-oferta-preco-atual";

    preco.textContent = formatarPreco(atual);

    precos.appendChild(preco);

    const detalhe = document.createElement("p");

    detalhe.className = promocao
        ? "modal-oferta-economia"
        : "modal-oferta-sem-desconto";

    detalhe.textContent = promocao
        ? `Economize ${formatarPreco(economia)}`
        : "Sem desconto no momento";

    precos.appendChild(detalhe);

    const botao = document.createElement("a");

    botao.className = "modal-oferta-botao";

    botao.textContent = "Ver na loja";

    if (
        typeof oferta.url === "string" &&
        /^https?:\/\//i.test(oferta.url)
    ) {

        botao.href = oferta.url;

        botao.target = "_blank";

        botao.rel = "noopener noreferrer";

    } else {

        botao.classList.add(
            "modal-oferta-botao-indisponivel"
        );

        botao.setAttribute("aria-disabled", "true");
    }

    item.append(informacoes, precos, botao);

    window.HistoricoPrecos.prepararOferta(
        item,
        oferta
    );

    return item;
}


/* =========================================
   SESSÃO E TOKEN CSRF
========================================= */

async function consultarSessao() {

    const resposta = await fetch("/sessao", {

        credentials: "same-origin",

        cache: "no-store"
    });

    if (!resposta.ok) {

        throw new Error(
            `Erro ao consultar sessão: ${resposta.status}`
        );
    }

    return resposta.json();
}

async function consultarCSRF() {

    const resposta = await fetch("/csrf", {

        credentials: "same-origin",

        cache: "no-store"
    });

    if (!resposta.ok) {

        throw new Error(
            `Erro ao consultar CSRF: ${resposta.status}`
        );
    }

    const dados = await resposta.json();

    if (!dados.token) {

        throw new Error("Token CSRF ausente.");
    }

    return {

        [dados.headerName || "X-CSRF-TOKEN"]: dados.token
    };
}


/* =========================================
   VARIÁVEIS DA PESQUISA
========================================= */

const resultados =
    document.getElementById("pesquisa-resultados");

const statusPesquisa =
    document.getElementById("pesquisa-status");

const progresso =
    document.getElementById("pesquisa-progresso");

const campoPesquisa =
    document.querySelector(".barra-pesquisa input");

const botaoModal =
    document.getElementById("modal-jogo-monitorar");

const idsITAD = new Set();

const idsValidados = new Set();

const desejos = new Set();

const botoes = new Map();

const ocupados = new Set();

let usuario = null;

let sessaoPronta = false;

let jogoModal = null;

let falhas = 0;

const TAMANHO_LOTE = 5;


/* =========================================
   CONSULTAS AO BACK-END
========================================= */

async function obterJSON(url) {

    const resposta = await fetch(url, {

        credentials: "same-origin",

        cache: "no-store"
    });

    if (!resposta.ok) {

        throw new Error(`HTTP ${resposta.status}`);
    }

    return resposta.json();
}


/* =========================================
   BOTÕES DA LISTA DE DESEJOS
========================================= */

function atualizarBotao(botao, jogo) {

    const id = String(jogo.identificadorIGDB);

    const incluido = desejos.has(id);

    botao.disabled =
        !sessaoPronta ||
        !usuario ||
        ocupados.has(id);

    botao.textContent = !sessaoPronta
        ? "Consultando sessão..."
        : !usuario
            ? "Entre para adicionar"
            : ocupados.has(id)
                ? "Aguarde..."
                : incluido
                    ? "Remover da lista"
                    : "Adicionar à lista de desejos";

    botao.classList.toggle(
        "pesquisa-remover",
        incluido
    );
}

function atualizarBotoes() {

    for (const { botao, jogo } of botoes.values()) {

        atualizarBotao(botao, jogo);
    }

    if (jogoModal) {

        atualizarBotao(botaoModal, jogoModal);
    }
}

async function carregarSessaoPesquisa() {

    try {

        const sessao = await consultarSessao();

        if (sessao.autenticado && sessao.usuario?.id) {

            const lista = await obterJSON(
                `/usuarios/${encodeURIComponent(sessao.usuario.id)}/lista-desejos`
            );

            if (!Array.isArray(lista)) {

                throw new Error("Lista inválida");
            }

            lista.forEach(jogo => {

                desejos.add(
                    String(jogo.identificadorIGDB)
                );
            });

            usuario = sessao.usuario;
        }

    } catch (erro) {

        console.error(
            "Sessão/lista indisponível:",
            erro
        );

    } finally {

        sessaoPronta = true;

        atualizarBotoes();
    }
}

async function alternarDesejo(jogo) {

    const id = String(jogo.identificadorIGDB);

    if (!usuario || ocupados.has(id)) return;

    const incluido = desejos.has(id);

    ocupados.add(id);

    atualizarBotoes();

    try {

        const headers = await consultarCSRF();

        const resposta = await fetch(
            `/usuarios/${encodeURIComponent(usuario.id)}/lista-desejos/${encodeURIComponent(id)}`,
            {
                method: incluido ? "DELETE" : "POST",

                headers,

                credentials: "same-origin"
            }
        );

        if (!resposta.ok) {

            throw new Error(`HTTP ${resposta.status}`);
        }

        if (incluido) {

            desejos.delete(id);

        } else {

            desejos.add(id);
        }

        window.HistoricoPrecos.atualizar();

    } catch (erro) {

        console.error(erro);

        window.alert(
            "Não foi possível atualizar a lista de desejos. Tente novamente."
        );

    } finally {

        ocupados.delete(id);

        atualizarBotoes();
    }
}

botaoModal.addEventListener("click", () => {

    if (jogoModal) {

        alternarDesejo(jogoModal);
    }
});


/* =========================================
   CRIAÇÃO DOS RESULTADOS
========================================= */

function criarResultado(jogo) {

    const linha = document.createElement("article");

    linha.className = "desejo-item";

    const capa = document.createElement("img");

    capa.className = "desejo-capa";

    capa.alt = "Capa de " + jogo.nome;

    capa.loading = "lazy";

    if (jogo.imagemUrl) {

        capa.src = jogo.imagemUrl;

    } else {

        capa.hidden = true;
    }

    capa.onerror = () => {

        capa.hidden = true;
    };

    const conteudo = document.createElement("div");

    conteudo.className = "desejo-conteudo";

    const nome = document.createElement("h3");

    nome.className = "desejo-nome";

    nome.textContent = jogo.nome;

    const data = document.createElement("p");

    data.className = "desejo-observacao";

    data.textContent = jogo.dataLancamento
        ? "Lançamento: " +
          jogo.dataLancamento.split("-").reverse().join("/")
        : "Data de lançamento indisponível";

    conteudo.append(nome, data);

    const acoes = document.createElement("div");

    acoes.className = "desejo-acoes";

    const ver = document.createElement("button");

    ver.type = "button";

    ver.className = "desejo-ver";

    ver.textContent = "Ver ofertas";

    ver.addEventListener("click", () => {

        jogoModal = jogo;

        atualizarBotao(botaoModal, jogo);

        abrirModalJogo({

            titulo: jogo.nome,

            imagemURL: jogo.imagemUrl,

            identificadorIGDB: jogo.identificadorIGDB,

            identificadorITAD: jogo.identificadorITAD
        });
    });

    const desejo = document.createElement("button");

    desejo.type = "button";

    desejo.className = "desejo-remover";

    desejo.addEventListener("click", () => {

        alternarDesejo(jogo);
    });

    botoes.set(
        String(jogo.identificadorIGDB),
        {
            botao: desejo,
            jogo
        }
    );

    atualizarBotao(desejo, jogo);

    acoes.append(ver, desejo);

    linha.append(capa, conteudo, acoes);

    return linha;
}


/* =========================================
   EXIBIÇÃO DOS JOGOS VALIDADOS
========================================= */

function exibirValidados(jogos) {

    if (!Array.isArray(jogos)) {

        throw new Error(
            "Resposta de validação inválida"
        );
    }

    for (const jogo of jogos) {

        if (
            !jogo.correspondenciaValidada ||
            !jogo.identificadorITAD ||
            !jogo.identificadorIGDB
        ) {
            continue;
        }

        idsValidados.add(
            String(jogo.identificadorIGDB)
        );

        // Impede que diferentes registros da IGDB
        // exibam o mesmo produto da ITAD.

        if (idsITAD.has(jogo.identificadorITAD)) {
            continue;
        }

        idsITAD.add(jogo.identificadorITAD);

        resultados.append(
            criarResultado(jogo)
        );
    }
}


/* =========================================
   VALIDAÇÃO PROGRESSIVA EM LOTES
========================================= */

async function validarEtapa(ids, endpoint, rotulo) {

    progresso.max = ids.length || 1;

    progresso.value = 0;

    for (let i = 0; i < ids.length; i += TAMANHO_LOTE) {

        const lote = ids.slice(
            i,
            i + TAMANHO_LOTE
        );

        statusPesquisa.textContent =
            `${rotulo}: ${i}/${ids.length} analisados · ${idsITAD.size} encontrados`;

        try {

            const jogos = await obterJSON(
                `/pesquisa/${endpoint}?identificadoresIGDB=${encodeURIComponent(lote.join(","))}`
            );

            exibirValidados(jogos);

        } catch (erro) {

            falhas++;

            console.error(
                "Falha no lote:",
                erro
            );
        }

        progresso.value = Math.min(
            i + lote.length,
            ids.length
        );

        statusPesquisa.textContent =
            `${rotulo}: ${progresso.value}/${ids.length} analisados · ${idsITAD.size} encontrados`;
    }
}


/* =========================================
   PESQUISA PRINCIPAL
========================================= */

async function pesquisar() {

    const nome = (
        new URLSearchParams(location.search).get("nome") || ""
    ).trim();

    campoPesquisa.value = nome;

    if (!nome) {

        statusPesquisa.textContent =
            "Digite o nome de um jogo para pesquisar.";

        return;
    }

    document.getElementById("pesquisa-titulo").textContent =
        `Resultados para “${nome}”`;

    statusPesquisa.textContent =
        "Consultando o catálogo da IGDB...";

    try {

        // Primeira etapa: pesquisa inicial na IGDB.

        const candidatos = await obterJSON(
            `/pesquisa/jogos?nome=${encodeURIComponent(nome)}`
        );

        if (!Array.isArray(candidatos)) {

            throw new Error("Catálogo inválido");
        }

        const ids = [

            ...new Set(

                candidatos
                    .map(jogo => String(jogo.id))
                    .filter(id =>
                        /^\d+$/.test(id) &&
                        Number(id) > 0
                    )
            )
        ];

        if (!ids.length) {

            statusPesquisa.textContent =
                "Nenhum jogo encontrado.";

            return;
        }

        progresso.hidden = false;

        // Segunda etapa: validação original.

        await validarEtapa(
            ids,
            "validar-rapido",
            "Validação inicial"
        );

        // Terceira etapa: somente os candidatos
        // que não foram validados anteriormente.

        const restantes = ids.filter(
            id => !idsValidados.has(id)
        );

        await validarEtapa(
            restantes,
            "validar-complementar",
            "Validação complementar"
        );

        statusPesquisa.textContent = idsITAD.size
            ? `${idsITAD.size} jogo(s) encontrado(s).`
            : "Nenhum jogo com correspondência confirmada no ITAD.";

        if (falhas) {

            statusPesquisa.textContent +=
                " Alguns lotes falharam; tente pesquisar novamente.";
        }

    } catch (erro) {

        console.error(erro);

        statusPesquisa.textContent =
            "Não foi possível concluir a pesquisa. Tente novamente.";

    } finally {

        progresso.hidden = true;
    }
}


/* =========================================
   INICIALIZAÇÃO
========================================= */

carregarSessaoPesquisa();

pesquisar();
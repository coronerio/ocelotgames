const MENSAGEM_CARREGAMENTO =
    "Carregando ofertas. Pode levar alguns minutos...";

const listaMelhoresOfertas = document.getElementById("lista-melhores-ofertas");

const formatadorMoeda = new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
});

const formatadorNumero = new Intl.NumberFormat("pt-BR");

const categorias = [
    {
        elementoId: "lista-ofertas-lancamentos",
        endpoint: "/ofertas/vitrine/categorias/lancamentos"
    },
    {
        elementoId: "lista-ofertas-aclamados",
        endpoint: "/ofertas/vitrine/categorias/aclamados"
    },
    {
        elementoId: "lista-ofertas-classicos",
        endpoint: "/ofertas/vitrine/categorias/classicos"
    },
    {
        elementoId: "lista-ofertas-em-alta",
        endpoint: "/ofertas/vitrine/categorias/em-alta"
    }
];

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
   FORMATAÇÃO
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

function mostrarMensagemOfertas(elemento, mensagem) {

    if (!elemento) {
        return;
    }

    const paragrafo = document.createElement("p");

    paragrafo.className = "mensagem-ofertas";
    paragrafo.textContent = mensagem;

    elemento.replaceChildren(paragrafo);
}

function mostrarMensagemOfertasModal(mensagem) {

    mostrarMensagemOfertas(
        modalListaOfertas,
        mensagem
    );
}


/* =========================================
   INFORMAÇÕES DO JOGO
========================================= */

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

        if (erro.name === "AbortError") {
            return;
        }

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

    if (!modalJogo || !modalListaOfertas) {
        return;
    }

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

    botaoFecharModal.focus();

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

    if (!modalJogo) {
        return;
    }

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

    if (!modalJogo || modalJogo.hidden) {
        return;
    }

    if (evento.key === "Escape") {

        evento.preventDefault();

        fecharModalJogo();

        return;
    }

    if (evento.key !== "Tab") {
        return;
    }

    const elementos = Array.from(

        modalJogo.querySelectorAll(
            'button:not(:disabled), a[href], [tabindex]:not([tabindex="-1"])'
        )

    ).filter(
        elemento => elemento.getClientRects().length > 0
    );

    if (!elementos.length) {
        return;
    }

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
   OFERTAS DO JOGO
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
        MENSAGEM_CARREGAMENTO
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

        if (erro.name === "AbortError") {
            return;
        }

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

    situacao.textContent =
        promocao && Number(oferta.cut) > 0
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
   CARREGAMENTO DAS VITRINES
========================================= */

async function carregarOfertas(url, elemento) {

    if (!elemento) {
        return;
    }

    mostrarMensagemOfertas(
        elemento,
        MENSAGEM_CARREGAMENTO
    );

    try {

        const resposta = await fetch(url);

        if (!resposta.ok) {
            throw new Error(`Erro HTTP: ${resposta.status}`);
        }

        const ofertas = await resposta.json();

        if (!Array.isArray(ofertas) || !ofertas.length) {

            mostrarMensagemOfertas(
                elemento,
                MENSAGEM_CARREGAMENTO
            );

            return;
        }

        elemento.replaceChildren(
            ...ofertas.map(criarCardOferta)
        );

    } catch (erro) {

        console.error(
            "Erro ao carregar ofertas de " + url,
            erro
        );

        mostrarMensagemOfertas(
            elemento,
            "Não foi possível carregar as ofertas."
        );
    }
}

async function carregarMelhoresOfertas() {

    await carregarOfertas(
        "/ofertas/vitrine/completa/melhores",
        listaMelhoresOfertas
    );
}

async function carregarOfertasPorCategoria(categoria) {

    const elemento = document.getElementById(
        categoria.elementoId
    );

    await carregarOfertas(
        categoria.endpoint,
        elemento
    );
}

async function carregarTodasOfertas() {

    mostrarMensagemOfertas(
        listaMelhoresOfertas,
        MENSAGEM_CARREGAMENTO
    );

    for (const categoria of categorias) {

        mostrarMensagemOfertas(
            document.getElementById(categoria.elementoId),
            MENSAGEM_CARREGAMENTO
        );
    }

    await carregarMelhoresOfertas();

    for (const categoria of categorias) {

        await carregarOfertasPorCategoria(categoria);
    }
}


/* =========================================
   CARDS DAS VITRINES
========================================= */

function criarCardOferta(oferta) {

    const atual = Number(oferta.precoAtual);

    const original = Number(oferta.precoOriginal);

    const economia = Number(oferta.economiaAbsoluta);

    const desconto = Number(oferta.percentualDesconto);

    const card = document.createElement("article");

    card.className = "card-oferta";

    const cabecalho = document.createElement("div");

    cabecalho.className = "card-cabecalho";

    const loja = document.createElement("span");

    loja.className = "card-loja";

    loja.textContent = oferta.nomeLoja || "Loja";

    const selo = document.createElement("span");

    selo.className = "card-desconto";

    selo.textContent = desconto + "% OFF";

    cabecalho.append(loja, selo);

    const corpo = document.createElement("div");

    corpo.className = "card-corpo";

    const imagem = document.createElement("img");

    imagem.className = "card-imagem";

    imagem.alt = "Capa de " + oferta.titulo;

    imagem.loading = "lazy";

    imagem.onerror = () => {

        imagem.style.display = "none";
    };

    if (oferta.imagemURL) {

        imagem.src = oferta.imagemURL;

    } else {

        imagem.style.display = "none";
    }

    const conteudo = document.createElement("div");

    conteudo.className = "card-conteudo";

    const nome = document.createElement("h3");

    nome.className = "card-nome";

    nome.textContent = oferta.titulo;

    const precoAntigo = document.createElement("p");

    precoAntigo.className = "card-preco-antigo";

    precoAntigo.textContent = formatarPreco(original);

    const preco = document.createElement("p");

    preco.className = "card-preco";

    preco.textContent = formatarPreco(atual);

    const economiaElemento = document.createElement("p");

    economiaElemento.className = "card-economia";

    economiaElemento.textContent =
        "Economize " + formatarPreco(economia);

    const areaBotoes = document.createElement("div");

    areaBotoes.className = "card-acoes";

    if (oferta.identificadorIGDB != null) {

        const monitorar = document.createElement("button");

        monitorar.className =
            "card-botao card-botao-monitorar";

        monitorar.textContent = "Monitorar";

        monitorar.type = "button";

        monitorar.addEventListener("click", () => {

            abrirModalJogo(oferta);
        });

        areaBotoes.appendChild(monitorar);

    } else {

        const indisponivel = document.createElement("button");

        indisponivel.className =
            "card-botao card-botao-indisponivel";

        indisponivel.textContent =
            "Correspondência IGDB não encontrada";

        indisponivel.type = "button";

        indisponivel.disabled = true;

        areaBotoes.appendChild(indisponivel);
    }

    const botaoLoja = document.createElement("a");

    botaoLoja.className = "card-botao card-botao-loja";

    botaoLoja.textContent = "Ver na loja";

    if (oferta.urlOferta) {

        botaoLoja.href = oferta.urlOferta;

        botaoLoja.target = "_blank";

        botaoLoja.rel = "noopener noreferrer";

    } else {

        botaoLoja.classList.add(
            "card-botao-indisponivel"
        );
    }

    areaBotoes.appendChild(botaoLoja);

    conteudo.append(
        nome,
        precoAntigo,
        preco,
        economiaElemento,
        areaBotoes
    );

    corpo.append(imagem, conteudo);

    card.append(cabecalho, corpo);

    return card;
}


/* =========================================
   INICIALIZAÇÃO
========================================= */

carregarTodasOfertas();
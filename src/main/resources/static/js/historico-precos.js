window.HistoricoPrecos = (() => {

    "use strict";

    const formatadorMoeda = new Intl.NumberFormat("pt-BR", {
        style: "currency",
        currency: "BRL"
    });

    const formatadorData = new Intl.DateTimeFormat("pt-BR", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit"
    });

    const modalJogo = document.getElementById("modal-jogo");

    const listaOfertas =
        document.getElementById("modal-lista-ofertas");

    const botaoMonitorar =
        document.getElementById("modal-jogo-monitorar");

    let identificadorIGDB = null;
    let nomeJogo = "";
    let monitoramento = null;
    let controladorMonitoramento = null;
    let controladorHistorico = null;
    let grafico = null;
    let versao = 0;
    let botaoAnterior = null;


    /* =========================================
       CRIAÇÃO DOS ELEMENTOS
    ========================================= */

    function criarElemento(tag, classe, texto) {

        const elemento = document.createElement(tag);

        if (classe) {
            elemento.className = classe;
        }

        if (texto !== undefined) {
            elemento.textContent = texto;
        }

        return elemento;
    }

    const indicador = criarElemento(
        "p",
        "historico-indicador"
    );

    indicador.setAttribute("role", "status");
    indicador.hidden = true;

    botaoMonitorar?.before(indicador);

    const fundo = criarElemento(
        "div",
        "historico-fundo"
    );

    fundo.id = "modal-historico-precos";
    fundo.hidden = true;

    fundo.innerHTML = `
        <section class="historico-modal"
                 role="dialog"
                 aria-modal="true"
                 aria-labelledby="historico-titulo">

            <button class="historico-fechar"
                    type="button"
                    aria-label="Fechar histórico de preços">
                ×
            </button>

            <h2 id="historico-titulo">
                Histórico de preços
            </h2>

            <p class="historico-subtitulo"
               id="historico-subtitulo">
            </p>

            <div id="historico-conteudo"
                 aria-live="polite">
            </div>

        </section>
    `;

    document.body.appendChild(fundo);

    const botaoFechar =
        fundo.querySelector(".historico-fechar");

    const subtitulo =
        fundo.querySelector("#historico-subtitulo");

    const conteudo =
        fundo.querySelector("#historico-conteudo");


    /* =========================================
       FORMATAÇÃO
    ========================================= */

    function formatarPreco(valor) {

        return formatadorMoeda.format(Number(valor));
    }

    function interpretarData(valor) {

        if (!valor) return null;

        const texto = String(valor).replace(
            /(\.\d{3})\d+/,
            "$1"
        );

        const data = new Date(texto);

        return Number.isNaN(data.getTime())
            ? null
            : data;
    }

    function formatarData(valor) {

        const data = interpretarData(valor);

        return data
            ? formatadorData.format(data)
            : "Data indisponível";
    }

    function destruirGrafico() {

        if (grafico) {

            grafico.destroy();

            grafico = null;
        }
    }

    function mostrarMensagem(mensagem) {

        destruirGrafico();

        conteudo.replaceChildren(
            criarElemento(
                "p",
                "historico-mensagem",
                mensagem
            )
        );
    }


    /* =========================================
       MONITORAMENTO
    ========================================= */

    function atualizarIndicador() {

        indicador.hidden = false;
        indicador.className = "historico-indicador";

        if (!monitoramento) {

            indicador.textContent =
                "Consultando monitoramento...";

            return;
        }

        const possuiHistorico = Object.keys(
            monitoramento.ofertasComHistorico || {}
        ).length > 0;

        if (monitoramento.monitorado) {

            indicador.classList.add("ativo");

            indicador.textContent = possuiHistorico
                ? "Jogo monitorado"
                : "Jogo monitorado — aguardando primeira coleta";

        } else if (possuiHistorico) {

            indicador.classList.add("inativo");

            indicador.textContent =
                "Monitoramento inativo — histórico disponível";

        } else {

            indicador.textContent =
                "Jogo ainda não monitorado";
        }
    }

    async function consultarMonitoramento() {

        if (!identificadorIGDB || modalJogo?.hidden) {
            return;
        }

        controladorMonitoramento?.abort();

        const controlador = new AbortController();

        controladorMonitoramento = controlador;

        const versaoAtual = versao;

        try {

            const resposta = await fetch(
                `/historico-precos/jogo/${encodeURIComponent(
                    identificadorIGDB
                )}/monitoramento`,
                {
                    signal: controlador.signal,
                    cache: "no-store"
                }
            );

            if (!resposta.ok) {
                throw new Error(`HTTP ${resposta.status}`);
            }

            const dados = await resposta.json();

            if (
                versaoAtual !== versao ||
                controladorMonitoramento !== controlador
            ) {
                return;
            }

            if (
                typeof dados.monitorado !== "boolean" ||
                !dados.ofertasComHistorico ||
                typeof dados.ofertasComHistorico !== "object"
            ) {
                throw new Error("Resposta de monitoramento inválida.");
            }

            monitoramento = dados;

            atualizarIndicador();
            atualizarBotoes();

        } catch (erro) {

            if (
                erro.name === "AbortError" ||
                versaoAtual !== versao ||
                controladorMonitoramento !== controlador
            ) {
                return;
            }

            console.error(
                "Erro ao consultar monitoramento:",
                erro
            );

            monitoramento = null;

            indicador.className = "historico-indicador";

            indicador.textContent =
                "Monitoramento indisponível";

            atualizarBotoes();

        } finally {

            if (controladorMonitoramento === controlador) {
                controladorMonitoramento = null;
            }
        }
    }

    function iniciar(idIGDB, titulo) {

        encerrar();

        identificadorIGDB = idIGDB;
        nomeJogo = titulo || "Jogo";

        atualizarIndicador();

        if (!identificadorIGDB) {

            indicador.textContent =
                "Monitoramento indisponível";

            return;
        }

        consultarMonitoramento();
    }

    function encerrar() {

        versao++;

        controladorMonitoramento?.abort();

        controladorMonitoramento = null;

        fechar();

        identificadorIGDB = null;
        nomeJogo = "";
        monitoramento = null;

        indicador.hidden = true;

        atualizarBotoes();
    }


    /* =========================================
       BOTÕES DE HISTÓRICO
    ========================================= */

    function prepararOferta(item, oferta) {

        if (!item || oferta.shop?.id == null) {
            return;
        }

        item.dataset.historicoLoja =
            String(oferta.shop.id);

        item.dataset.historicoNomeLoja =
            oferta.shop.name || "Loja";

        const linkLoja =
            item.querySelector(".modal-oferta-botao");

        if (!linkLoja) return;

        const acoes = criarElemento(
            "div",
            "historico-acoes"
        );

        linkLoja.replaceWith(acoes);

        const botao = criarElemento(
            "button",
            "historico-botao",
            "Ver histórico"
        );

        botao.type = "button";
        botao.hidden = true;

        botao.addEventListener("click", () => {

            const idOferta =
                monitoramento?.ofertasComHistorico?.[
                    item.dataset.historicoLoja
                ];

            if (idOferta != null) {

                abrir(
                    idOferta,
                    item.dataset.historicoNomeLoja
                );
            }
        });

        acoes.append(botao, linkLoja);

        atualizarBotaoOferta(item);
    }

    function atualizarBotaoOferta(item) {

        const botao =
            item.querySelector(".historico-botao");

        if (!botao) return;

        const idOferta =
            monitoramento?.ofertasComHistorico?.[
                item.dataset.historicoLoja
            ];

        botao.hidden = idOferta == null;
    }

    function atualizarBotoes() {

        listaOfertas
            ?.querySelectorAll("[data-historico-loja]")
            .forEach(atualizarBotaoOferta);
    }


    /* =========================================
       MODAL DE HISTÓRICO
    ========================================= */

    async function abrir(idOferta, nomeLoja) {

        controladorHistorico?.abort();

        const controlador = new AbortController();

        controladorHistorico = controlador;

        botaoAnterior = document.activeElement;

        const tituloAtual =
            document.getElementById(
                "modal-jogo-titulo"
            )?.textContent;

        subtitulo.textContent =
            `${tituloAtual || nomeJogo} — ${nomeLoja}`;

        fundo.hidden = false;

        if (modalJogo) {
            modalJogo.inert = true;
        }

        mostrarMensagem(
            "Carregando histórico de preços..."
        );

        botaoFechar.focus();

        try {

            const resposta = await fetch(
                `/historico-precos/oferta/${encodeURIComponent(
                    idOferta
                )}`,
                {
                    signal: controlador.signal,
                    cache: "no-store"
                }
            );

            if (!resposta.ok) {
                throw new Error(`HTTP ${resposta.status}`);
            }

            const historico = await resposta.json();

            if (
                controladorHistorico !== controlador ||
                fundo.hidden
            ) {
                return;
            }

            if (!Array.isArray(historico)) {
                throw new Error("Histórico inválido.");
            }

            const registros = historico
                .filter(registro =>
                    registro.preco != null &&
                    Number.isFinite(Number(registro.preco)) &&
                    registro.moeda === "BRL" &&
                    interpretarData(registro.dataRegistro)
                )
                .sort((a, b) =>
                    interpretarData(a.dataRegistro) -
                    interpretarData(b.dataRegistro)
                );

            if (!registros.length) {

                mostrarMensagem(
                    "Nenhum registro de preço disponível."
                );

                return;
            }

            renderizarHistorico(registros);

        } catch (erro) {

            if (
                erro.name === "AbortError" ||
                controladorHistorico !== controlador
            ) {
                return;
            }

            console.error(
                "Erro ao carregar histórico:",
                erro
            );

            mostrarMensagem(
                "Não foi possível carregar o histórico de preços."
            );

        } finally {

            if (controladorHistorico === controlador) {
                controladorHistorico = null;
            }
        }
    }

    function fechar() {

        controladorHistorico?.abort();

        controladorHistorico = null;

        destruirGrafico();

        const estavaAberto = !fundo.hidden;

        fundo.hidden = true;

        if (modalJogo) {
            modalJogo.inert = false;
        }

        if (
            estavaAberto &&
            !modalJogo?.hidden &&
            botaoAnterior?.isConnected
        ) {
            botaoAnterior.focus();
        }

        botaoAnterior = null;
    }


    /* =========================================
       ESTATÍSTICAS
    ========================================= */

    function criarEstatistica(rotulo, valor, classe) {

        const item = criarElemento(
            "div",
            `historico-estatistica ${classe || ""}`
        );

        item.append(
            criarElemento("span", "", rotulo),
            criarElemento(
                "strong",
                "",
                formatarPreco(valor)
            )
        );

        return item;
    }

    function renderizarHistorico(registros) {

        destruirGrafico();

        const precos = registros.map(
            registro => Number(registro.preco)
        );

        const ultimo = precos[precos.length - 1];

        const menor = precos.reduce(
            (a, b) => Math.min(a, b)
        );

        const maior = precos.reduce(
            (a, b) => Math.max(a, b)
        );

        const estatisticas = criarElemento(
            "div",
            "historico-estatisticas"
        );

        estatisticas.append(
            criarEstatistica(
                "Último preço registrado",
                ultimo
            ),
            criarEstatistica(
                "Menor preço registrado",
                menor,
                "menor"
            ),
            criarEstatistica(
                "Maior preço registrado",
                maior,
                "maior"
            )
        );

        const containerGrafico = criarElemento(
            "div",
            "historico-grafico"
        );

        const canvas = document.createElement("canvas");

        canvas.setAttribute("role", "img");

        canvas.setAttribute(
            "aria-label",
            "Gráfico do histórico de preços"
        );

        containerGrafico.appendChild(canvas);

        const observacao = criarElemento(
            "p",
            "historico-observacao",
            registros.length === 1
                ? "Existe apenas um registro de preço no histórico."
                : "Cada ponto representa um preço registrado pelo Ocelot Games."
        );

        const descricao = criarElemento(
            "p",
            "historico-observacao",
            "Histórico do menor preço observado por loja. " +
            "Os registros não representam acompanhamento contínuo."
        );

        conteudo.replaceChildren(
            estatisticas,
            criarElemento("h3", "", "Evolução dos preços"),
            containerGrafico,
            observacao,
            descricao,
            criarElemento("h3", "", "Registros de preços"),
            criarTabela(registros),
            criarElemento(
                "p",
                "historico-observacao",
                `${registros.length} registro(s) de preço.`
            )
        );

        try {

            criarGrafico(canvas, registros);

        } catch (erro) {

            console.error(
                "Erro ao renderizar Chart.js:",
                erro
            );

            destruirGrafico();

            containerGrafico.replaceChildren(
                criarElemento(
                    "p",
                    "historico-mensagem",
                    "Gráfico indisponível. Consulte os registros abaixo."
                )
            );
        }
    }


    /* =========================================
       CHART.JS
    ========================================= */

    function criarGrafico(canvas, registros) {

        if (typeof window.Chart !== "function") {

            throw new Error(
                "A biblioteca Chart.js não foi carregada."
            );
        }

        const pontos = registros.map(registro => ({

            x: interpretarData(
                registro.dataRegistro
            ).getTime(),

            y: Number(registro.preco),

            desconto: registro.percentualDesconto,

            dataRegistro: registro.dataRegistro
        }));

        const primeiroTempo = pontos[0].x;

        const ultimoTempo =
            pontos[pontos.length - 1].x;

        const mesmoInstante =
            primeiroTempo === ultimoTempo;

        const dozeHoras = 12 * 60 * 60 * 1000;

        const menorPreco = pontos.reduce(
            (menor, ponto) => Math.min(menor, ponto.y),
            pontos[0].y
        );

        const maiorPreco = pontos.reduce(
            (maior, ponto) => Math.max(maior, ponto.y),
            pontos[0].y
        );

        const margem = Math.max(
            (maiorPreco - menorPreco) * 0.15,
            maiorPreco * 0.05,
            1
        );

        const formatadorEixo =
            new Intl.DateTimeFormat("pt-BR", {

                day: "2-digit",
                month: "2-digit",

                ...(ultimoTempo - primeiroTempo < 86400000
                    ? {
                        hour: "2-digit",
                        minute: "2-digit"
                    }
                    : {
                        year: "2-digit"
                    })
            });

        grafico = new Chart(canvas, {

            type: "scatter",

            data: {

                datasets: [{

                    label: "Preço registrado",

                    data: pontos,

                    backgroundColor: "#ff791f",

                    borderColor: "#ff791f",

                    pointRadius: 5,

                    pointHoverRadius: 8,

                    pointHitRadius: 12,

                    showLine: true,

                    borderWidth: 2,

                    tension: 0
                }]
            },

            options: {

                responsive: true,

                maintainAspectRatio: false,

                interaction: {
                    mode: "nearest",
                    intersect: false
                },

                animation: {
                    duration: 400
                },

                plugins: {

                    legend: {
                        display: false
                    },

                    tooltip: {

                        backgroundColor: "#202027",

                        titleColor: "#ffffff",

                        bodyColor: "#e4e4e7",

                        borderColor: "#ff791f",

                        borderWidth: 1,

                        padding: 12,

                        callbacks: {

                            title(contextos) {

                                const ponto =
                                    contextos[0]?.raw;

                                return ponto
                                    ? formatarData(
                                        ponto.dataRegistro
                                    )
                                    : "";
                            },

                            label(contexto) {

                                return "Preço: " +
                                    formatarPreco(
                                        contexto.raw.y
                                    );
                            },

                            afterLabel(contexto) {

                                const desconto =
                                    contexto.raw.desconto;

                                return desconto != null
                                    ? `Desconto: ${desconto}%`
                                    : "Desconto indisponível";
                            }
                        }
                    }
                },

                scales: {

                    x: {

                        type: "linear",

                        ...(mesmoInstante
                            ? {
                                min: primeiroTempo - dozeHoras,
                                max: ultimoTempo + dozeHoras
                            }
                            : {}),

                        title: {
                            display: true,
                            text: "Data do registro",
                            color: "#a1a1aa"
                        },

                        ticks: {

                            color: "#a1a1aa",

                            maxTicksLimit: 5,

                            callback(valor) {

                                return formatadorEixo.format(
                                    new Date(Number(valor))
                                );
                            }
                        },

                        grid: {
                            color: "#303038"
                        }
                    },

                    y: {

                        suggestedMin: Math.max(
                            0,
                            menorPreco - margem
                        ),

                        suggestedMax:
                            maiorPreco + margem,

                        title: {
                            display: true,
                            text: "Preço em reais",
                            color: "#a1a1aa"
                        },

                        ticks: {

                            color: "#a1a1aa",

                            maxTicksLimit: 6,

                            callback(valor) {

                                return formatarPreco(valor);
                            }
                        },

                        grid: {
                            color: "#303038"
                        }
                    }
                }
            }
        });
    }


    /* =========================================
       TABELA DE REGISTROS
    ========================================= */

    function criarTabela(registros) {

        const container = criarElemento(
            "div",
            "historico-tabela-container"
        );

        const tabela = criarElemento(
            "table",
            "historico-tabela"
        );

        const cabecalho =
            document.createElement("thead");

        const linhaCabecalho =
            document.createElement("tr");

        [
            "Data e hora",
            "Preço",
            "Desconto"

        ].forEach(rotulo => {

            const coluna = criarElemento(
                "th",
                "",
                rotulo
            );

            coluna.scope = "col";

            linhaCabecalho.appendChild(coluna);
        });

        cabecalho.appendChild(linhaCabecalho);

        const corpo =
            document.createElement("tbody");

        [...registros].reverse().forEach(registro => {

            const linha =
                document.createElement("tr");

            const desconto =
                registro.percentualDesconto != null
                    ? `${registro.percentualDesconto}%`
                    : "—";

            linha.append(
                criarElemento(
                    "td",
                    "",
                    formatarData(registro.dataRegistro)
                ),
                criarElemento(
                    "td",
                    "",
                    formatarPreco(registro.preco)
                ),
                criarElemento(
                    "td",
                    "",
                    desconto
                )
            );

            corpo.appendChild(linha);
        });

        tabela.append(cabecalho, corpo);

        container.appendChild(tabela);

        return container;
    }


    /* =========================================
       EVENTOS
    ========================================= */

    botaoFechar.addEventListener("click", fechar);

    fundo.addEventListener("click", evento => {

        if (evento.target === fundo) {
            fechar();
        }
    });

    document.addEventListener("keydown", evento => {

        if (fundo.hidden) return;

        if (evento.key === "Escape") {

            evento.preventDefault();
            evento.stopImmediatePropagation();

            fechar();

        } else if (evento.key === "Tab") {

            evento.preventDefault();
            evento.stopImmediatePropagation();

            botaoFechar.focus();
        }

    }, true);


    /* =========================================
       MÉTODOS PÚBLICOS
    ========================================= */

    return {

        iniciar,

        encerrar,

        prepararOferta,

        atualizar: consultarMonitoramento
    };

})();

(() => {
    'use strict';

    const $ = (id) => document.getElementById(id);

    const painel = $('painel-login-titulo');
    const descricao = document.querySelector('.painel-login > p');
    const formLogin = $('form-login');
    const formCadastro = $('form-cadastro');
    const painelAutenticado = $('painel-autenticado');
    const mensagem = $('mensagem-autenticacao');

    if (!painel || !formLogin || !formCadastro || !painelAutenticado) {
        return;
    }

    let csrf = null;
    let usuarioAtual = null;
    let jogoAtual = null;
    let jogoNaLista = false;
    let versaoConsultaJogo = 0;

    const botaoMonitorar = $('modal-jogo-monitorar');

    async function obterCsrf() {
        const resposta = await fetch('/csrf', {
            credentials: 'same-origin',
            cache: 'no-store'
        });

        if (!resposta.ok) {
            throw new Error(
                'Não foi possível iniciar a sessão de segurança.'
            );
        }

        csrf = await resposta.json();
    }

    function avisar(texto, erro = false) {
        if (!mensagem) return;

        mensagem.textContent = texto;
        mensagem.className = erro ? 'erro' : 'sucesso';
        mensagem.hidden = !texto;
    }

    function exibir(modo, nome = '') {
        formLogin.hidden = modo !== 'login';
        formCadastro.hidden = modo !== 'cadastro';
        painelAutenticado.hidden = modo !== 'autenticado';

        painel.textContent =
            modo === 'cadastro'
                ? 'Criar conta'
                : modo === 'autenticado'
                    ? 'Sua conta'
                    : 'Bem-vindo de volta';

        descricao.textContent =
            modo === 'cadastro'
                ? 'Cadastre-se para monitorar seus jogos.'
                : modo === 'autenticado'
                    ? 'Você está conectado ao Ocelot Games.'
                    : 'Entre na sua conta para monitorar seus jogos.';

        const saudacao = $('saudacao-usuario');

        if (saudacao) {
            saudacao.textContent =
                modo === 'autenticado'
                    ? `Olá, ${nome}!`
                    : '';
        }

        avisar('');
    }

    async function enviar(url, opcoes) {
        if (!csrf) {
            await obterCsrf();
        }

        const resposta = await fetch(url, {
            credentials: 'same-origin',
            ...opcoes,
            headers: {
                [csrf.headerName]: csrf.token,
                ...(opcoes.headers || {})
            }
        });

        let corpo = {};

        try {
            corpo = await resposta.json();
        } catch (_) {
            // Algumas respostas não possuem corpo.
        }

        if (!resposta.ok) {
            if (resposta.status === 403) {
                csrf = null;
                await obterCsrf();

                throw new Error(
                    'Sessão de segurança expirada ou acesso negado.'
                );
            }

            throw new Error(
                corpo.mensagem ||
                `Não foi possível concluir a operação (${resposta.status}).`
            );
        }

        return corpo;
    }

    async function consultarSessao() {
        const resposta = await fetch('/sessao', {
            credentials: 'same-origin',
            cache: 'no-store'
        });

        if (!resposta.ok) {
            throw new Error(
                'Não foi possível consultar a sessão.'
            );
        }

        return resposta.json();
    }

    async function atualizarSessao() {
        const dados = await consultarSessao();

        usuarioAtual = dados.autenticado
            ? dados.usuario
            : null;

        exibir(
            usuarioAtual ? 'autenticado' : 'login',
            usuarioAtual?.nome || ''
        );

        return usuarioAtual;
    }

    function definirEstadoBotaoMonitorar(estado) {
        if (!botaoMonitorar) return;

        botaoMonitorar.classList.remove(
            'botao-desejos-remover'
        );

        botaoMonitorar.style.backgroundColor = '';
        botaoMonitorar.style.borderColor = '';
        botaoMonitorar.style.color = '';

        if (estado === 'carregando') {
            botaoMonitorar.disabled = true;
            botaoMonitorar.textContent = 'Consultando lista...';
            return;
        }

        if (estado === 'desconectado') {
            botaoMonitorar.disabled = false;
            botaoMonitorar.textContent =
                'Entre na sua conta para adicionar';
            return;
        }

        if (estado === 'indisponivel') {
            botaoMonitorar.disabled = true;
            botaoMonitorar.textContent =
                'Jogo indisponível para monitoramento';
            return;
        }

        if (estado === 'adicionando') {
            botaoMonitorar.disabled = true;
            botaoMonitorar.textContent = 'Adicionando...';
            return;
        }

        if (estado === 'removendo') {
            botaoMonitorar.disabled = true;
            botaoMonitorar.textContent = 'Removendo...';
            return;
        }

        if (estado === 'erro') {
            botaoMonitorar.disabled = true;
            botaoMonitorar.textContent =
                'Não foi possível consultar a lista';
            return;
        }

        botaoMonitorar.disabled = false;

        if (estado === 'adicionado') {
            botaoMonitorar.textContent =
                'Remover da lista de desejos';

            botaoMonitorar.classList.add(
                'botao-desejos-remover'
            );

            botaoMonitorar.style.backgroundColor = '#dc2626';
            botaoMonitorar.style.borderColor = '#dc2626';
            botaoMonitorar.style.color = '#ffffff';

        } else {
            botaoMonitorar.textContent =
                'Adicionar à lista de desejos';
        }
    }

    function urlListaDesejos() {
        if (!usuarioAtual?.id || !jogoAtual?.identificadorIGDB) {
            return null;
        }

        return `/usuarios/${encodeURIComponent(usuarioAtual.id)}` +
            `/lista-desejos/${encodeURIComponent(jogoAtual.identificadorIGDB)}`;
    }

    async function consultarSituacaoJogo() {
        const versao = ++versaoConsultaJogo;

        jogoNaLista = false;

        if (!botaoMonitorar) return;

        if (!jogoAtual?.identificadorIGDB) {
            definirEstadoBotaoMonitorar('indisponivel');
            return;
        }

        if (!usuarioAtual?.id) {
            definirEstadoBotaoMonitorar('desconectado');
            return;
        }

        definirEstadoBotaoMonitorar('carregando');

        try {
            const resposta = await fetch(
                `${urlListaDesejos()}/existe`,
                {
                    credentials: 'same-origin',
                    cache: 'no-store'
                }
            );

            if (!resposta.ok) {
                throw new Error(
                    `Erro ao consultar lista: ${resposta.status}`
                );
            }

            const existe = await resposta.json();

            if (versao !== versaoConsultaJogo) return;

            jogoNaLista = existe === true;

            definirEstadoBotaoMonitorar(
                jogoNaLista ? 'adicionado' : 'disponivel'
            );

        } catch (erro) {
            if (versao !== versaoConsultaJogo) return;

            console.error(
                'Erro ao verificar lista de desejos:',
                erro
            );

            definirEstadoBotaoMonitorar('erro');
        }
    }

    async function alternarJogoNaLista() {
        if (!jogoAtual?.identificadorIGDB) return;

        if (!usuarioAtual?.id) {
            window.alert(
                'Entre na sua conta para adicionar jogos à lista de desejos.'
            );
            return;
        }

        const jogoConsultado = jogoAtual;
        const versao = ++versaoConsultaJogo;
        const estavaNaLista = jogoNaLista;

        definirEstadoBotaoMonitorar(
            estavaNaLista ? 'removendo' : 'adicionando'
        );

        try {
            await enviar(urlListaDesejos(), {
                method: estavaNaLista ? 'DELETE' : 'POST'
            });

            // Não atualiza o botão de outro jogo caso
            // o usuário tenha trocado de modal.
            if (versao !== versaoConsultaJogo ||
                jogoAtual !== jogoConsultado) {
                return;
            }

            jogoNaLista = !estavaNaLista;

            definirEstadoBotaoMonitorar(
                jogoNaLista ? 'adicionado' : 'disponivel'
            );

        } catch (erro) {
            console.error(
                'Erro ao atualizar lista de desejos:',
                erro
            );

            if (versao === versaoConsultaJogo) {
                jogoNaLista = estavaNaLista;

                definirEstadoBotaoMonitorar(
                    jogoNaLista ? 'adicionado' : 'disponivel'
                );
            }

            window.alert(erro.message);
        }
    }

    botaoMonitorar?.addEventListener(
        'click',
        alternarJogoNaLista
    );

    // O index.js é carregado depois do autenticacao.js.
    // Quando o HTML termina de carregar, envolvemos a função
    // original do modal sem modificar sua implementação.
    document.addEventListener('DOMContentLoaded', () => {
        if (typeof abrirModalJogo !== 'function') {
            console.warn(
                'Função abrirModalJogo não encontrada.'
            );
            return;
        }

        const abrirModalOriginal = abrirModalJogo;

        abrirModalJogo = function (oferta) {
            jogoAtual = oferta || null;
            jogoNaLista = false;
            versaoConsultaJogo++;

            abrirModalOriginal(oferta);

            consultarSituacaoJogo();
        };
    });

    $('botao-cadastrar')?.addEventListener(
        'click',
        () => exibir('cadastro')
    );

    $('botao-voltar-login')?.addEventListener(
        'click',
        () => exibir('login')
    );

    formLogin.addEventListener('submit', async (evento) => {
        evento.preventDefault();

        const botao = formLogin.querySelector('[type="submit"]');
        botao.disabled = true;

        try {
            const dados = new URLSearchParams(
                new FormData(formLogin)
            );

            await enviar('/login', {
                method: 'POST',
                headers: {
                    'Content-Type':
                        'application/x-www-form-urlencoded'
                },
                body: dados.toString()
            });

            formLogin.reset();

            // Spring Security pode renovar o token no login.
            csrf = null;
            await obterCsrf();
            await atualizarSessao();

            if (jogoAtual) {
                await consultarSituacaoJogo();
            }

        } catch (erro) {
            avisar(erro.message, true);
        } finally {
            botao.disabled = false;
        }
    });

    formCadastro.addEventListener(
        'submit',
        async (evento) => {
            evento.preventDefault();

            const botao = formCadastro.querySelector(
                '[type="submit"]'
            );

            botao.disabled = true;

            try {
                await enviar('/usuarios', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        nome: $('cadastro-usuario').value.trim(),
                        senha: $('cadastro-senha').value
                    })
                });

                formCadastro.reset();
                exibir('login');

                avisar(
                    'Conta criada! Agora entre com seu nome e senha.'
                );

            } catch (erro) {
                avisar(erro.message, true);
            } finally {
                botao.disabled = false;
            }
        }
    );

    $('botao-sair')?.addEventListener('click', async () => {
        try {
            await enviar('/logout', {
                method: 'POST'
            });

            csrf = null;
            usuarioAtual = null;
            jogoAtual = null;
            jogoNaLista = false;
            versaoConsultaJogo++;

            await obterCsrf();

            exibir('login');
            avisar('Você saiu da sua conta.');

            definirEstadoBotaoMonitorar('desconectado');

        } catch (erro) {
            avisar(erro.message, true);
        }
    });

    $('botao-lista-desejos')?.addEventListener(
        'click',
        () => {
            if (!usuarioAtual?.id) {
                avisar(
                    'Entre na sua conta para consultar sua lista.',
                    true
                );
                return;
            }

            window.location.href = '/lista-desejos.html';
        }
    );

    (async () => {
        try {
            await obterCsrf();
            await atualizarSessao();
        } catch (erro) {
            avisar(erro.message, true);
        }
    })();

})();

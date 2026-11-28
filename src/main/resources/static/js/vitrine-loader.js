
(() => {
    const overlay = document.getElementById("ocelot-loading");
    const mensagem = document.getElementById("ocelot-loading-mensagem");
    const continuar = document.getElementById("ocelot-loading-continuar");

    if (!overlay) return;

    let finalizado = false;
    let aguardouAtualizacao = false;
    let falhasConsecutivas = 0;
    let consultando = false;
    let intervalo = null;

    const mensagemCarregamento =
        "Carregando ofertas. Pode levar alguns minutos ...";

    mensagem.textContent = mensagemCarregamento;

    function liberarPagina() {
        if (finalizado) return;

        finalizado = true;

        if (intervalo !== null) {
            clearInterval(intervalo);
        }

        overlay.classList.add("ocelot-loading-saindo");

        setTimeout(() => {
            overlay.remove();
        }, 850);
    }

    async function verificarCarregamento() {
        if (finalizado || consultando) return;

        consultando = true;

        try {
            const resposta = await fetch(
                "/ofertas/vitrine/status",
                {
                    cache: "no-store"
                }
            );

            if (!resposta.ok) {
                throw new Error("HTTP " + resposta.status);
            }

            const status = await resposta.json();

            falhasConsecutivas = 0;

            if (status.pronto === true) {
                if (aguardouAtualizacao) {
                    window.location.reload();
                    return;
                }

                mensagem.textContent =
                    "Seu universo de ofertas está pronto!";

                liberarPagina();
                return;
            }

            aguardouAtualizacao = true;

            mensagem.textContent = mensagemCarregamento;

            continuar.hidden = true;

        } catch (erro) {
            console.error(
                "Erro ao verificar as vitrines:",
                erro
            );

            falhasConsecutivas++;

            if (falhasConsecutivas >= 5) {
                mensagem.textContent =
                    "Não foi possível verificar as ofertas.";

                continuar.hidden = false;
            }

        } finally {
            consultando = false;
        }
    }

    continuar.addEventListener(
        "click",
        liberarPagina
    );

    verificarCarregamento();

    intervalo = setInterval(
        verificarCarregamento,
        1500
    );
})();

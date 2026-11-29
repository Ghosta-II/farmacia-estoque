// Histórico: lista as movimentações, da mais nova para a mais antiga, com filtros opcionais.
// Quem filtra é a API: esta tela só monta o endereço com os filtros escolhidos.

async function iniciar() {
  const usuario = await exigirLogin();
  if (usuario === null) {
    return;
  }
  montarMenu(usuario);

  document.getElementById("formulario").addEventListener("submit", filtrar);
  document.getElementById("limpar").addEventListener("click", limparFiltros);
  document.getElementById("filtro-produto").addEventListener("change", carregarLotes);

  await carregarProdutos();
  await carregarLotes();
  await buscar();
}

async function carregarProdutos() {
  const resposta = await chamarApi("GET", "/api/produtos");
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  const lista = document.getElementById("filtro-produto");
  preencherSelect(lista, "Todos os produtos", resposta.dados, function (produto) {
    return produto.nome + " (" + produto.codigoInterno + ")";
  });
}

// O filtro de lote depende do produto: sem produto escolhido, vale "todos os lotes".
async function carregarLotes() {
  const lista = document.getElementById("filtro-lote");
  const produtoId = document.getElementById("filtro-produto").value;
  let lotes = [];
  if (produtoId !== "") {
    const resposta = await chamarApi("GET", "/api/lotes?produtoId=" + produtoId);
    if (resposta.status === 200) {
      lotes = resposta.dados;
    }
  }
  preencherSelect(lista, "Todos os lotes", lotes, function (lote) {
    return lote.numeroLote;
  });
}

async function filtrar(evento) {
  evento.preventDefault();
  await buscar();
}

async function limparFiltros() {
  document.getElementById("formulario").reset();
  await carregarLotes();
  await buscar();
}

// Monta o endereço só com os filtros preenchidos. Exemplo:
// /api/movimentacoes?produtoId=3&tipo=SAIDA&inicio=2026-11-01&fim=2026-11-30
async function buscar() {
  const filtros = new URLSearchParams();
  acrescentarFiltro(filtros, "produtoId", "filtro-produto");
  acrescentarFiltro(filtros, "loteId", "filtro-lote");
  acrescentarFiltro(filtros, "tipo", "filtro-tipo");
  acrescentarFiltro(filtros, "inicio", "filtro-inicio");
  acrescentarFiltro(filtros, "fim", "filtro-fim");

  let caminho = "/api/movimentacoes";
  if (filtros.toString() !== "") {
    caminho = caminho + "?" + filtros.toString();
  }
  const resposta = await chamarApi("GET", caminho);
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  esconderMensagem();

  const tabela = document.getElementById("movimentacoes");
  tabela.replaceChildren();
  for (const movimentacao of resposta.dados) {
    tabela.appendChild(criarLinhaDeMovimentacao(movimentacao));
  }
  const quantas = resposta.dados.length;
  document.getElementById("total").textContent =
    quantas === 1 ? "1 movimentação encontrada." : quantas + " movimentações encontradas.";
}

function acrescentarFiltro(filtros, nome, idDoCampo) {
  const valor = document.getElementById(idDoCampo).value;
  if (valor !== "") {
    filtros.append(nome, valor);
  }
}

iniciar();

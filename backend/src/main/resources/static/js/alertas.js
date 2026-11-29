// Painel de alertas: dois olham a validade dos lotes, dois olham o saldo dos produtos.
// Quem calcula é a API (GET /api/alertas); esta tela só desenha as quatro tabelas.

async function iniciar() {
  const usuario = await exigirLogin();
  if (usuario === null) {
    return;
  }
  montarMenu(usuario);

  const resposta = await chamarApi("GET", "/api/alertas");
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  const alertas = resposta.dados;
  desenharLotes("vencidos", alertas.lotesVencidos);
  desenharLotes("a-vencer", alertas.lotesAVencer);
  desenharProdutos("esgotados", alertas.produtosEsgotados);
  desenharProdutos("perto-de-esgotar", alertas.produtosPertoDeEsgotar);
}

function desenharLotes(nome, lotes) {
  const tabela = document.getElementById(nome);
  for (const lote of lotes) {
    const linha = document.createElement("tr");
    criarCelula(linha, lote.produtoNome);
    criarCelula(linha, lote.numeroLote);
    criarCelula(linha, formatarData(lote.dataValidade));
    criarCelula(linha, lote.quantidadeAtual);
    tabela.appendChild(linha);
  }
  fecharTabela(nome, tabela, lotes.length);
}

function desenharProdutos(nome, produtos) {
  const tabela = document.getElementById(nome);
  for (const produto of produtos) {
    const linha = document.createElement("tr");
    criarCelula(linha, produto.codigoInterno);
    criarCelula(linha, produto.nome);
    criarCelula(linha, produto.saldo + " " + produto.unidadeMedida);
    criarCelula(linha, produto.estoqueMinimo);
    tabela.appendChild(linha);
  }
  fecharTabela(nome, tabela, produtos.length);
}

// Põe a contagem ao lado do título e, se a lista veio vazia, uma linha dizendo isso.
function fecharTabela(nome, tabela, quantos) {
  document.getElementById("total-" + nome).textContent = quantos;
  if (quantos === 0) {
    const linha = document.createElement("tr");
    criarCelula(linha, "Nenhum alerta deste tipo.").colSpan = 4;
    tabela.appendChild(linha);
  }
}

iniciar();

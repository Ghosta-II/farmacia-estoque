// Tela de entrada e saída: chegada de lote novo, entrada em lote que já existe,
// saída para um setor e estorno. Embaixo, as últimas movimentações.

const PERFIS_QUE_CADASTRAM_LOTE = ["FARMACEUTICO", "FARMACEUTICO_RT"];
const QUANTAS_MOSTRAR = 10;

// Preenchido ao abrir a tela: só o Farmacêutico RT estorna.
let podeEstornar = false;

async function iniciar() {
  const usuario = await exigirLogin();
  if (usuario === null) {
    return;
  }
  montarMenu(usuario);

  podeEstornar = usuario.perfil === "FARMACEUTICO_RT";
  if (PERFIS_QUE_CADASTRAM_LOTE.includes(usuario.perfil)) {
    document.getElementById("cartao-lote-novo").classList.remove("d-none");
  }
  document.getElementById("formulario-lote").addEventListener("submit", registrarLoteNovo);
  document.getElementById("formulario-entrada").addEventListener("submit", registrarEntrada);
  document.getElementById("formulario-saida").addEventListener("submit", registrarSaida);
  document.getElementById("entrada-produto").addEventListener("change", carregarLotesDaEntrada);

  await carregarProdutos();
  await carregarLotesDaEntrada();
  await carregarUltimas();
}

// Enche as três listas de produto (uma em cada formulário) com os produtos ativos.
async function carregarProdutos() {
  const resposta = await chamarApi("GET", "/api/produtos?ativo=true");
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  for (const id of ["lote-produto", "entrada-produto", "saida-produto"]) {
    const lista = document.getElementById(id);
    preencherSelect(lista, "Escolha o produto", resposta.dados, textoDoProduto);
  }
}

function textoDoProduto(produto) {
  return produto.nome + " (" + produto.codigoInterno + ")";
}

// Quando o produto da entrada muda, a lista de lotes passa a mostrar os lotes ativos dele.
async function carregarLotesDaEntrada() {
  const lista = document.getElementById("entrada-lote");
  const produtoId = document.getElementById("entrada-produto").value;
  if (produtoId === "") {
    preencherSelect(lista, "Escolha o produto primeiro", [], textoDoLote);
    return;
  }
  const resposta = await chamarApi("GET", "/api/lotes?produtoId=" + produtoId);
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  const ativos = resposta.dados.filter(function (lote) {
    return lote.ativo;
  });
  preencherSelect(lista, "Escolha o lote", ativos, textoDoLote);
}

function textoDoLote(lote) {
  const validade = formatarData(lote.dataValidade);
  return lote.numeroLote + " (validade " + validade + ", saldo " + lote.quantidadeAtual + ")";
}

// Lote novo: a API cria o lote e já registra a entrada da quantidade inicial.
async function registrarLoteNovo(evento) {
  evento.preventDefault();
  const pedido = {
    produtoId: Number(document.getElementById("lote-produto").value),
    numeroLote: document.getElementById("lote-numero").value,
    fabricante: document.getElementById("lote-fabricante").value,
    dataValidade: document.getElementById("lote-validade").value,
    quantidadeInicial: Number(document.getElementById("lote-quantidade").value),
  };
  const resposta = await chamarApi("POST", "/api/lotes", pedido);
  if (resposta.status !== 201) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  const lote = resposta.dados;
  mostrarMensagem(
    "success",
    "Lote " + lote.numeroLote + " de " + lote.produtoNome + " registrado com "
      + lote.quantidadeAtual + " unidades."
  );
  document.getElementById("formulario-lote").reset();
  await carregarLotesDaEntrada();
  await carregarUltimas();
}

async function registrarEntrada(evento) {
  evento.preventDefault();
  const pedido = {
    loteId: Number(document.getElementById("entrada-lote").value),
    quantidade: Number(document.getElementById("entrada-quantidade").value),
  };
  const resposta = await chamarApi("POST", "/api/movimentacoes/entradas", pedido);
  if (resposta.status !== 201) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  const entrada = resposta.dados;
  mostrarMensagem(
    "success",
    "Entrada de " + entrada.quantidade + " no lote " + entrada.numeroLote + " registrada."
  );
  document.getElementById("formulario-entrada").reset();
  await carregarLotesDaEntrada();
  await carregarUltimas();
}

// Saída: a API devolve uma movimentação para cada lote usado (regra FEFO).
async function registrarSaida(evento) {
  evento.preventDefault();
  const pedido = {
    produtoId: Number(document.getElementById("saida-produto").value),
    quantidade: Number(document.getElementById("saida-quantidade").value),
    setorDestino: document.getElementById("saida-setor").value,
  };
  const resposta = await chamarApi("POST", "/api/movimentacoes/saidas", pedido);
  if (resposta.status !== 201) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  const partes = [];
  for (const saida of resposta.dados) {
    partes.push(saida.quantidade + " do lote " + saida.numeroLote);
  }
  mostrarMensagem("success", "Saída registrada: " + partes.join(", ") + ".");
  document.getElementById("formulario-saida").reset();
  await carregarLotesDaEntrada();
  await carregarUltimas();
}

// Mostra as movimentações mais novas. A última coluna diz se a linha já foi estornada
// ou, para o Farmacêutico RT, traz o botão Estornar.
async function carregarUltimas() {
  const resposta = await chamarApi("GET", "/api/movimentacoes");
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }

  // Cada estorno aponta para a movimentação que ele corrigiu: junta os números das já estornadas.
  const estornadas = [];
  for (const movimentacao of resposta.dados) {
    if (movimentacao.movimentacaoOrigemId !== null) {
      estornadas.push(movimentacao.movimentacaoOrigemId);
    }
  }

  const tabela = document.getElementById("movimentacoes");
  tabela.replaceChildren();
  for (const movimentacao of resposta.dados.slice(0, QUANTAS_MOSTRAR)) {
    const linha = criarLinhaDeMovimentacao(movimentacao);
    const ultima = criarCelula(linha, "");
    if (estornadas.includes(movimentacao.id)) {
      ultima.textContent = "Estornada";
    } else if (podeEstornar && movimentacao.tipo !== "ESTORNO") {
      ultima.appendChild(
        criarBotao("Estornar", "btn-outline-danger", function () {
          estornar(movimentacao);
        })
      );
    }
    tabela.appendChild(linha);
  }
}

async function estornar(movimentacao) {
  const motivo = window.prompt("Motivo do estorno da movimentação nº " + movimentacao.id + ":");
  if (motivo === null || motivo.trim() === "") {
    return;
  }
  const caminho = "/api/movimentacoes/" + movimentacao.id + "/estornos";
  const resposta = await chamarApi("POST", caminho, { motivo: motivo });
  if (resposta.status !== 201) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  mostrarMensagem("success", "Movimentação nº " + movimentacao.id + " estornada.");
  await carregarLotesDaEntrada();
  await carregarUltimas();
}

iniciar();

// Tela de produtos: lista, cadastra, altera e desativa produtos e mostra os lotes de cada um.

const PERFIS_QUE_CADASTRAM = ["FARMACEUTICO", "FARMACEUTICO_RT"];
const NOME_DA_CATEGORIA = { MEDICAMENTO: "Medicamento", INSUMO: "Insumo" };
const CAMPOS_DE_TEXTO = [
  "codigoInterno",
  "nome",
  "categoria",
  "formaApresentacao",
  "concentracao",
  "unidadeMedida",
];

// Preenchido ao abrir a tela, pelo perfil de quem entrou.
let podeCadastrar = false;
// null: o formulário cadastra um produto novo. Com um id: altera aquele produto.
let idEmAlteracao = null;

async function iniciar() {
  const usuario = await exigirLogin();
  if (usuario === null) {
    return;
  }
  montarMenu(usuario);

  podeCadastrar = PERFIS_QUE_CADASTRAM.includes(usuario.perfil);
  if (podeCadastrar) {
    document.getElementById("cartao-formulario").classList.remove("d-none");
  }
  document.getElementById("formulario").addEventListener("submit", salvar);
  document.getElementById("cancelar").addEventListener("click", limparFormulario);

  await carregarProdutos();
}

// Busca os produtos na API e redesenha a tabela inteira.
async function carregarProdutos() {
  const resposta = await chamarApi("GET", "/api/produtos");
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }

  const tabela = document.getElementById("produtos");
  tabela.replaceChildren();
  for (const produto of resposta.dados) {
    const linha = document.createElement("tr");
    criarCelula(linha, produto.codigoInterno);
    criarCelula(linha, produto.nome);
    criarCelula(linha, NOME_DA_CATEGORIA[produto.categoria]);
    criarCelula(linha, produto.formaApresentacao);
    criarCelula(linha, produto.concentracao === null ? "-" : produto.concentracao);
    criarCelula(linha, produto.unidadeMedida);
    criarCelula(linha, produto.estoqueMinimo);
    criarCelula(linha, produto.ativo ? "Ativo" : "Inativo");

    const acoes = criarCelula(linha, "");
    acoes.appendChild(
      criarBotao("Lotes", "btn-outline-primary me-1", function () {
        mostrarLotes(produto);
      })
    );
    if (podeCadastrar && produto.ativo) {
      acoes.appendChild(
        criarBotao("Alterar", "btn-outline-secondary me-1", function () {
          prepararAlteracao(produto);
        })
      );
      acoes.appendChild(
        criarBotao("Desativar", "btn-outline-danger", function () {
          desativar(produto);
        })
      );
    }
    tabela.appendChild(linha);
  }
}

// Manda o formulário para a API: POST para produto novo, PUT para alteração.
async function salvar(evento) {
  evento.preventDefault();

  const pedido = {};
  for (const campo of CAMPOS_DE_TEXTO) {
    pedido[campo] = document.getElementById(campo).value;
  }
  pedido.estoqueMinimo = Number(document.getElementById("estoqueMinimo").value);

  let resposta;
  if (idEmAlteracao === null) {
    resposta = await chamarApi("POST", "/api/produtos", pedido);
  } else {
    resposta = await chamarApi("PUT", "/api/produtos/" + idEmAlteracao, pedido);
  }

  if (resposta.status === 200 || resposta.status === 201) {
    mostrarMensagem("success", "Produto " + resposta.dados.nome + " salvo.");
    limparFormulario();
    await carregarProdutos();
  } else {
    mostrarMensagem("danger", textoDoErro(resposta));
  }
}

// Copia os dados do produto para o formulário e passa o formulário para o modo de alteração.
function prepararAlteracao(produto) {
  for (const campo of CAMPOS_DE_TEXTO) {
    document.getElementById(campo).value = produto[campo] === null ? "" : produto[campo];
  }
  document.getElementById("estoqueMinimo").value = produto.estoqueMinimo;
  idEmAlteracao = produto.id;
  document.getElementById("titulo-formulario").textContent = "Alterar produto " + produto.nome;
  document.getElementById("cartao-formulario").scrollIntoView();
}

function limparFormulario() {
  document.getElementById("formulario").reset();
  idEmAlteracao = null;
  document.getElementById("titulo-formulario").textContent = "Novo produto";
}

async function desativar(produto) {
  if (!window.confirm("Desativar o produto " + produto.nome + "?")) {
    return;
  }
  const resposta = await chamarApi("DELETE", "/api/produtos/" + produto.id);
  if (resposta.status === 204) {
    mostrarMensagem("success", "Produto " + produto.nome + " desativado.");
    await carregarProdutos();
  } else {
    mostrarMensagem("danger", textoDoErro(resposta));
  }
}

// Busca os lotes do produto e mostra na tabela de baixo, do que vence primeiro para o último.
async function mostrarLotes(produto) {
  const resposta = await chamarApi("GET", "/api/lotes?produtoId=" + produto.id);
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }

  const hoje = hojeNoFormatoDaApi();
  const tabela = document.getElementById("lotes");
  tabela.replaceChildren();
  for (const lote of resposta.dados) {
    const linha = document.createElement("tr");
    criarCelula(linha, lote.numeroLote);
    criarCelula(linha, lote.fabricante);
    // A validade é o último dia válido: o lote só está vencido a partir do dia seguinte.
    const vencido = lote.dataValidade < hoje;
    criarCelula(linha, formatarData(lote.dataValidade) + (vencido ? " (vencido)" : ""));
    criarCelula(linha, lote.quantidadeAtual);
    criarCelula(linha, formatarDataHora(lote.dataEntrada));
    criarCelula(linha, lote.ativo ? "Ativo" : "Inativo");
    if (vencido) {
      linha.classList.add("table-danger");
    }
    tabela.appendChild(linha);
  }
  if (resposta.dados.length === 0) {
    const linha = document.createElement("tr");
    criarCelula(linha, "Nenhum lote cadastrado para este produto.").colSpan = 6;
    tabela.appendChild(linha);
  }

  document.getElementById("titulo-lotes").textContent = "Lotes de " + produto.nome;
  const cartao = document.getElementById("cartao-lotes");
  cartao.classList.remove("d-none");
  cartao.scrollIntoView();
}

iniciar();

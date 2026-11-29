// O que todas as telas usam: guardar o token, chamar a API, conferir o login e montar o menu.

// O token fica guardado na aba do navegador (sessionStorage) e some quando a aba fecha.
// Ele nunca vai em cookie: viaja só no cabeçalho Authorization de cada pedido.
const CHAVE_DO_TOKEN = "farmacia.token";

const NOME_DO_PERFIL = {
  AUXILIAR: "Auxiliar",
  FARMACEUTICO: "Farmacêutico",
  FARMACEUTICO_RT: "Farmacêutico RT",
  ADMINISTRADOR: "Administrador",
};

const NOME_DO_TIPO = { ENTRADA: "Entrada", SAIDA: "Saída", ESTORNO: "Estorno" };

const TODOS_OS_PERFIS = ["AUXILIAR", "FARMACEUTICO", "FARMACEUTICO_RT", "ADMINISTRADOR"];
const PERFIS_DO_ESTOQUE = ["AUXILIAR", "FARMACEUTICO", "FARMACEUTICO_RT"];

// As telas que aparecem no menu e os perfis que enxergam cada uma.
// Esconder o link é só conforto: quem barra de verdade é a API, que responde 403.
const TELAS = [
  { nome: "Início", arquivo: "inicio.html", perfis: TODOS_OS_PERFIS },
  { nome: "Produtos", arquivo: "produtos.html", perfis: PERFIS_DO_ESTOQUE },
  { nome: "Entrada e saída", arquivo: "movimentacoes.html", perfis: PERFIS_DO_ESTOQUE },
  { nome: "Alertas", arquivo: "alertas.html", perfis: PERFIS_DO_ESTOQUE },
  { nome: "Histórico", arquivo: "historico.html", perfis: PERFIS_DO_ESTOQUE },
  { nome: "Usuários", arquivo: "usuarios.html", perfis: ["FARMACEUTICO_RT", "ADMINISTRADOR"] },
];

function guardarToken(token) {
  sessionStorage.setItem(CHAVE_DO_TOKEN, token);
}

function lerToken() {
  return sessionStorage.getItem(CHAVE_DO_TOKEN);
}

function esquecerToken() {
  sessionStorage.removeItem(CHAVE_DO_TOKEN);
}

function sair() {
  esquecerToken();
  window.location.href = "index.html";
}

// Faz um pedido à API. Se houver token guardado, ele vai no cabeçalho Authorization.
// Devolve o código da resposta (200, 400, 403...) e os dados que vieram no corpo.
// Status 0 quer dizer que não deu para falar com o servidor.
async function chamarApi(metodo, caminho, corpo) {
  const opcoes = { method: metodo, headers: {} };
  const token = lerToken();
  if (token) {
    opcoes.headers["Authorization"] = "Bearer " + token;
  }
  if (corpo !== undefined) {
    opcoes.headers["Content-Type"] = "application/json";
    opcoes.body = JSON.stringify(corpo);
  }
  try {
    const resposta = await fetch(caminho, opcoes);
    const texto = await resposta.text();
    const dados = texto === "" ? null : JSON.parse(texto);
    return { status: resposta.status, dados: dados };
  } catch (falha) {
    return { status: 0, dados: null };
  }
}

// Toda tela, menos a de login, começa por aqui: sem token válido, volta para o login.
// Devolve quem está logado: { login, perfil }.
async function exigirLogin() {
  if (lerToken() === null) {
    sair();
    return null;
  }
  const resposta = await chamarApi("GET", "/api/eu");
  if (resposta.status !== 200) {
    sair();
    return null;
  }
  return resposta.dados;
}

// Monta a barra do topo dentro de <nav id="menu">: os links do perfil, quem entrou e o botão Sair.
function montarMenu(usuario) {
  const menu = document.getElementById("menu");
  menu.className = "navbar navbar-expand bg-primary mb-4";
  menu.setAttribute("data-bs-theme", "dark");

  const caixa = criarElemento("div", "container", "");
  caixa.appendChild(criarElemento("span", "navbar-brand", "Farmácia hospitalar"));

  const links = criarElemento("div", "navbar-nav me-auto", "");
  for (const tela of TELAS) {
    if (tela.perfis.includes(usuario.perfil)) {
      const link = criarElemento("a", "nav-link", tela.nome);
      link.href = tela.arquivo;
      if (window.location.pathname.endsWith(tela.arquivo)) {
        link.classList.add("active");
      }
      links.appendChild(link);
    }
  }
  caixa.appendChild(links);

  const quemEntrou = usuario.login + " (" + NOME_DO_PERFIL[usuario.perfil] + ")";
  caixa.appendChild(criarElemento("span", "navbar-text me-3", quemEntrou));

  const botaoSair = criarElemento("button", "btn btn-outline-light btn-sm", "Sair");
  botaoSair.type = "button";
  botaoSair.addEventListener("click", sair);
  caixa.appendChild(botaoSair);

  menu.appendChild(caixa);
}

// Cria um elemento da página com as classes do Bootstrap e o texto dados.
// O texto entra por textContent: o navegador mostra como texto, nunca executa como HTML.
function criarElemento(tipo, classes, texto) {
  const elemento = document.createElement(tipo);
  elemento.className = classes;
  elemento.textContent = texto;
  return elemento;
}

// Cria um botão pequeno que chama a função dada quando é clicado.
function criarBotao(texto, classes, aoClicar) {
  const botao = criarElemento("button", "btn btn-sm " + classes, texto);
  botao.type = "button";
  botao.addEventListener("click", aoClicar);
  return botao;
}

// Acrescenta uma célula de texto no fim de uma linha de tabela e devolve a célula.
function criarCelula(linha, texto) {
  const celula = criarElemento("td", "", texto);
  linha.appendChild(celula);
  return celula;
}

// Mostra um aviso dentro de <div id="mensagem">. O tipo é "success" (verde) ou "danger" (vermelho).
function mostrarMensagem(tipo, texto) {
  const mensagem = document.getElementById("mensagem");
  mensagem.className = "alert alert-" + tipo;
  mensagem.textContent = texto;
  // O aviso fica no topo: se a pessoa estiver mais embaixo, a página sobe até ele.
  mensagem.scrollIntoView({ block: "nearest" });
}

function esconderMensagem() {
  document.getElementById("mensagem").className = "d-none";
}

// Transforma a resposta de erro da API em uma frase para mostrar na tela.
// Quando a API manda a mensagem dela (400, 404 e 409), é essa que aparece.
function textoDoErro(resposta) {
  if (resposta.dados !== null && resposta.dados.mensagem) {
    return resposta.dados.mensagem;
  }
  if (resposta.status === 401) {
    return "Seu login venceu. Saia e entre de novo.";
  }
  if (resposta.status === 403) {
    return "Seu perfil não tem permissão para isso.";
  }
  if (resposta.status === 0) {
    return "Não foi possível falar com o servidor.";
  }
  return "Algo deu errado (código " + resposta.status + ").";
}

// A API manda as datas como 2026-11-29 e as datas com hora como 2026-11-29T14:30:00.
// Estas funções só mudam a ordem para mostrar: 29/11/2026 e 29/11/2026 14:30.
function formatarData(data) {
  const partes = data.substring(0, 10).split("-");
  return partes[2] + "/" + partes[1] + "/" + partes[0];
}

function formatarDataHora(dataHora) {
  return formatarData(dataHora) + " " + dataHora.substring(11, 16);
}

// O dia de hoje no mesmo formato da API (2026-11-29), para comparar com as validades.
function hojeNoFormatoDaApi() {
  const agora = new Date();
  const mes = String(agora.getMonth() + 1).padStart(2, "0");
  const dia = String(agora.getDate()).padStart(2, "0");
  return agora.getFullYear() + "-" + mes + "-" + dia;
}

// Enche um <select> com uma opção para cada item da lista (o valor da opção é o id do item).
// A primeira opção fica sem valor: serve de "escolha um" ou de "todos".
// textoDoItem é uma função que recebe o item e devolve o texto que aparece na opção.
function preencherSelect(select, textoDaPrimeira, itens, textoDoItem) {
  select.replaceChildren();
  const primeira = criarElemento("option", "", textoDaPrimeira);
  primeira.value = "";
  select.appendChild(primeira);
  for (const item of itens) {
    const opcao = criarElemento("option", "", textoDoItem(item));
    opcao.value = item.id;
    select.appendChild(opcao);
  }
}

// Monta a linha de tabela de uma movimentação. É a mesma na tela de entrada e saída e no histórico.
// Colunas: número, data, tipo, produto, lote, quantidade, detalhe e quem registrou.
function criarLinhaDeMovimentacao(movimentacao) {
  const linha = document.createElement("tr");
  criarCelula(linha, movimentacao.id);
  criarCelula(linha, formatarDataHora(movimentacao.registradoEm));
  criarCelula(linha, NOME_DO_TIPO[movimentacao.tipo]);
  criarCelula(linha, movimentacao.produtoNome);
  criarCelula(linha, movimentacao.numeroLote);
  criarCelula(linha, movimentacao.quantidade);

  // O detalhe muda com o tipo: a saída tem setor de destino; o estorno tem origem e motivo.
  let detalhe = "-";
  if (movimentacao.tipo === "SAIDA") {
    detalhe = "Para " + movimentacao.setorDestino;
  } else if (movimentacao.tipo === "ESTORNO") {
    detalhe = "Estorno da nº " + movimentacao.movimentacaoOrigemId + ": " + movimentacao.motivo;
  }
  criarCelula(linha, detalhe);
  criarCelula(linha, movimentacao.registradoPorNome);
  return linha;
}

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

const TODOS_OS_PERFIS = ["AUXILIAR", "FARMACEUTICO", "FARMACEUTICO_RT", "ADMINISTRADOR"];

// As telas que aparecem no menu e os perfis que enxergam cada uma.
// Esconder o link é só conforto: quem barra de verdade é a API, que responde 403.
const TELAS = [
  { nome: "Início", arquivo: "inicio.html", perfis: TODOS_OS_PERFIS },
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

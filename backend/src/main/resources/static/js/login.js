// Tela de login: manda login e senha para a API e guarda o token que volta.

const formulario = document.getElementById("formulario");
const erro = document.getElementById("erro");

// Quem abre a tela de login começa sem token (um token vencido atrapalharia o pedido).
esquecerToken();

formulario.addEventListener("submit", async function (evento) {
  // Sem isto o navegador recarregaria a página ao enviar o formulário.
  evento.preventDefault();
  erro.classList.add("d-none");

  const pedido = {
    login: document.getElementById("login").value,
    senha: document.getElementById("senha").value,
  };
  const resposta = await chamarApi("POST", "/api/login", pedido);

  if (resposta.status === 200) {
    guardarToken(resposta.dados.token);
    window.location.href = "inicio.html";
  } else if (resposta.status === 401) {
    mostrarErro("Login ou senha incorretos.");
  } else {
    mostrarErro("Não foi possível falar com o servidor. Tente de novo.");
  }
});

function mostrarErro(mensagem) {
  erro.textContent = mensagem;
  erro.classList.remove("d-none");
}

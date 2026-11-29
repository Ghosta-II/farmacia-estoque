// Tela de usuários: cria, altera, desativa e reativa contas e troca senhas.
// Só o Farmacêutico RT e o Administrador usam: para os outros perfis a API responde 403.

// null: o formulário cria uma conta nova. Com um id: altera aquela conta.
let idEmAlteracao = null;

async function iniciar() {
  const usuario = await exigirLogin();
  if (usuario === null) {
    return;
  }
  montarMenu(usuario);

  document.getElementById("formulario").addEventListener("submit", salvar);
  document.getElementById("cancelar").addEventListener("click", limparFormulario);
  await carregarUsuarios();
}

async function carregarUsuarios() {
  const resposta = await chamarApi("GET", "/api/usuarios");
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }

  const tabela = document.getElementById("usuarios");
  tabela.replaceChildren();
  for (const conta of resposta.dados) {
    const linha = document.createElement("tr");
    criarCelula(linha, conta.nomeCompleto);
    criarCelula(linha, conta.login);
    criarCelula(linha, NOME_DO_PERFIL[conta.perfil]);
    criarCelula(linha, conta.ativo ? "Ativa" : "Inativa");
    criarCelula(linha, formatarDataHora(conta.criadoEm));

    const acoes = criarCelula(linha, "");
    acoes.appendChild(
      criarBotao("Alterar", "btn-outline-secondary me-1", function () {
        prepararAlteracao(conta);
      })
    );
    if (conta.ativo) {
      acoes.appendChild(
        criarBotao("Desativar", "btn-outline-danger", function () {
          desativar(conta);
        })
      );
    } else {
      acoes.appendChild(
        criarBotao("Reativar", "btn-outline-success", function () {
          reativar(conta);
        })
      );
    }
    tabela.appendChild(linha);
  }
}

async function salvar(evento) {
  evento.preventDefault();
  if (idEmAlteracao === null) {
    await criarConta();
  } else {
    await alterarConta();
  }
}

async function criarConta() {
  const pedido = {
    nomeCompleto: document.getElementById("nomeCompleto").value,
    login: document.getElementById("login").value,
    senha: document.getElementById("senha").value,
    perfil: document.getElementById("perfil").value,
  };
  const resposta = await chamarApi("POST", "/api/usuarios", pedido);
  if (resposta.status !== 201) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  mostrarMensagem("success", "Conta " + resposta.dados.login + " criada.");
  limparFormulario();
  await carregarUsuarios();
}

// Alteração: nome e perfil vão num pedido; a senha, só se foi digitada, vai em outro.
// O login não muda depois de criado.
async function alterarConta() {
  const dados = {
    nomeCompleto: document.getElementById("nomeCompleto").value,
    perfil: document.getElementById("perfil").value,
  };
  const resposta = await chamarApi("PUT", "/api/usuarios/" + idEmAlteracao, dados);
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }

  const senha = document.getElementById("senha").value;
  if (senha !== "") {
    const caminho = "/api/usuarios/" + idEmAlteracao + "/senha";
    const respostaDaSenha = await chamarApi("PUT", caminho, { senha: senha });
    if (respostaDaSenha.status !== 204) {
      mostrarMensagem("danger", textoDoErro(respostaDaSenha));
      return;
    }
  }

  mostrarMensagem("success", "Conta " + resposta.dados.login + " alterada.");
  limparFormulario();
  await carregarUsuarios();
}

// Passa o formulário para o modo de alteração: login travado e senha opcional.
function prepararAlteracao(conta) {
  document.getElementById("nomeCompleto").value = conta.nomeCompleto;
  document.getElementById("login").value = conta.login;
  document.getElementById("login").disabled = true;
  document.getElementById("perfil").value = conta.perfil;
  document.getElementById("senha").value = "";
  document.getElementById("senha").required = false;
  document.getElementById("rotulo-senha").textContent = "Nova senha (vazio: não muda)";
  idEmAlteracao = conta.id;
  document.getElementById("titulo-formulario").textContent = "Alterar conta " + conta.login;
  document.getElementById("formulario").scrollIntoView();
}

function limparFormulario() {
  document.getElementById("formulario").reset();
  document.getElementById("login").disabled = false;
  document.getElementById("senha").required = true;
  document.getElementById("rotulo-senha").textContent = "Senha";
  idEmAlteracao = null;
  document.getElementById("titulo-formulario").textContent = "Nova conta";
}

async function desativar(conta) {
  if (!window.confirm("Desativar a conta " + conta.login + "?")) {
    return;
  }
  const resposta = await chamarApi("DELETE", "/api/usuarios/" + conta.id);
  if (resposta.status !== 204) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  mostrarMensagem("success", "Conta " + conta.login + " desativada.");
  await carregarUsuarios();
}

async function reativar(conta) {
  const resposta = await chamarApi("POST", "/api/usuarios/" + conta.id + "/reativacao");
  if (resposta.status !== 200) {
    mostrarMensagem("danger", textoDoErro(resposta));
    return;
  }
  mostrarMensagem("success", "Conta " + conta.login + " reativada.");
  await carregarUsuarios();
}

iniciar();

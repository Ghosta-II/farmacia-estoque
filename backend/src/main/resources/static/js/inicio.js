// Tela de início: confere o login, monta o menu e mostra quem entrou.

async function iniciar() {
  const usuario = await exigirLogin();
  if (usuario === null) {
    return;
  }
  montarMenu(usuario);
  document.getElementById("login").textContent = usuario.login;
  document.getElementById("perfil").textContent = NOME_DO_PERFIL[usuario.perfil];
}

iniciar();

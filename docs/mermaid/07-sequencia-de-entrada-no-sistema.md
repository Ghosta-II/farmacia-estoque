sequenceDiagram
    actor Usuario as Usuário
    participant Tela as Tela de login (login.js)
    participant LC as LoginController
    participant LS as LoginService
    participant UR as UsuarioRepository
    participant PE as PasswordEncoder
    participant JE as JwtEncoder
    participant BD as PostgreSQL

    Tela->>Tela: esquecerToken() ao abrir a tela
    Usuario->>Tela: informa login e senha e clica em Entrar
    Tela->>LC: POST /api/login com login e senha
    Note over Tela,LC: rota pública, a camada de segurança não exige token
    LC->>LS: entrar(login, senha)
    LS->>UR: findByLogin(login.strip())
    UR->>BD: busca a conta pelo login
    BD-->>UR: linha da tabela usuario ou nenhuma
    UR-->>LS: Optional com o Usuario ou vazio
    alt login não encontrado
        LS-->>LC: Optional.empty()
    else conta inativa
        LS->>LS: usuario.podeEntrar() devolve false
        LS-->>LC: Optional.empty()
    else senha incorreta
        LS->>LS: usuario.podeEntrar() devolve true
        LS->>PE: matches(senha, usuario.getSenhaHash())
        PE-->>LS: false
        LS-->>LC: Optional.empty()
    else credenciais válidas
        LS->>LS: usuario.podeEntrar() devolve true
        LS->>PE: matches(senha, usuario.getSenhaHash())
        PE-->>LS: true
        LS->>LS: gerarToken(usuario) com subject igual ao login, scope igual ao perfil e validade de 8 horas
        LS->>JE: encode(JwtEncoderParameters.from(dados))
        JE-->>LS: Jwt assinado com HS256
        LS-->>LC: Optional com getTokenValue()
    end
    alt Optional vazio
        LC-->>Tela: 401 Unauthorized sem corpo
        Tela-->>Usuario: mostra "Login ou senha incorretos."
    else token presente
        LC-->>Tela: 200 OK com LoginResponse
        Tela->>Tela: guardarToken(token) no sessionStorage
        Tela-->>Usuario: abre a tela Início
    end

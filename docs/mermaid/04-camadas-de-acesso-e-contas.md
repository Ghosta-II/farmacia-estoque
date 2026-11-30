classDiagram
    direction LR

    class LoginController {
        <<RestController>>
        -loginService: LoginService
        +entrar(pedido) ResponseEntity~LoginResponse~
        +eu(token) UsuarioLogadoResponse
    }

    class UsuarioController {
        <<RestController>>
        -usuarioService: UsuarioService
        +cadastrar(request) UsuarioResponse
        +listar() List~UsuarioResponse~
        +buscarPorId(id) UsuarioResponse
        +alterar(id, request) UsuarioResponse
        +trocarSenha(id, request) void
        +desativar(id, principal) void
        +reativar(id) UsuarioResponse
    }

    class LoginService {
        <<Service>>
        -HORAS_DE_VALIDADE: long$
        -usuarios: UsuarioRepository
        -passwordEncoder: PasswordEncoder
        -jwtEncoder: JwtEncoder
        +entrar(login, senha) Optional~String~
        -gerarToken(usuario) String
    }

    class UsuarioService {
        <<Service>>
        -usuarios: UsuarioRepository
        -passwordEncoder: PasswordEncoder
        +cadastrar(dados) UsuarioResponse
        +listar() List~UsuarioResponse~
        +buscarPorId(id) UsuarioResponse
        +alterar(id, dados) UsuarioResponse
        +trocarSenha(id, dados) void
        +desativar(id, loginDeQuemPediu) void
        +reativar(id) UsuarioResponse
    }

    class UsuarioRepository {
        <<interface>>
        +findByLogin(login) Optional~Usuario~
        +existsByLogin(login) boolean
        +findAllByOrderByNomeCompletoAsc() List~Usuario~
    }

    class SegurancaConfig {
        <<Configuration>>
        ~regrasDeAcesso(http) SecurityFilterChain
        ~passwordEncoder() PasswordEncoder
        ~jwtEncoder(segredo) JwtEncoder
        ~jwtDecoder(segredo) JwtDecoder
    }

    class PasswordEncoder {
        <<interface>>
        +encode(rawPassword) String
        +matches(rawPassword, encodedPassword) boolean
    }

    class JwtEncoder {
        <<interface>>
        +encode(parameters) Jwt
    }

    class JwtDecoder {
        <<interface>>
        +decode(token) Jwt
    }

    LoginController --> LoginService
    UsuarioController --> UsuarioService
    LoginService --> UsuarioRepository
    LoginService --> PasswordEncoder : confere a senha
    LoginService --> JwtEncoder : assina o token
    UsuarioService --> UsuarioRepository
    UsuarioService --> PasswordEncoder : gera o hash da senha
    SegurancaConfig ..> PasswordEncoder : cria BCryptPasswordEncoder
    SegurancaConfig ..> JwtEncoder : cria NimbusJwtEncoder com HS256
    SegurancaConfig ..> JwtDecoder : cria NimbusJwtDecoder com HS256

flowchart TB
    subgraph Navegador["Navegador do usuário (View do MVC)"]
        direction TB
        Telas["Telas estáticas<br/>index.html, inicio.html, produtos.html, movimentacoes.html, alertas.html, historico.html e usuarios.html"]
        Scripts["JavaScript puro<br/>app.js e um script por tela, com o CSS do Bootstrap 5.3.9"]
    end

    subgraph Aplicacao["Aplicação Spring Boot, pacote br.edu.farmacia"]
        direction TB
        Seguranca["Filtro do Spring Security<br/>confere o token JWT e o perfil exigido por rota"]
        Controller["Pacote controller (Controller do MVC)<br/>AlertaController, HistoricoController, LoginController, LoteController, MovimentacaoController, ProdutoController e UsuarioController"]
        Service["Pacote service<br/>AlertaService, HistoricoService, LoginService, LoteService, MovimentacaoService, ProdutoService, UsuarioService e RegraFefo"]
        Entity["Pacote entity (Model do MVC)<br/>Produto, Lote, Usuario e MovimentacaoEstoque, com os enums Perfil, Categoria e TipoMovimentacao"]
        Repository["Pacote repository<br/>LoteRepository, MovimentacaoEstoqueRepository, ProdutoRepository e UsuarioRepository, com Spring Data JPA"]
        subgraph Apoio["Pacotes de apoio"]
            direction TB
            Config["Pacote config<br/>SegurancaConfig e SwaggerConfig"]
            Dto["Pacote dto<br/>records de pedido e resposta da API"]
            Excecao["Pacote exception<br/>exceções de negócio e TratadorDeErros"]
        end
    end

    Banco[("PostgreSQL 18<br/>tabelas usuario, produto, lote e movimentacao")]

    Telas -->|"carregam"| Scripts
    Scripts -->|"HTTP com JSON e token no cabeçalho Authorization"| Seguranca
    Seguranca --> Controller
    Controller --> Service
    Service --> Entity
    Service --> Repository
    Repository -->|"JPA com Hibernate"| Banco
    Config -.->|"regras de acesso e chave do token"| Seguranca
    Dto -.->|"formatos de pedido e resposta"| Controller
    Dto -.->|"pedidos recebidos e respostas montadas"| Service
    Excecao -.->|"converte exceções em ErroResponse"| Controller
    Aplicacao -.->|"entrega os arquivos da pasta static"| Navegador

classDiagram
    direction TB

    class ProdutoController {
        <<RestController>>
        -produtoService: ProdutoService
        +cadastrar(request) ProdutoResponse
        +listar(ativo) List~ProdutoResponse~
        +buscarPorId(id) ProdutoResponse
        +alterar(id, request) ProdutoResponse
        +desativar(id) void
    }

    class LoteController {
        <<RestController>>
        -loteService: LoteService
        +cadastrar(request, principal) LoteResponse
        +listar(produtoId) List~LoteResponse~
        +buscarPorId(id) LoteResponse
        +alterar(id, request) LoteResponse
        +desativar(id) void
    }

    class MovimentacaoController {
        <<RestController>>
        -movimentacaoService: MovimentacaoService
        +registrarEntrada(request, principal) MovimentacaoResponse
        +registrarSaida(request, principal) List~MovimentacaoResponse~
        +registrarEstorno(id, request, principal) MovimentacaoResponse
    }

    class HistoricoController {
        <<RestController>>
        -historicoService: HistoricoService
        +listar(produtoId, loteId, tipo, inicio, fim) List~MovimentacaoResponse~
    }

    class AlertaController {
        <<RestController>>
        -alertaService: AlertaService
        +consultar() AlertasResponse
    }

    class ProdutoService {
        <<Service>>
        -produtos: ProdutoRepository
        +cadastrar(dados) ProdutoResponse
        +listar(ativo) List~ProdutoResponse~
        +buscarPorId(id) ProdutoResponse
        +alterar(id, dados) ProdutoResponse
        +desativar(id) void
        -garantirCodigoUnico(codigoInterno, idIgnorado) void
    }

    class LoteService {
        <<Service>>
        -lotes: LoteRepository
        -produtos: ProdutoRepository
        -movimentacaoService: MovimentacaoService
        +cadastrar(dados, loginUsuario) LoteResponse
        +listar(produtoId) List~LoteResponse~
        +buscarPorId(id) LoteResponse
        +alterar(id, dados) LoteResponse
        +desativar(id) void
        -garantirNumeroLoteUnico(produtoId, numeroLote, idIgnorado) void
    }

    class MovimentacaoService {
        <<Service>>
        -movimentacoes: MovimentacaoEstoqueRepository
        -lotes: LoteRepository
        -produtos: ProdutoRepository
        -usuarios: UsuarioRepository
        -regraFefo: RegraFefo
        +registrarEntradaLoteNovo(lote, loginUsuario) MovimentacaoResponse
        +registrarEntrada(dados, loginUsuario) MovimentacaoResponse
        +registrarSaida(dados, loginUsuario) List~MovimentacaoResponse~
        +registrarEstorno(movimentacaoOrigemId, dados, loginUsuario) MovimentacaoResponse
        -executarSaida(dados, loginUsuario, dataReferencia) List~MovimentacaoResponse~
        -executarEstorno(movimentacaoOrigemId, dados, loginUsuario, dataReferencia) MovimentacaoResponse
        -garantirSemEstornoAnterior(movimentacaoOrigemId) void
    }

    class HistoricoService {
        <<Service>>
        -movimentacoes: MovimentacaoEstoqueRepository
        +listar(produtoId, loteId, tipo, inicio, fim) List~MovimentacaoResponse~
    }

    class AlertaService {
        <<Service>>
        -lotes: LoteRepository
        -produtos: ProdutoRepository
        -diasDeAviso: int
        +consultar() AlertasResponse
        ~consultarEm(hoje) AlertasResponse
    }

    class RegraFefo {
        +executarSaida(lotesDoProduto, quantidadeTotal, setorDestino, registradoPor, dataReferencia) List~MovimentacaoEstoque~
    }

    class ProdutoRepository {
        <<interface>>
        +existsByCodigoInterno(codigoInterno) boolean
        +existsByCodigoInternoAndIdNot(codigoInterno, id) boolean
        +findAllByOrderByNomeAsc() List~Produto~
        +findByAtivoOrderByNomeAsc(ativo) List~Produto~
    }

    class LoteRepository {
        <<interface>>
        +findByProdutoId(produtoId) List~Lote~
        +findByProdutoIdOrderByDataValidadeAsc(produtoId) List~Lote~
        +findAllByOrderByDataValidadeAsc() List~Lote~
        +existsByProdutoIdAndNumeroLote(produtoId, numeroLote) boolean
        +existsByProdutoIdAndNumeroLoteAndIdNot(produtoId, numeroLote, id) boolean
    }

    class MovimentacaoEstoqueRepository {
        <<interface>>
        +existsByMovimentacaoOrigemId(movimentacaoOrigemId) boolean
        +findAllByOrderByRegistradoEmDescIdDesc() List~MovimentacaoEstoque~
    }

    class UsuarioRepository {
        <<interface>>
        +findByLogin(login) Optional~Usuario~
        +existsByLogin(login) boolean
        +findAllByOrderByNomeCompletoAsc() List~Usuario~
    }

    ProdutoController --> ProdutoService
    LoteController --> LoteService
    MovimentacaoController --> MovimentacaoService
    HistoricoController --> HistoricoService
    AlertaController --> AlertaService
    ProdutoService --> ProdutoRepository
    LoteService --> LoteRepository
    LoteService --> ProdutoRepository
    LoteService --> MovimentacaoService : grava a entrada inicial
    MovimentacaoService --> MovimentacaoEstoqueRepository
    MovimentacaoService --> LoteRepository
    MovimentacaoService --> ProdutoRepository
    MovimentacaoService --> UsuarioRepository
    MovimentacaoService *-- RegraFefo : cria
    HistoricoService --> MovimentacaoEstoqueRepository
    AlertaService --> LoteRepository
    AlertaService --> ProdutoRepository

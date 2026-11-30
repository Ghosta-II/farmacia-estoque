sequenceDiagram
    actor Farm as Farmacêutico
    participant Tela as Tela Entrada e saída (movimentacoes.js)
    participant LC as LoteController
    participant LS as LoteService
    participant PR as ProdutoRepository
    participant L as Lote
    participant LR as LoteRepository
    participant MS as MovimentacaoService
    participant UR as UsuarioRepository
    participant ME as MovimentacaoEstoque
    participant MR as MovimentacaoEstoqueRepository
    participant BD as PostgreSQL

    Farm->>Tela: preenche Chegada de lote novo e envia
    Tela->>LC: POST /api/lotes com produtoId, numeroLote, fabricante, dataValidade e quantidadeInicial
    Note over Tela,LC: a segurança exige FARMACEUTICO ou FARMACEUTICO_RT<br/>e o @Valid confere os campos, com recusa 400
    LC->>LS: cadastrar(request, principal.getName())
    LS->>PR: findById(produtoId)
    PR->>BD: busca o produto
    BD-->>PR: produto ou nenhum
    PR-->>LS: Optional com o Produto
    break produto não encontrado
        LS-->>LC: RecursoNaoEncontradoException
        LC-->>Tela: 404 com ErroResponse
    end
    break produto inativo
        LS-->>LC: RegraNegocioException
        LC-->>Tela: 409 com ErroResponse
    end
    LS->>L: Lote.novo(produto, numeroLote, fabricante, dataValidade, quantidadeInicial, LocalDateTime.now())
    L-->>LS: lote novo e ativo
    LS->>LR: existsByProdutoIdAndNumeroLote(produtoId, numeroLote)
    LR->>BD: procura o mesmo número de lote no produto
    BD-->>LR: resultado
    LR-->>LS: true ou false
    break número de lote já existe no produto
        LS-->>LC: RegraNegocioException
        LC-->>Tela: 409 com ErroResponse
    end
    LS->>LR: save(novo)
    LR->>BD: INSERT em lote
    BD-->>LR: id gerado
    LR-->>LS: lote salvo
    LS->>MS: registrarEntradaLoteNovo(salvo, loginUsuario)
    MS->>UR: findByLogin(loginUsuario)
    UR->>BD: busca a conta de quem cadastrou
    BD-->>UR: linha da tabela usuario
    UR-->>MS: Usuario
    MS->>ME: registrarEntradaLoteNovo(lote, usuario)
    ME->>ME: validarUsuarioParaEstoque(usuario)
    break usuário inativo ou sem perfil de estoque
        ME-->>LC: RegraNegocioException, a transação é desfeita e o lote não fica gravado
        LC-->>Tela: 409 com ErroResponse
    end
    ME-->>MS: movimentação ENTRADA com a quantidade inicial do lote
    MS->>MR: save(entrada)
    MR->>BD: INSERT em movimentacao
    BD-->>MR: id gerado
    MR-->>MS: movimentação salva
    MS-->>LS: MovimentacaoResponse
    Note over LS,BD: a transação é confirmada e o lote e a entrada ficam gravados juntos
    LS-->>LC: LoteResponse.de(salvo)
    LC-->>Tela: 201 Created com LoteResponse
    Tela-->>Farm: mostra o número do lote, o produto e a quantidade registrada

sequenceDiagram
    actor Aux as Auxiliar de farmácia
    participant Tela as Tela Entrada e saída (movimentacoes.js)
    participant MC as MovimentacaoController
    participant MS as MovimentacaoService
    participant PR as ProdutoRepository
    participant UR as UsuarioRepository
    participant LR as LoteRepository
    participant RF as RegraFefo
    participant ME as MovimentacaoEstoque
    participant L as Lote
    participant MR as MovimentacaoEstoqueRepository
    participant BD as PostgreSQL

    Aux->>Tela: escolhe produto, quantidade e setor em Saída para um setor
    Tela->>MC: POST /api/movimentacoes/saidas com produtoId, quantidade e setorDestino
    Note over Tela,MC: a segurança aceita AUXILIAR, FARMACEUTICO e FARMACEUTICO_RT<br/>e o @Valid confere os campos, com recusa 400
    MC->>MS: registrarSaida(request, principal.getName())
    MS->>MS: executarSaida(dados, loginUsuario, LocalDate.now())
    MS->>PR: existsById(produtoId)
    PR->>BD: confere se o produto existe
    BD-->>PR: resultado
    PR-->>MS: true ou false
    break produto não existe
        MS-->>MC: RecursoNaoEncontradoException
        MC-->>Tela: 404 com ErroResponse
    end
    MS->>UR: findByLogin(loginUsuario)
    UR->>BD: busca a conta de quem registra
    BD-->>UR: linha da tabela usuario
    UR-->>MS: Usuario
    MS->>LR: findByProdutoId(produtoId)
    LR->>BD: busca todos os lotes do produto
    BD-->>LR: linhas da tabela lote
    LR-->>MS: lista de Lote
    MS->>RF: executarSaida(lotesDoProduto, quantidade, setorDestino, usuario, dataReferencia)
    RF->>ME: validarUsuarioParaEstoque(registradoPor)
    break usuário inativo ou sem perfil de estoque
        ME-->>MC: RegraNegocioException
        MC-->>Tela: 409 com ErroResponse
    end
    RF->>RF: selecionarLotesElegiveisOrdenados(lotesDoProduto, dataReferencia)
    Note right of RF: mantém os lotes ativos, com quantidade maior que zero e não vencidos<br/>e ordena por dataValidade e, no empate, por dataEntrada
    RF->>RF: garantirSaldoSuficiente(lotesDoProduto, lotesElegiveis, quantidadeTotal, dataReferencia)
    alt nenhum lote elegível e existe lote ativo vencido com quantidade
        RF-->>MC: LoteVencidoException
        MC-->>Tela: 409, os lotes em estoque estão vencidos
    else soma dos lotes elegíveis menor que a quantidade pedida
        RF-->>MC: SaldoInsuficienteException
        MC-->>Tela: 409, saldo insuficiente e nenhum lote baixado
    else saldo suficiente
        loop cada lote elegível, na ordem FEFO, enquanto faltar quantidade
            RF->>RF: quantidadeDoLote = Math.min(restante, lote.getQuantidadeAtual())
            RF->>ME: registrarSaida(lote, quantidadeDoLote, setorValidado, registradoPor, dataReferencia)
            ME->>L: debitar(quantidade, dataReferencia)
            L-->>ME: quantidadeAtual reduzida
            ME-->>RF: movimentação SAIDA do lote
        end
        RF-->>MS: lista de MovimentacaoEstoque
        MS->>MR: saveAll(saidas)
        MR->>BD: INSERT em movimentacao, uma linha por lote usado
        Note over MS,BD: ao confirmar a transação, o Hibernate grava a nova quantidade de cada lote alterado
        MS-->>MC: lista de MovimentacaoResponse
        MC-->>Tela: 201 Created com uma movimentação por lote
        Tela-->>Aux: mostra quanto saiu de cada lote
    end

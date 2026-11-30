classDiagram
    direction TB

    class Produto {
        <<entity>>
        -id: Long
        -codigoInterno: String
        -nome: String
        -categoria: Categoria
        -formaApresentacao: String
        -concentracao: String
        -unidadeMedida: String
        -estoqueMinimo: int
        -ativo: boolean
        -criadoEm: LocalDateTime
        -atualizadoEm: LocalDateTime
        +novo(codigoInterno, nome, categoria, formaApresentacao, concentracao, unidadeMedida, estoqueMinimo) Produto$
        +alterarDados(codigoInterno, nome, categoria, formaApresentacao, concentracao, unidadeMedida, estoqueMinimo) void
        +desativar() void
        +reativar() void
    }

    class Lote {
        <<entity>>
        -id: Long
        -produto: Produto
        -numeroLote: String
        -fabricante: String
        -dataValidade: LocalDate
        -quantidadeAtual: int
        -dataEntrada: LocalDateTime
        -ativo: boolean
        +novo(produto, numeroLote, fabricante, dataValidade, quantidadeAtual, dataEntrada) Lote$
        +alterarDados(numeroLote: String, fabricante: String, dataValidade: LocalDate) void
        +estaVencido(dataReferencia: LocalDate) boolean
        +debitar(quantidade: int, dataReferencia: LocalDate) void
        +creditar(quantidade: int) void
        +desativar() void
        +reativar() void
    }

    class Usuario {
        <<entity>>
        -id: Long
        -nomeCompleto: String
        -login: String
        -senhaHash: String
        -perfil: Perfil
        -ativo: boolean
        -criadoEm: LocalDateTime
        +novo(nomeCompleto: String, login: String, senhaHash: String, perfil: Perfil) Usuario$
        +alterarDados(nomeCompleto: String, perfil: Perfil) void
        +alterarSenha(senhaHash: String) void
        +desativar() void
        +reativar() void
        +podeEntrar() boolean
    }

    class MovimentacaoEstoque {
        <<entity>>
        -CAMPO_LOTE: String$
        -id: Long
        -lote: Lote
        -tipo: TipoMovimentacao
        -quantidade: int
        -setorDestino: String
        -movimentacaoOrigem: MovimentacaoEstoque
        -motivo: String
        -registradoPor: Usuario
        -registradoEm: LocalDateTime
        +registrarEntradaLoteNovo(lote: Lote, registradoPor: Usuario) MovimentacaoEstoque$
        +registrarEntradaAdicional(lote: Lote, quantidade: int, registradoPor: Usuario) MovimentacaoEstoque$
        +registrarSaida(lote, quantidade, setorDestino, registradoPor, dataReferencia) MovimentacaoEstoque$
        +registrarEstorno(movimentacaoOrigem, motivo, registradoPor, dataReferencia) MovimentacaoEstoque$
        +validarUsuarioParaEstoque(usuario: Usuario) void$
        -validarUsuarioParaEstorno(usuario: Usuario) void$
    }

    class Perfil {
        <<enumeration>>
        AUXILIAR
        FARMACEUTICO
        FARMACEUTICO_RT
        ADMINISTRADOR
        +podeAcessarEstoque() boolean
        +podeGerenciarProdutosELotes() boolean
        +podeRegistrarEstorno() boolean
        +podeGerenciarUsuarios() boolean
    }

    class Categoria {
        <<enumeration>>
        MEDICAMENTO
        INSUMO
    }

    class TipoMovimentacao {
        <<enumeration>>
        ENTRADA
        SAIDA
        ESTORNO
        ~reverterNoLote(lote: Lote, quantidade: int, dataReferencia: LocalDate) void*
    }

    class RegraFefo {
        -ORDEM_FEFO: Comparator~Lote~$
        +executarSaida(lotesDoProduto, quantidadeTotal, setorDestino, registradoPor, dataReferencia) List~MovimentacaoEstoque~
        -validarParametros(lotesDoProduto, quantidadeTotal, setorDestino, registradoPor, dataReferencia) String$
        -validarMesmoProduto(lotes) void$
        -selecionarLotesElegiveisOrdenados(lotes, dataReferencia) List~Lote~$
        -garantirSaldoSuficiente(todosOsLotes, lotesElegiveis, quantidadeTotal, dataReferencia) void$
        -existeEstoqueVencidoAtivo(lotes, dataReferencia) boolean$
        -consumirEmOrdemFefo(lotesOrdenados, quantidadeTotal, setorValidado, registradoPor, dataReferencia) List~MovimentacaoEstoque~$
    }

    Lote "0..*" --> "1" Produto : produto
    MovimentacaoEstoque "0..*" --> "1" Lote : lote
    MovimentacaoEstoque "0..*" --> "1" Usuario : registradoPor
    MovimentacaoEstoque "0..1" --> "0..1" MovimentacaoEstoque : movimentacaoOrigem
    Produto --> Categoria : categoria
    Usuario --> Perfil : perfil
    MovimentacaoEstoque --> TipoMovimentacao : tipo
    TipoMovimentacao ..> Lote : debita ou credita
    RegraFefo ..> Lote : filtra e ordena
    RegraFefo ..> MovimentacaoEstoque : cria as saídas

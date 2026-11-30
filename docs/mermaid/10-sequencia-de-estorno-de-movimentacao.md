sequenceDiagram
    actor RT as Farmacêutico RT
    participant Tela as Tela Entrada e saída (movimentacoes.js)
    participant SEG as SecurityFilterChain (SegurancaConfig)
    participant MC as MovimentacaoController
    participant MS as MovimentacaoService
    participant MR as MovimentacaoEstoqueRepository
    participant UR as UsuarioRepository
    participant ME as MovimentacaoEstoque
    participant TM as TipoMovimentacao
    participant L as Lote
    participant BD as PostgreSQL

    RT->>Tela: clica em Estornar e informa o motivo
    Tela->>SEG: POST /api/movimentacoes/{id}/estornos com o motivo e o token no cabeçalho Authorization
    SEG->>SEG: JwtDecoder confere a assinatura HS256 e a validade do token
    alt token ausente, inválido ou vencido
        SEG-->>Tela: 401 sem corpo
        Tela-->>RT: mostra "Seu login venceu. Saia e entre de novo."
    else scope diferente de FARMACEUTICO_RT
        SEG-->>Tela: 403 sem corpo
        Tela-->>RT: mostra "Seu perfil não tem permissão para isso."
    else scope igual a FARMACEUTICO_RT
        SEG->>MC: registrarEstorno(id, request, principal)
        Note over SEG,MC: o @Valid exige o motivo, com até 255 caracteres, com recusa 400
        MC->>MS: registrarEstorno(id, dados, principal.getName())
        MS->>MS: executarEstorno(id, dados, loginUsuario, LocalDate.now())
        MS->>MR: findById(id)
        MR->>BD: busca a movimentação de origem
        BD-->>MR: linha da tabela movimentacao ou nenhuma
        MR-->>MS: Optional com a origem
        break movimentação não encontrada
            MS-->>MC: RecursoNaoEncontradoException
            MC-->>Tela: 404 com ErroResponse
        end
        MS->>UR: findByLogin(loginUsuario)
        UR->>BD: busca a conta de quem estorna
        BD-->>UR: linha da tabela usuario
        UR-->>MS: Usuario
        MS->>MR: existsByMovimentacaoOrigemId(id)
        MR->>BD: procura estorno que aponte para a origem
        BD-->>MR: resultado
        MR-->>MS: true ou false
        break a movimentação já foi estornada
            MS-->>MC: RegraNegocioException
            MC-->>Tela: 409 com ErroResponse
        end
        MS->>ME: registrarEstorno(origem, motivo, usuario, dataReferencia)
        ME->>ME: validarUsuarioParaEstorno(usuario)
        Note right of ME: conta ativa, perfil de estoque e podeRegistrarEstorno(), senão 409
        ME->>TM: origem.getTipo().reverterNoLote(lote, quantidade, dataReferencia)
        break origem do tipo ESTORNO
            TM-->>MC: RegraNegocioException, estorno não pode ser estornado
            MC-->>Tela: 409 com ErroResponse
        end
        alt origem do tipo ENTRADA
            TM->>L: debitar(quantidade, dataReferencia)
            L-->>TM: quantidade retirada do mesmo lote
        else origem do tipo SAIDA
            TM->>L: creditar(quantidade)
            L-->>TM: quantidade devolvida ao mesmo lote
        end
        Note over TM,L: o lote recusa com 409 se estiver inativo e, no debitar, também se estiver vencido ou sem saldo
        ME-->>MS: movimentação ESTORNO com movimentacaoOrigem e motivo
        MS->>MR: save(estorno)
        MR->>BD: INSERT em movimentacao
        Note over MS,BD: ao confirmar a transação, o Hibernate grava também a nova quantidade do lote
        MS-->>MC: MovimentacaoResponse
        MC-->>Tela: 201 Created
        Tela-->>RT: mostra que a movimentação foi estornada
    end

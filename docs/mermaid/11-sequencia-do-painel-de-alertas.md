sequenceDiagram
    actor Aux as Auxiliar de farmácia
    participant Tela as Tela Alertas (alertas.js)
    participant AC as AlertaController
    participant AS as AlertaService
    participant LR as LoteRepository
    participant PR as ProdutoRepository
    participant BD as PostgreSQL

    Aux->>Tela: abre a tela Alertas
    Tela->>Tela: exigirLogin() e montarMenu(usuario)
    Tela->>AC: GET /api/alertas com o token
    Note over Tela,AC: a segurança aceita AUXILIAR, FARMACEUTICO e FARMACEUTICO_RT
    AC->>AS: consultar()
    AS->>AS: consultarEm(LocalDate.now()) com limiteDoAviso igual a hoje mais diasDeAviso
    AS->>LR: findAllByOrderByDataValidadeAsc()
    LR->>BD: busca todos os lotes
    BD-->>LR: linhas da tabela lote
    LR-->>AS: lista de Lote em ordem de validade
    loop cada lote, considerando só os ativos
        AS->>AS: soma quantidadeAtual no saldo do produto
        alt quantidadeAtual maior que zero e estaVencido(hoje)
            AS->>AS: inclui em lotes vencidos
        else quantidadeAtual maior que zero e validade até limiteDoAviso
            AS->>AS: inclui em lotes a vencer
        end
    end
    AS->>PR: findByAtivoOrderByNomeAsc(true)
    PR->>BD: busca os produtos ativos
    BD-->>PR: linhas da tabela produto
    PR-->>AS: lista de Produto em ordem de nome
    loop cada produto ativo
        alt saldo igual a zero
            AS->>AS: inclui em produtos esgotados
        else saldo maior que zero e até estoqueMinimo
            AS->>AS: inclui em produtos perto de esgotar
        end
    end
    AS-->>AC: AlertasResponse(vencidos, aVencer, esgotados, pertoDeEsgotar)
    AC-->>Tela: 200 OK com as quatro listas
    Tela-->>Aux: mostra os quatro quadros com a contagem de cada um

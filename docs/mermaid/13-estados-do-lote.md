stateDiagram-v2
    direction LR
    [*] --> Ativo : LoteService.cadastrar()

    state Ativo {
        state "Válido" as Valido
        state "A vencer" as AVencer
        state "Vencido" as Vencido
        state escolhaValidade <<choice>>
        [*] --> escolhaValidade
        escolhaValidade --> Valido : validade mais de 30 dias depois de hoje
        escolhaValidade --> AVencer : validade entre hoje e 30 dias depois
        escolhaValidade --> Vencido : validade anterior a hoje
        Valido --> AVencer : faltam 30 dias ou menos para a validade
        AVencer --> Vencido : passa o último dia da validade
        Valido --> escolhaValidade : alterarDados() com nova validade
        AVencer --> escolhaValidade : alterarDados() com nova validade
        Vencido --> escolhaValidade : alterarDados() com nova validade
    }

    Ativo --> Inativo : LoteService.desativar()

    note right of Inativo
        Nenhuma operação do sistema reativa o lote.
        Lote inativo não recebe entrada, saída nem estorno.
    end note

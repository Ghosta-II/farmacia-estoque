stateDiagram-v2
    direction LR
    state "Registrada" as Registrada
    state "Estornada" as Estornada
    state "Estorno registrado" as EstornoRegistrado
    state escolhaTipo <<choice>>

    [*] --> escolhaTipo : MovimentacaoEstoqueRepository.save() ou saveAll()
    escolhaTipo --> Registrada : tipo ENTRADA ou SAIDA
    escolhaTipo --> EstornoRegistrado : tipo ESTORNO
    Registrada --> Estornada : MovimentacaoService.registrarEstorno()
    Estornada --> [*]
    EstornoRegistrado --> [*]

    note right of Estornada
        Novo estorno é recusado com 409.
    end note

    note right of EstornoRegistrado
        TipoMovimentacao.ESTORNO recusa o estorno com 409.
    end note

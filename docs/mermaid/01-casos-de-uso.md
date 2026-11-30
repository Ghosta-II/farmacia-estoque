flowchart LR
    Aux(["Auxiliar de farmácia"])
    Farm(["Farmacêutico"])
    RT(["Farmacêutico RT"])
    Admin(["Administrador (TI)"])

    subgraph Sistema["Sistema de controle de estoque da farmácia hospitalar"]
        direction TB
        UC01(["UC01 Entrar no sistema"])
        UC02(["UC02 Sair do sistema"])
        UC03(["UC03 Gerenciar contas de usuário"])
        UC04(["UC04 Consultar produtos e seus lotes"])
        UC05(["UC05 Gerenciar produtos"])
        UC06(["UC06 Registrar chegada de lote novo"])
        UC06A(["UC06A Registrar entrada inicial"])
        UC07(["UC07 Gerenciar dados do lote"])
        UC08(["UC08 Registrar entrada em lote existente"])
        UC09(["UC09 Registrar saída para setor"])
        UC09A(["UC09A Selecionar lotes por FEFO"])
        UC10(["UC10 Estornar movimentação"])
        UC11(["UC11 Consultar histórico de movimentações"])
        UC12(["UC12 Consultar painel de alertas"])
    end

    RT -->|"generaliza"| Farm
    Farm -->|"generaliza"| Aux

    Aux --- UC01
    Aux --- UC02
    Aux --- UC04
    Aux --- UC08
    Aux --- UC09
    Aux --- UC11
    Aux --- UC12
    Farm --- UC05
    Farm --- UC06
    Farm --- UC07
    RT --- UC03
    RT --- UC10
    Admin --- UC01
    Admin --- UC02
    Admin --- UC03

    UC06 -.->|"«include»"| UC06A
    UC09 -.->|"«include»"| UC09A

    classDef ator fill:#fff8e1,stroke:#f9a825,stroke-width:2px,color:#000000
    classDef caso fill:#e8f5e9,stroke:#388e3c,stroke-width:1px,color:#000000
    class Aux,Farm,RT,Admin ator
    class UC01,UC02,UC03,UC04,UC05,UC06,UC06A,UC07,UC08,UC09,UC09A,UC10,UC11,UC12 caso

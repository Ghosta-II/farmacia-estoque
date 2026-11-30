flowchart TD
    Inicio(("Início"))
    Receber["Receber produtoId, quantidade e setorDestino"]
    DadosValidos{"Dados válidos?"}
    ProdutoExiste{"Produto existe?"}
    BuscarUsuario["Buscar a conta pelo login do token"]
    BuscarLotes["Buscar todos os lotes do produto"]
    UsuarioApto{"Usuário ativo com perfil de estoque?"}
    Filtrar["Filtrar os lotes elegíveis, que são os ativos, com quantidade maior que zero e não vencidos"]
    Ordenar["Ordenar pela data de validade e, no empate, pela data de entrada mais antiga"]
    SaldoSuficiente{"A soma dos lotes elegíveis cobre a quantidade?"}
    SoVencidos{"Nenhum lote elegível e existe lote ativo vencido com quantidade?"}
    ProximoLote["Pegar o próximo lote na ordem FEFO"]
    Baixar["Retirar do lote o menor valor entre o que falta e a quantidade dele e criar uma movimentação SAIDA"]
    Falta{"Ainda falta quantidade?"}
    Gravar["Gravar as movimentações e as novas quantidades dos lotes na mesma transação"]
    Responder["Responder 201 com uma movimentação por lote usado"]
    Recusa400["Recusar com 400 e as mensagens dos campos"]
    Recusa404["Recusar com 404, produto não encontrado"]
    Recusa409Usuario["Recusar com 409, usuário inativo ou sem perfil de estoque"]
    Recusa409Vencido["Recusar com 409, os lotes em estoque estão vencidos"]
    Recusa409Saldo["Recusar com 409, saldo insuficiente"]
    FimSucesso(("Fim"))
    FimRecusa(("Fim sem gravar"))

    Inicio --> Receber
    Receber --> DadosValidos
    DadosValidos -->|"não"| Recusa400
    DadosValidos -->|"sim"| ProdutoExiste
    ProdutoExiste -->|"não"| Recusa404
    ProdutoExiste -->|"sim"| BuscarUsuario
    BuscarUsuario --> BuscarLotes
    BuscarLotes --> UsuarioApto
    UsuarioApto -->|"não"| Recusa409Usuario
    UsuarioApto -->|"sim"| Filtrar
    Filtrar --> Ordenar
    Ordenar --> SaldoSuficiente
    SaldoSuficiente -->|"não"| SoVencidos
    SoVencidos -->|"sim"| Recusa409Vencido
    SoVencidos -->|"não"| Recusa409Saldo
    SaldoSuficiente -->|"sim"| ProximoLote
    ProximoLote --> Baixar
    Baixar --> Falta
    Falta -->|"sim"| ProximoLote
    Falta -->|"não"| Gravar
    Gravar --> Responder
    Responder --> FimSucesso
    Recusa400 --> FimRecusa
    Recusa404 --> FimRecusa
    Recusa409Usuario --> FimRecusa
    Recusa409Vencido --> FimRecusa
    Recusa409Saldo --> FimRecusa

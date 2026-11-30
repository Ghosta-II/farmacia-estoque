erDiagram
    produto ||--o{ lote : "possui"
    lote ||--o{ movimentacao : "é movimentado por"
    usuario ||--o{ movimentacao : "registra"
    movimentacao |o--o| movimentacao : "é estornada por"

    usuario {
        bigint id PK "identidade"
        varchar nome_completo "150, NOT NULL"
        varchar login UK "60, NOT NULL"
        varchar senha_hash "100, NOT NULL"
        varchar perfil "20, NOT NULL"
        boolean ativo "NOT NULL"
        timestamp criado_em "NOT NULL"
    }

    produto {
        bigint id PK "identidade"
        varchar codigo_interno UK "30, NOT NULL"
        varchar nome "150, NOT NULL"
        varchar categoria "20, NOT NULL"
        varchar forma_apresentacao "60, NOT NULL"
        varchar concentracao "60, aceita nulo"
        varchar unidade_medida "30, NOT NULL"
        integer estoque_minimo "NOT NULL, CHECK maior ou igual a zero"
        boolean ativo "NOT NULL"
        timestamp criado_em "NOT NULL"
        timestamp atualizado_em "NOT NULL"
    }

    lote {
        bigint id PK "identidade"
        bigint produto_id FK "NOT NULL, único junto com numero_lote"
        varchar numero_lote "60, NOT NULL, único junto com produto_id"
        varchar fabricante "150, NOT NULL"
        date data_validade "NOT NULL"
        integer quantidade_atual "NOT NULL, CHECK maior ou igual a zero"
        timestamp data_entrada "NOT NULL"
        boolean ativo "NOT NULL"
    }

    movimentacao {
        bigint id PK "identidade"
        bigint lote_id FK "NOT NULL"
        varchar tipo "20, NOT NULL"
        integer quantidade "NOT NULL, CHECK maior que zero"
        varchar setor_destino "100, aceita nulo"
        bigint movimentacao_origem_id FK "aceita nulo"
        varchar motivo "255, aceita nulo"
        bigint registrado_por_id FK "NOT NULL"
        timestamp registrado_em "NOT NULL"
    }

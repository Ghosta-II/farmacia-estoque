# DOCUMENTO DE REQUISITOS DE NEGÓCIO — SISTEMA DE CONTROLE DE ESTOQUE DA FARMÁCIA HOSPITALAR

Este documento descreve, em linguagem de negócio, o que a farmácia hospitalar precisa do sistema de controle de estoque e como o sistema atende a essas necessidades.

## 1. OBJETIVO DO DOCUMENTO

O objetivo deste documento é registrar as necessidades de negócio que o sistema de controle de estoque atende. Ele apresenta o contexto da farmácia, os objetivos, o escopo, as partes interessadas, os requisitos de negócio, as regras de negócio, os processos do dia a dia e os critérios de sucesso.

O texto é voltado a quem precisa entender o sistema pelo ponto de vista da farmácia, sem conhecimento técnico. O funcionamento detalhado de cada função fica na [SRS](srs.md), e os modelos visuais do sistema ficam no [documento de diagramas](diagramas.md). A SRS usa os mesmos códigos de requisitos de negócio (RQ) e de regras de negócio (RN) deste documento.

## 2. CONTEXTO E PROBLEMA DE NEGÓCIO

A farmácia hospitalar guarda e distribui os medicamentos e insumos usados no hospital. Esta seção explica como ela funciona e quais problemas o sistema ajuda a resolver.

### 2.1 A FARMÁCIA HOSPITALAR

A farmácia recebe medicamentos e insumos, guarda esses itens no estoque e os entrega aos setores do hospital, como unidades de internação, UTI e centro cirúrgico. A equipe é formada por auxiliares de farmácia e farmacêuticos, sob a responsabilidade de um Farmacêutico Responsável Técnico. Os acessos ao sistema são liberados pela TI do hospital ou pelo Responsável Técnico.

### 2.2 O CONTROLE POR LOTE

Cada medicamento ou insumo chega à farmácia em lotes. Um lote é um conjunto de unidades do mesmo produto, com número próprio, fabricante e data de validade. Dois lotes do mesmo produto podem vencer em datas diferentes. Por isso, conhecer só a quantidade total de um produto não basta. É preciso saber quanto existe de cada lote e quando cada um vence.

### 2.3 RISCOS DE FALTA E DE PERDA POR VENCIMENTO

A farmácia convive com dois riscos. O primeiro é a falta de itens. Quando um produto acaba sem que ninguém perceba, o setor que precisa dele fica desabastecido e o atendimento ao paciente pode ser prejudicado. O segundo é a perda por vencimento. Quando um lote fica parado e passa da validade, ele não pode mais ser usado e vira prejuízo. Sem controle por lote, é fácil entregar um lote mais novo e deixar vencer um lote mais antigo na prateleira.

### 2.4 NECESSIDADE DE RASTREABILIDADE

Em uma farmácia hospitalar, cada item entregue precisa ter origem e destino conhecidos. Se um lote apresentar problema, a farmácia precisa saber para quais setores ele foi, em que quantidade, quando e quem registrou cada movimentação. O histórico também precisa ser confiável. Nenhum registro pode ser alterado ou apagado depois de feito, e toda correção precisa ficar visível.

## 3. OBJETIVOS DE NEGÓCIO

Os objetivos abaixo resumem o que a farmácia espera alcançar com o sistema. Eles são qualitativos e se ligam aos requisitos de negócio da seção 6.

### TABELA — OBJETIVOS DE NEGÓCIO

A tabela relaciona cada objetivo aos requisitos de negócio que o sustentam.

| Objetivo de negócio | Requisitos relacionados |
|---|---|
| Manter medicamentos e insumos disponíveis para os setores do hospital no momento em que são necessários | RQ02, RQ05 |
| Reduzir a perda de produtos por vencimento | RQ01, RQ04 |
| Saber, para cada item movimentado, de que lote veio, quem o movimentou, quando e para qual setor foi | RQ01, RQ03, RQ07 |
| Manter o saldo registrado igual ao que existe de fato na farmácia | RQ02, RQ07 |
| Garantir que cada profissional faça apenas o que a sua função permite | RQ06 |
| Padronizar o cadastro de medicamentos e insumos | RQ08 |

## 4. ESCOPO

Esta seção separa o que o sistema cobre do que fica fora dele.

### 4.1 DENTRO DO ESCOPO

O sistema cobre o controle do estoque da farmácia por lote, do cadastro dos produtos até a saída para os setores. Ele também controla quem pode usar cada função.

#### TABELA — FUNÇÕES DENTRO DO ESCOPO

Cada linha mostra uma área de negócio atendida pelo sistema.

| Área | O que o sistema faz |
|---|---|
| Acesso ao sistema | Entrada com login e senha, saída do sistema e menu apenas com as funções do perfil de quem entrou |
| Contas de usuário | Criação, consulta, alteração de nome e perfil, troca de senha, desativação e reativação de contas |
| Cadastro de produtos | Cadastro, consulta, alteração e desativação de medicamentos e insumos |
| Lotes | Registro da chegada de lote novo e consulta dos lotes de cada produto pelas telas, além da alteração dos dados do lote e da desativação, que existem no sistema mas não têm tela própria |
| Entradas | Registro de nova quantidade em um lote já cadastrado |
| Saídas | Registro da saída para um setor do hospital, com escolha automática dos lotes pela regra FEFO |
| Estornos | Correção de uma movimentação errada por meio de uma nova movimentação ligada à original |
| Histórico | Consulta de todas as movimentações, com filtros por produto, lote, tipo e período |
| Painel de alertas | Aviso de lotes vencidos, lotes a vencer, produtos esgotados e produtos perto de esgotar |

### 4.2 FORA DO ESCOPO

Os itens abaixo não fazem parte do sistema. Quando a farmácia precisa deles, eles acontecem fora do sistema.

- Compras de medicamentos e insumos e cadastro de fornecedores.
- Dispensação por paciente ou por prescrição médica, pois a saída é sempre registrada para um setor do hospital.
- Inventário e ajuste de estoque.
- Registro de descarte ou de perda, pois o lote vencido continua no estoque até ser desativado.
- Transferência de itens entre unidades ou filiais.
- Relatórios para exportar ou imprimir.
- Avisos por e-mail ou por mensagem, pois os alertas aparecem apenas no painel de alertas.
- Recuperação de senha pela própria pessoa.
- Autocadastro de contas.

## 5. PARTES INTERESSADAS E PERFIS

Esta seção apresenta quem tem interesse no sistema e os perfis de acesso que definem o que cada pessoa pode fazer.

### TABELA — PARTES INTERESSADAS

As partes interessadas são os grupos que usam o sistema ou dependem dos seus resultados.

| Parte interessada | Interesse no sistema | Como participa |
|---|---|---|
| Equipe da farmácia (auxiliares de farmácia e farmacêuticos) | Registrar entradas e saídas com segurança e saber o que existe em estoque, o que está para vencer e o que está para acabar | Usa o sistema com os perfis Auxiliar de farmácia e Farmacêutico |
| Responsável Técnico | Responder pela correção dos registros e pela rastreabilidade sanitária da farmácia | Usa o perfil Farmacêutico RT (Responsável Técnico), que também corrige registros por estorno e libera acessos |
| TI do hospital | Liberar e manter os acessos ao sistema com segurança | Usa o perfil Administrador (TI), restrito às contas de usuário e sem acesso ao estoque |
| Setores do hospital que recebem itens | Receber os itens de que precisam, dentro da validade e sem falta | Não usam o sistema, mas cada saída registra o setor de destino |

### TABELA — PERFIS E RESPONSABILIDADES

Cada conta de usuário tem um único perfil, e o perfil define o que a pessoa pode fazer. Os perfis de estoque se somam. O Farmacêutico faz tudo o que o Auxiliar de farmácia faz, e o Farmacêutico RT faz tudo o que o Farmacêutico faz. O Administrador (TI) é um perfil à parte, sem acesso ao estoque.

| Perfil | Responsabilidade | O que pode fazer | O que não pode fazer |
|---|---|---|---|
| Auxiliar de farmácia | Operação do estoque no dia a dia | Consultar produtos, lotes, histórico e alertas; registrar entrada em lote já existente; registrar saída para setor | Cadastrar, alterar ou desativar produtos e lotes, e por isso não registra a chegada de lote novo; estornar movimentações; gerenciar contas |
| Farmacêutico | Cadastro e controle técnico de produtos e lotes | Tudo o que o Auxiliar de farmácia faz, mais cadastrar, alterar e desativar produtos e lotes, o que inclui registrar a chegada de lote novo | Estornar movimentações; gerenciar contas |
| Farmacêutico RT (Responsável Técnico) | Responsabilidade técnica pela farmácia e pela correção dos registros | Tudo o que o Farmacêutico faz, mais estornar movimentações e gerenciar contas de usuário | Desativar a própria conta |
| Administrador (TI) | Liberação e manutenção dos acessos | Gerenciar contas de usuário | Consultar ou movimentar o estoque (produtos, lotes, movimentações, histórico e alertas); desativar a própria conta |

### TABELA — MATRIZ DE PERMISSÕES

A matriz mostra, ação por ação, quais perfis têm permissão. Tudo o que não aparece como permitido é negado (RN19).

| Ação | Auxiliar de farmácia | Farmacêutico | Farmacêutico RT | Administrador (TI) |
|---|---|---|---|---|
| Entrar, sair e ver a tela inicial | Sim | Sim | Sim | Sim |
| Consultar produtos e lotes | Sim | Sim | Sim | Não |
| Cadastrar, alterar e desativar produtos | Não | Sim | Sim | Não |
| Registrar a chegada de lote novo, alterar e desativar lotes | Não | Sim | Sim | Não |
| Registrar entrada em lote já existente | Sim | Sim | Sim | Não |
| Registrar saída para setor | Sim | Sim | Sim | Não |
| Estornar movimentação | Não | Não | Sim | Não |
| Consultar histórico de movimentações | Sim | Sim | Sim | Não |
| Consultar painel de alertas | Sim | Sim | Sim | Não |
| Gerenciar contas de usuário | Não | Não | Sim | Sim |

## 6. REQUISITOS DE NEGÓCIO

Os requisitos de negócio dizem o que a farmácia precisa que o sistema resolva. As regras de negócio da seção 7 detalham como o sistema cumpre cada um deles.

### TABELA — REQUISITOS DE NEGÓCIO

A tabela apresenta cada requisito, a razão de ele existir e a forma como o sistema o atende.

| Código | Requisito | Por que é necessário | Como o sistema atende |
|---|---|---|---|
| RQ01 | Controlar o estoque por lote | Cada lote tem validade própria, e só o controle por lote mostra o que vence primeiro e de onde veio cada item | Todo item do estoque pertence a um lote, com número, fabricante, data de validade e quantidade próprios |
| RQ02 | Registrar todas as entradas e saídas | O saldo do sistema precisa refletir o que existe de fato na farmácia | A quantidade de um lote só muda por uma movimentação registrada (entrada, saída ou estorno), e a chegada de um lote novo já gera a entrada correspondente |
| RQ03 | Garantir a rastreabilidade sanitária | É preciso saber de que lote veio cada item, quem o movimentou, quando e para qual setor foi | Cada movimentação guarda o lote, a quantidade, quem registrou e quando, e a saída guarda também o setor de destino |
| RQ04 | Evitar o desperdício por vencimento | Produto que vence parado no estoque não pode mais ser usado e vira perda | A saída escolhe os lotes pela regra FEFO, que retira primeiro o que vence antes, e o painel de alertas mostra os lotes vencidos e os lotes a vencer |
| RQ05 | Evitar a falta de itens | A farmácia precisa conhecer o saldo de cada produto e ser avisada quando ele estiver perto de acabar ou já tiver acabado | Cada produto tem um estoque mínimo, e o painel de alertas mostra os produtos esgotados e os produtos perto de esgotar |
| RQ06 | Controlar o acesso por função | Cada profissional deve fazer apenas o que a sua função permite, e os acessos são liberados pela TI ou pelo Farmacêutico RT | Quatro perfis com permissões fixas, e contas criadas apenas pelo Farmacêutico RT ou pelo Administrador (TI), sem autocadastro |
| RQ07 | Manter o histórico completo | As movimentações precisam ficar disponíveis para consulta e auditoria, sem possibilidade de alteração | Movimentação não se altera nem se apaga, todo erro de movimentação é corrigido por estorno e o histórico pode ser consultado com filtros por produto, lote, tipo e período |
| RQ08 | Manter o cadastro de produtos | Medicamentos e insumos precisam estar cadastrados de forma padronizada antes de entrar no estoque | Cadastro com código interno único, nome, categoria (medicamento ou insumo), forma de apresentação, concentração, unidade de medida e estoque mínimo, e lote cadastrado apenas para produto existente e ativo |

## 7. REGRAS DE NEGÓCIO

As regras de negócio valem para todas as funções do sistema, qualquer que seja a tela usada. Elas estão agrupadas por tema, e cada uma mantém o seu código RN, o mesmo usado na [SRS](srs.md).

### 7.1 SAÍDA DE ESTOQUE E VALIDADE

Estas regras definem de quais lotes os itens saem e quando uma saída é recusada.

#### TABELA — REGRAS DE SAÍDA E VALIDADE

A tabela reúne as regras aplicadas em toda saída para um setor.

| Código | Regra | O que significa na prática |
|---|---|---|
| RN01 | Primeiro que vence, primeiro que sai (FEFO) | Na saída, a pessoa informa apenas o produto, a quantidade e o setor de destino, e o sistema escolhe os lotes. Entram na escolha só os lotes ativos, com quantidade e dentro da validade, do vencimento mais próximo para o mais distante. Se dois lotes vencem no mesmo dia, sai primeiro o que chegou antes. Se um lote não basta, o sistema completa com o seguinte e registra uma saída para cada lote usado. |
| RN02 | Saldo nunca negativo | Se a quantidade pedida for maior que a soma disponível nos lotes válidos, a saída é recusada por inteiro e nenhum lote é baixado. Nenhum lote fica com quantidade negativa. |
| RN03 | Lote vencido não sai | Um lote está vencido a partir do dia seguinte à sua data de validade. No próprio dia da validade, ele ainda pode sair. Lote vencido fica de fora da saída. Se não houver nenhum lote válido e só restarem lotes vencidos com quantidade, a saída é recusada com o aviso de que o estoque disponível está vencido. |

### 7.2 SALDO E ALERTAS

Estas regras definem como o saldo de cada produto é calculado e quando o painel de alertas avisa a equipe. O painel reúne quatro tipos de aviso. Dois olham a validade dos lotes (lote vencido e lote a vencer), e dois olham o saldo dos produtos (produto esgotado e produto perto de esgotar). Os alertas são calculados no momento em que o painel é consultado.

#### TABELA — REGRAS DE SALDO E ALERTAS

A tabela mostra como o saldo é obtido e o que faz cada tipo de alerta aparecer.

| Código | Regra | O que significa na prática |
|---|---|---|
| RN04 | Saldo calculado pelos lotes | O saldo de um produto é a soma das quantidades dos seus lotes ativos. Lotes ativos vencidos ainda entram nessa soma, e lotes desativados não entram. Por isso, um produto pode ter saldo e, mesmo assim, não ter nada disponível para saída, se todo o saldo estiver vencido. |
| RN05 | Alerta de estoque | Vale apenas para produtos ativos. Saldo igual a zero, inclusive de produto que ainda não tem nenhum lote, gera o alerta de produto esgotado. Saldo maior que zero e igual ou menor que o estoque mínimo gera o alerta de produto perto de esgotar. Produto com estoque mínimo zero só aparece no painel quando fica esgotado. |
| RN06 | Alerta de validade | Vale apenas para lotes ativos com quantidade maior que zero. Lote com a validade já passada gera o alerta de lote vencido. Lote dentro da validade que vence em até 30 dias a partir de hoje gera o alerta de lote a vencer. O prazo de 30 dias é o padrão e pode ser ajustado na configuração do sistema. Lote com quantidade zero não gera alerta de validade. |

### 7.3 PRODUTOS, LOTES E EXCLUSÃO LÓGICA

Estas regras protegem o cadastro de produtos e de lotes e definem o que acontece quando um registro é desativado.

#### TABELA — REGRAS DE PRODUTOS E LOTES

A tabela reúne as regras de cadastro, de alteração e de desativação.

| Código | Regra | O que significa na prática |
|---|---|---|
| RN08 | Exclusão lógica | Produtos, lotes e contas de usuário nunca são apagados. Eles são desativados e continuam guardados, o que preserva o histórico. Só as contas podem ser reativadas pelo sistema, e produto ou lote desativado não tem reativação. Produto desativado deixa de aceitar lote novo, deixa de aparecer para escolha nos registros de entrada e de saída e sai dos alertas de estoque. Os lotes desse produto não são desativados junto com ele e continuam nos alertas de validade enquanto estiverem ativos. |
| RN11 | Código interno único | Dois produtos não podem ter o mesmo código interno, nem no cadastro nem na alteração. |
| RN12 | Número de lote único por produto | O mesmo número de lote não pode ser cadastrado duas vezes para o mesmo produto, nem no cadastro nem na alteração. Produtos diferentes podem ter lotes com o mesmo número. |
| RN13 | Chegada de lote novo | Lote novo só é cadastrado para produto existente e ativo, com quantidade inicial maior que zero. Ao cadastrar o lote, o sistema registra sozinho a entrada da quantidade inicial, em nome de quem cadastrou. A data de entrada do lote é o momento do cadastro e não é digitada pela pessoa. |
| RN14 | Quantidade do lote só muda por movimentação | Na alteração de um lote, só mudam o número, o fabricante e a data de validade. A quantidade muda apenas por movimentação, e o produto do lote não pode ser trocado. |
| RN15 | Lote inativo não movimenta | Entrada em lote existente, saída e estorno só acontecem em lote ativo. A entrada em lote existente e o estorno de uma saída são aceitos mesmo em lote vencido, desde que ele esteja ativo. Lote desativado deixa de contar no saldo do produto e sai dos alertas de validade. |

### 7.4 MOVIMENTAÇÕES E HISTÓRICO

Estas regras garantem que o histórico de movimentações seja completo e confiável.

#### TABELA — REGRAS DE MOVIMENTAÇÕES E HISTÓRICO

A tabela reúne as regras que valem para entradas, saídas e estornos.

| Código | Regra | O que significa na prática |
|---|---|---|
| RN07 | Movimentação não se edita nem se apaga | Não existe função para alterar ou excluir uma movimentação. Um erro é corrigido por estorno, que é uma nova movimentação ligada à original. Assim, o histórico fica completo. |
| RN09 | Rastreabilidade | Toda movimentação guarda o lote, o tipo, a quantidade, quem registrou e quando. Quem registrou e quando são preenchidos automaticamente, com a pessoa que está usando o sistema e o momento do registro. A saída guarda o setor de destino, e o estorno guarda a movimentação corrigida e o motivo. |
| RN10 | Estorno | Só o Farmacêutico RT faz estornos, sempre com motivo, de até 255 caracteres. Cada movimentação só pode ser estornada uma vez, e um estorno não pode ser estornado. O estorno de uma saída devolve a quantidade ao mesmo lote, que precisa estar ativo. O estorno de uma entrada retira a quantidade do mesmo lote, que precisa estar ativo, dentro da validade e com quantidade suficiente. |
| RN16 | Quantidades válidas | A quantidade de toda movimentação é um número inteiro maior que zero. O estoque mínimo de um produto é um número inteiro igual ou maior que zero. |

### 7.5 CONTAS E ACESSO

Estas regras definem quem pode entrar no sistema, o que cada pessoa pode fazer e quem pode movimentar o estoque.

#### TABELA — REGRAS DE CONTAS E ACESSO

A tabela reúne as regras sobre contas de usuário e permissões.

| Código | Regra | O que significa na prática |
|---|---|---|
| RN17 | Quem movimenta o estoque | Só contas ativas dos perfis de estoque (Auxiliar de farmácia, Farmacêutico e Farmacêutico RT) registram movimentações. O Administrador (TI) nunca movimenta o estoque. A situação da conta é conferida no momento de cada movimentação. |
| RN18 | Contas de usuário | Não há autocadastro, e as contas são criadas pelo Farmacêutico RT ou pelo Administrador (TI). O login é único e não muda depois de criado. A senha tem de 8 a 30 caracteres, é guardada de forma protegida e nunca é exibida. Ninguém desativa a própria conta. Conta desativada não entra no sistema. O nome e o perfil podem ser alterados, e a senha pode ser trocada por quem gerencia contas. |
| RN19 | Acesso por perfil | As permissões de cada perfil são fixas e seguem a matriz de permissões da seção 5. Tudo o que não está liberado para um perfil é negado. |
| RN20 | Prazo do acesso | Depois de entrar, o acesso vale por 8 horas. Passado esse prazo, é preciso entrar de novo. |

## 8. PROCESSOS DE NEGÓCIO

Esta seção descreve, passo a passo, os principais processos da farmácia apoiados pelo sistema. Cada passo indica, entre parênteses, as regras de negócio aplicadas. As representações visuais dos fluxos e das interações desses processos, incluindo casos de uso, fluxo de decisão (diagrama de atividades) e diagramas de sequência e de estados, estão no [documento de diagramas](diagramas.md), com código-fonte em [mermaid/](mermaid/).

### 8.1 CHEGADA DE LOTE NOVO

Este processo acontece quando chega à farmácia um lote que ainda não está cadastrado no sistema. Ele é feito pelo Farmacêutico ou pelo Farmacêutico RT. O diagrama correspondente está na [seção 4.2 do documento de diagramas](diagramas.md#42-registrar-chegada-de-lote-novo).

1. A farmácia recebe o lote e confere o número do lote, o fabricante, a data de validade e a quantidade.
2. Se o produto ainda não estiver cadastrado, o Farmacêutico ou o Farmacêutico RT cadastra o produto primeiro (RN11).
3. O Farmacêutico ou o Farmacêutico RT informa o produto, o número do lote, o fabricante, a data de validade e a quantidade recebida.
4. O sistema confere se o produto está ativo, se o número do lote ainda não existe para esse produto e se a quantidade é um número inteiro maior que zero (RN12, RN13, RN16).
5. O sistema cadastra o lote e usa o momento do cadastro como data de entrada (RN13).
6. O sistema registra automaticamente a entrada da quantidade inicial, em nome de quem cadastrou o lote (RN09, RN13).
7. O lote passa a contar no saldo do produto e, enquanto estiver dentro da validade, entra na escolha de lotes das próximas saídas (RN01, RN03, RN04).

### 8.2 REPOSIÇÃO EM LOTE EXISTENTE

Este processo acontece quando chegam mais unidades de um lote que já está cadastrado. Ele pode ser feito por qualquer perfil de estoque, inclusive o Auxiliar de farmácia.

1. A pessoa escolhe o produto e, em seguida, o lote que recebeu a reposição. A lista mostra os lotes ativos do produto, com número, validade e quantidade atual.
2. A pessoa informa a quantidade recebida, em número inteiro maior que zero (RN16).
3. O sistema confere se o lote está ativo e se a conta da pessoa está ativa e tem perfil de estoque (RN15, RN17).
4. O sistema soma a quantidade ao lote e registra a entrada, com quem registrou e quando (RN09).

### 8.3 SAÍDA PARA SETOR

Este processo acontece quando a farmácia entrega itens a um setor do hospital. Ele pode ser feito por qualquer perfil de estoque. O fluxo de decisão e a sequência desse processo estão na [seção 5 (diagrama de atividades da saída por FEFO)](diagramas.md#5-diagrama-de-atividades) e na [seção 4.3 do documento de diagramas](diagramas.md#43-registrar-saída-por-fefo).

1. A pessoa informa o produto, a quantidade e o setor de destino, sem escolher o lote (RN01).
2. O sistema separa os lotes que podem sair, que são os lotes ativos, com quantidade e dentro da validade (RN01, RN03, RN15).
3. O sistema confere se a soma desses lotes cobre a quantidade pedida. Se não cobrir, a saída é recusada por inteiro e nenhum lote é baixado (RN02).
4. Quando não há nenhum lote válido e só restam lotes vencidos com quantidade, a recusa informa que o estoque disponível está vencido (RN03).
5. O sistema retira a quantidade dos lotes na ordem do vencimento mais próximo e completa com o lote seguinte quando um lote não basta. Em empate de validade, sai primeiro o lote que chegou antes (RN01).
6. O sistema registra uma saída para cada lote usado, com o setor de destino, quem registrou e quando (RN01, RN09).
7. O sistema informa quanto saiu de cada lote, e a equipe entrega ao setor os itens desses lotes.

### 8.4 CORREÇÃO POR ESTORNO

Este processo corrige uma entrada ou uma saída registrada por engano. Só o Farmacêutico RT faz estornos. A sequência e as mudanças de situação da movimentação estão na [seção 4.4](diagramas.md#44-estornar-movimentação) e na [seção 6.2 do documento de diagramas](diagramas.md#62-movimentação).

1. A equipe percebe uma movimentação registrada com erro, por exemplo com a quantidade errada, no lote errado ou para o setor errado, e avisa o Farmacêutico RT.
2. O Farmacêutico RT escolhe a movimentação a ser corrigida e informa o motivo do estorno, que é obrigatório (RN10).
3. O sistema confere se a movimentação ainda não foi estornada e se ela mesma não é um estorno (RN10).
4. O sistema confere a situação do lote. O lote precisa estar ativo e, no estorno de uma entrada, também precisa estar dentro da validade e ter quantidade suficiente para a retirada (RN10, RN15).
5. O sistema desfaz o efeito no mesmo lote. O estorno de uma saída devolve a quantidade ao lote, e o estorno de uma entrada retira a quantidade do lote (RN10).
6. O sistema registra o estorno como uma nova movimentação, ligada à original, com o motivo, quem registrou e quando. A movimentação original continua no histórico sem nenhuma alteração (RN07, RN09).
7. Quando for preciso, o registro correto é feito em seguida como uma nova entrada em lote existente ou uma nova saída, conforme os processos 8.2 e 8.3.

Erros nos dados do próprio lote, como o número, o fabricante ou a data de validade, não são corrigidos por estorno. Nesse caso, o Farmacêutico ou o Farmacêutico RT altera os dados do lote, função que não tem tela própria (RN14).

### 8.5 ACOMPANHAMENTO DE ALERTAS

Este processo ajuda a equipe a agir antes que um item falte ou vença. O painel de alertas pode ser consultado por qualquer perfil de estoque. A consulta ao painel e as situações de validade do lote estão representadas na [seção 4.5](diagramas.md#45-consultar-painel-de-alertas) e na [seção 6.1 do documento de diagramas](diagramas.md#61-lote).

1. A pessoa abre o painel de alertas.
2. O sistema calcula, naquele momento, o saldo de cada produto ativo e confere a validade de cada lote ativo com quantidade (RN04, RN05, RN06).
3. O painel mostra quatro quadros, com a contagem de itens de cada um. Os quadros são lotes vencidos, lotes a vencer, produtos esgotados e produtos perto de esgotar.
4. Para produtos esgotados ou perto de esgotar, a farmácia providencia a reposição fora do sistema, já que compras não fazem parte do escopo. Quando os itens chegam, ela segue o processo 8.1 ou o processo 8.2.
5. Para lotes a vencer, a regra FEFO já faz esses lotes saírem antes dos outros nas próximas saídas do mesmo produto (RN01).
6. Para lotes vencidos, que não podem mais sair (RN03), a farmácia retira os itens do estoque físico fora do sistema, e o Farmacêutico ou o Farmacêutico RT desativa o lote, função que não tem tela própria. O lote desativado deixa de contar no saldo e sai dos alertas de validade (RN08, RN15).

### 8.6 GESTÃO DE ACESSOS

Este processo controla quem pode usar o sistema e com qual perfil. Ele é feito pelo Farmacêutico RT ou pelo Administrador (TI). As ações permitidas por perfil e o fluxo de entrada no sistema estão representados na [seção 1](diagramas.md#1-diagrama-de-casos-de-uso) e na [seção 4.1 do documento de diagramas](diagramas.md#41-entrar-no-sistema).

1. Quando um profissional precisa de acesso, o Farmacêutico RT ou o Administrador (TI) cria a conta com nome completo, login, senha inicial e perfil. A conta já nasce ativa (RN18).
2. O sistema recusa um login que já exista em outra conta (RN18).
3. A pessoa entra no sistema com login e senha. Se o login não existir, se a senha estiver errada ou se a conta estiver desativada, o sistema apenas informa que o login ou a senha estão incorretos, sem dizer o motivo (RN18).
4. Depois de entrar, a pessoa vê no menu apenas as funções do seu perfil, e o acesso vale por 8 horas (RN19, RN20).
5. Quando a pessoa muda de função, quem gerencia contas altera o perfil e, se preciso, o nome da conta. O login não muda (RN18).
6. Quando a pessoa esquece a senha, quem gerencia contas define uma nova senha, de 8 a 30 caracteres (RN18).
7. Quando a pessoa deixa a farmácia, quem gerencia contas desativa a conta. Conta desativada não consegue entrar no sistema e não registra movimentações. Ninguém pode desativar a própria conta (RN17, RN18).
8. Se a pessoa voltar, a conta pode ser reativada (RN08).

## 9. PREMISSAS E RESTRIÇÕES DE NEGÓCIO

As premissas são condições consideradas verdadeiras para o uso do sistema. As restrições são limites que a farmácia precisa respeitar ao usá-lo.

### TABELA — PREMISSAS E RESTRIÇÕES

A tabela indica o tipo de cada item e o que ele significa para a farmácia.

| Tipo | Descrição |
|---|---|
| Premissa | O sistema é usado pelo navegador, na rede do hospital. |
| Premissa | Existe uma única farmácia, e o sistema não separa o estoque por unidade ou filial. |
| Premissa | Todo lote recebido tem número, fabricante e data de validade conhecidos, que são informados no cadastro do lote. |
| Restrição | O dia de hoje, usado para saber se um lote venceu ou está para vencer, é a data do computador em que o sistema está instalado. Na instalação padrão, esse computador usa o fuso horário de São Paulo, e as datas e as horas de registro das movimentações seguem o mesmo fuso. |
| Restrição | As quantidades são números inteiros, contados na unidade de medida do produto. |
| Restrição | O prazo de aviso de vencimento é de 30 dias por padrão e é ajustado na configuração do sistema, não pelas telas. |
| Restrição | Os quatro perfis e as suas permissões são fixos. Não é possível criar novos perfis nem mudar as permissões de um perfil pelo sistema. |

## 10. CRITÉRIOS DE SUCESSO

Os critérios de sucesso indicam como a farmácia confirma que o sistema atende às necessidades de negócio descritas neste documento. Todos os critérios abaixo são verificáveis na operação da farmácia e são comprovados na prática pelos testes descritos no documento de [cenários de teste](cenarios-de-teste.md).

### TABELA — CRITÉRIOS DE SUCESSO

A tabela apresenta cada critério de sucesso, a forma como ele é verificado no sistema e os objetivos, requisitos e regras de negócio relacionados.

| Critério de sucesso | Como se verifica | Objetivos e requisitos relacionados |
|---|---|---|
| Controle integral do estoque por lote | Todo produto é cadastrado com código interno único antes de receber estoque. Nenhuma unidade existe fora de um lote com número único no produto, fabricante e data de validade. Lote novo só entra para produto ativo e já registra sozinho a entrada da quantidade inicial. | Padronizar o cadastro de medicamentos e insumos e reduzir a perda de produtos por vencimento (RQ01, RQ08, RN11, RN12, RN13) |
| Bloqueio de saída de itens vencidos e prioridade pelo vencimento mais próximo | Na saída para um setor, a pessoa não escolhe o lote, e o sistema retira automaticamente dos lotes ativos e dentro da validade pela regra FEFO, do vencimento mais próximo para o mais distante. Lotes vencidos nunca entram na saída e, quando só restam lotes vencidos com quantidade, a saída é recusada. | Reduzir a perda de produtos por vencimento (RQ04, RN01, RN03) |
| Integridade do saldo e das quantidades | Toda movimentação exige quantidade inteira maior que zero, e a quantidade de um lote só muda por entrada, saída ou estorno registrado. Lotes inativos não aceitam movimentação. Se a quantidade pedida na saída supera o total disponível nos lotes válidos, a saída é recusada por inteiro e nenhum lote fica com quantidade negativa. | Manter o saldo registrado igual ao que existe de fato na farmácia (RQ02, RN02, RN14, RN15, RN16) |
| Rastreabilidade completa e histórico inalterável | Toda movimentação registra o lote, o tipo, a quantidade, quem registrou e a data e a hora, além do setor de destino nas saídas. Produtos, lotes e contas são apenas desativados, nunca apagados. Nenhuma movimentação é alterada ou excluída, e qualquer correção é feita somente por estorno pelo Farmacêutico RT, com motivo obrigatório e mantendo o registro original. | Saber, para cada item movimentado, de que lote veio, quem o movimentou, quando e para qual setor foi, além de manter o saldo registrado igual ao que existe de fato na farmácia (RQ03, RQ07, RN07, RN08, RN09, RN10) |
| Sinalização imediata de risco de falta e de vencimento | Ao consultar o painel de alertas, o sistema calcula na hora o saldo dos produtos ativos pelos seus lotes ativos. O painel exibe os produtos esgotados, os produtos perto de esgotar (saldo maior que zero e igual ou abaixo do estoque mínimo), os lotes ativos vencidos com quantidade e os lotes ativos a vencer dentro do prazo de aviso. | Manter medicamentos e insumos disponíveis para os setores e reduzir a perda de produtos por vencimento (RQ04, RQ05, RN04, RN05, RN06) |
| Segregação de funções e controle de acesso | Só entram no sistema contas ativas criadas pelo Farmacêutico RT ou pelo Administrador (TI), com acesso válido por 8 horas. Cada um dos quatro perfis executa apenas as ações permitidas na matriz da seção 5. O Administrador (TI) não consulta nem movimenta o estoque, e contas desativadas não entram no sistema nem registram movimentações. | Garantir que cada profissional faça apenas o que a sua função permite (RQ06, RN17, RN18, RN19, RN20) |

## 11. GLOSSÁRIO

O glossário explica, em ordem alfabética, os termos de negócio usados neste documento.

### TABELA — TERMOS E SIGNIFICADOS

Cada termo aparece com o significado que tem dentro do sistema.

| Termo | Significado |
|---|---|
| Código interno | Código que a farmácia usa para identificar um produto. Não se repete entre produtos. |
| Concentração | Quantidade de substância ativa do medicamento, por exemplo 500 mg. É opcional, porque não se aplica a insumos. |
| Entrada | Movimentação que soma unidades a um lote. Acontece na chegada de um lote novo ou na reposição de um lote já existente. |
| Estoque mínimo | Quantidade de referência definida para cada produto. Quando o saldo é maior que zero e fica igual ou abaixo dela, o produto aparece como perto de esgotar. |
| Estorno | Movimentação que desfaz o efeito de uma entrada ou de uma saída registrada por engano. Fica ligada à movimentação original e guarda o motivo da correção. |
| Exclusão lógica | Forma de retirar um registro de uso sem apagá-lo. O registro é marcado como inativo e continua guardado, o que preserva o histórico. |
| FEFO | Sigla do inglês First Expired, First Out, que quer dizer "primeiro que vence, primeiro que sai". É a regra que escolhe os lotes em cada saída. |
| Forma de apresentação | Forma como o produto se apresenta, por exemplo comprimido, ampola ou frasco. |
| Insumo | Material usado no cuidado do paciente que não é medicamento, por exemplo seringa, luva ou gaze. É uma das duas categorias de produto. |
| Lote | Conjunto de unidades de um mesmo produto, com número, fabricante e data de validade próprios. Todo item do estoque pertence a um lote. |
| Medicamento | Produto farmacêutico usado para tratar, prevenir ou diagnosticar doenças. É uma das duas categorias de produto. |
| Movimentação | Registro de uma entrada, de uma saída ou de um estorno em um lote. Não se altera nem se apaga. |
| Painel de alertas | Tela que reúne os avisos de lotes vencidos, lotes a vencer, produtos esgotados e produtos perto de esgotar. |
| Perfil | Conjunto fixo de permissões ligado a cada conta de usuário. Define o que a pessoa pode fazer no sistema. |
| Rastreabilidade | Capacidade de saber, para cada item movimentado, de que lote veio, quem o movimentou, quando e para qual setor foi. |
| Responsável Técnico | Farmacêutico que responde tecnicamente pela farmácia. No sistema, corresponde ao perfil Farmacêutico RT. |
| Saída | Movimentação que retira unidades de um lote para entregar a um setor do hospital. |
| Saldo | Quantidade de um produto em estoque, calculada pela soma das quantidades dos seus lotes ativos, incluindo os lotes vencidos que ainda estão ativos. |
| Setor de destino | Setor do hospital que recebe os itens de uma saída, por exemplo UTI ou centro cirúrgico. |
| Unidade de medida | Unidade em que o estoque do produto é contado, por exemplo unidade, caixa ou frasco. |

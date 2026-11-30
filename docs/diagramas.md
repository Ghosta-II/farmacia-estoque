# DIAGRAMAS — SISTEMA DE CONTROLE DE ESTOQUE DA FARMÁCIA HOSPITALAR

Este documento reúne os diagramas do sistema de controle de estoque da farmácia hospitalar. Ele mostra quem usa o sistema, como o código está organizado, como os dados ficam guardados e como as operações principais acontecem. Os diagramas seguem a notação UML e a de entidade-relacionamento, escritas em Mermaid, e usam os nomes reais das classes, dos métodos e das tabelas do sistema. Os identificadores de requisitos funcionais (RF) e de regras de negócio (RN) são os mesmos da SRS e do BRD, e os casos de uso (UC) são definidos neste documento.

## 1. DIAGRAMA DE CASOS DE USO

Esta seção mostra os atores do sistema e o que cada um pode fazer. Os quatro atores correspondem aos valores do enum Perfil: AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT e ADMINISTRADOR. O Farmacêutico RT faz tudo o que o Farmacêutico faz, e o Farmacêutico faz tudo o que o Auxiliar de farmácia faz. O Administrador (TI) não herda nenhum caso de uso de estoque.

### DIAGRAMA — CASOS DE USO

Os atores ficam fora do retângulo do sistema, e a linha simples liga cada ator aos casos de uso que ele executa. A seta "generaliza" aponta do ator mais específico para o mais geral, e a seta tracejada «include» liga um caso de uso a uma parte que sempre acontece dentro dele.

<img width="3336" height="3070" alt="DIAGRAMA 1" src="https://github.com/user-attachments/assets/96e2e203-3967-42ad-a611-fdd882cf0003" />

### TABELA — CASOS DE USO

A tabela descreve cada caso de uso do diagrama, os atores que o executam e os requisitos funcionais da SRS ligados a ele.

| ID | Caso de uso | Atores | Requisitos funcionais |
|---|---|---|---|
| UC01 | Entrar no sistema | Auxiliar de farmácia, Farmacêutico, Farmacêutico RT e Administrador (TI) | RF01, RF02 |
| UC02 | Sair do sistema | Auxiliar de farmácia, Farmacêutico, Farmacêutico RT e Administrador (TI) | RF03 |
| UC03 | Gerenciar contas de usuário (criar, consultar, alterar nome e perfil, trocar senha, desativar e reativar) | Farmacêutico RT e Administrador (TI) | RF04 a RF10 |
| UC04 | Consultar produtos e seus lotes | Auxiliar de farmácia, herdado por Farmacêutico e Farmacêutico RT | RF12, RF13, RF17, RF18 |
| UC05 | Gerenciar produtos (cadastrar, alterar e desativar) | Farmacêutico, herdado por Farmacêutico RT | RF11, RF14, RF15 |
| UC06 | Registrar chegada de lote novo | Farmacêutico, herdado por Farmacêutico RT | RF16 |
| UC06A | Registrar entrada inicial, incluído em UC06 | Executado pelo sistema durante UC06 | RF16 |
| UC07 | Gerenciar dados do lote (alterar e desativar) | Farmacêutico, herdado por Farmacêutico RT | RF19, RF20 |
| UC08 | Registrar entrada em lote existente | Auxiliar de farmácia, herdado por Farmacêutico e Farmacêutico RT | RF21 |
| UC09 | Registrar saída para setor | Auxiliar de farmácia, herdado por Farmacêutico e Farmacêutico RT | RF22 |
| UC09A | Selecionar lotes por FEFO, incluído em UC09 | Executado pelo sistema durante UC09 | RF22 |
| UC10 | Estornar movimentação | Farmacêutico RT | RF23 |
| UC11 | Consultar histórico de movimentações | Auxiliar de farmácia, herdado por Farmacêutico e Farmacêutico RT | RF24 |
| UC12 | Consultar painel de alertas | Auxiliar de farmácia, herdado por Farmacêutico e Farmacêutico RT | RF25 |

## 2. DIAGRAMAS DE CLASSES

Esta seção mostra as classes do sistema em três visões. A primeira traz as classes de domínio, que guardam os dados e as regras de cada objeto. A segunda mostra as classes das camadas da aplicação e quem depende de quem. A terceira mostra a hierarquia de exceções e o código de resposta que cada erro gera.

### 2.1 CLASSES DE DOMÍNIO

As classes de domínio ficam no pacote entity, com exceção de RegraFefo, que fica no pacote service. Cada entidade guarda os próprios dados e confere as próprias regras, como impedir que a quantidade de um lote fique negativa. A ligação de MovimentacaoEstoque com ela mesma representa o estorno, que aponta para a movimentação corrigida pelo atributo movimentacaoOrigem. Os métodos reativar() de Produto e de Lote existem nas classes, mas nenhuma operação do sistema os chama.

#### DIAGRAMA — CLASSES DE DOMÍNIO

Cada caixa mostra a classe, os atributos com seus tipos e os métodos, sem os construtores, os get e is e os métodos privados que só conferem ou ajustam o valor de um campo, como exigirTexto(); o sinal + indica público, o sinal - indica privado, o sinal ~ indica visível só no pacote, o método sublinhado é estático e o método em itálico é abstrato. Os números nas pontas das linhas são as multiplicidades, e nos métodos com muitos parâmetros aparecem só os nomes dos parâmetros.

<img width="3667" height="5543" alt="DIAGRAMA 2" src="https://github.com/user-attachments/assets/2b08c79e-511a-45fd-95c7-9732e2c79c05" />

### 2.2 CLASSES DAS CAMADAS DA APLICAÇÃO

As classes das camadas seguem o caminho controller, service e repository. Cada controller recebe o seu serviço pelo construtor, e cada serviço recebe pelo construtor os repositórios de que precisa. Nenhum controller acessa um repositório diretamente. Os repositórios são interfaces que estendem JpaRepository, do Spring Data JPA, e por isso também herdam métodos prontos como save, saveAll, findById e existsById, que não aparecem nas caixas. As classes aparecem em dois diagramas, um para o estoque e outro para o acesso e as contas, e os métodos mostram só os nomes dos parâmetros. MovimentacaoService cria a própria RegraFefo e a usa em toda saída, e LoteService usa MovimentacaoService para gravar a entrada inicial de um lote novo. HistoricoController atende as consultas do histórico, e MovimentacaoController atende os registros de entrada, saída e estorno. PasswordEncoder, JwtEncoder e JwtDecoder são interfaces do Spring Security, e SegurancaConfig cria as implementações usadas pelo sistema: BCryptPasswordEncoder para as senhas e codificadores de token com assinatura HS256. O método LoginController.eu() não usa serviço, porque lê o login e o perfil direto do token recebido.

#### DIAGRAMA — CAMADAS DO ESTOQUE

Este diagrama mostra as classes que tratam produtos, lotes, movimentações, histórico e alertas. A seta cheia indica uma referência recebida pelo construtor, e o losango preenchido entre MovimentacaoService e RegraFefo indica composição.

<img width="5624" height="3500" alt="DIAGRAMA 3" src="https://github.com/user-attachments/assets/192dcae2-1b6d-4f93-9d16-b3ecee9fa3c6" />

#### DIAGRAMA — CAMADAS DE ACESSO E CONTAS

Este diagrama mostra as classes de login e de gerenciamento de contas. A seta cheia indica uma referência recebida pelo construtor, e a seta tracejada indica que SegurancaConfig cria o objeto.

<img width="3832" height="1734" alt="DIAGRAMA 4" src="https://github.com/user-attachments/assets/d306c23a-32c0-45a0-bf64-50632040df2b" />

### 2.3 HIERARQUIA DE EXCEÇÕES

As exceções de negócio ficam no pacote exception, e o TratadorDeErros fica no pacote exception.handler. Quando uma entidade ou um serviço recusa uma operação, lança uma dessas exceções, e o tratador a transforma numa resposta ErroResponse com o código adequado. As três exceções do Spring aparecem na leitura do pedido: campos que falham na validação, corpo JSON malformado e parâmetro em formato errado. LoteVencidoException e SaldoInsuficienteException não têm método próprio no tratador e, como herdam de RegraNegocioException, também geram 409. Os códigos 401 e 403 não passam por essa hierarquia. Nas rotas protegidas, a camada de segurança os devolve sem corpo antes de chamar o controller, e no login é o próprio LoginController que devolve 401 sem corpo.

#### DIAGRAMA — HIERARQUIA DE EXCEÇÕES

As linhas com triângulo vazio indicam herança. As setas tracejadas saem do TratadorDeErros e mostram, no rótulo, o código de resposta gerado para cada exceção.

<img width="4643" height="1646" alt="DIAGRAMA 5" src="https://github.com/user-attachments/assets/544441b9-f863-456a-9cf9-246c9049369d" />

## 3. DIAGRAMA DE ENTIDADE-RELACIONAMENTO

Esta seção mostra as quatro tabelas do banco PostgreSQL, criadas pela migração V1 do Flyway. A classe MovimentacaoEstoque é gravada na tabela movimentacao. As colunas categoria, perfil e tipo guardam como texto o nome do valor do enum correspondente, e as chaves primárias são geradas automaticamente pelo banco.

### DIAGRAMA — ENTIDADE-RELACIONAMENTO

Cada caixa é uma tabela com o tipo, o nome e a chave de cada coluna, em que PK é a chave primária, FK é a chave estrangeira, UK é o valor que não se repete na tabela e o texto entre aspas traz o tamanho máximo e as restrições. As marcas nas pontas das linhas mostram as cardinalidades, explicadas na tabela seguinte.

<img width="2115" height="2900" alt="DIAGRAMA 6" src="https://github.com/user-attachments/assets/eb60eea2-5342-4a2c-9315-1ad2011fdfa6" />

### TABELA — CARDINALIDADES

A tabela explica, em linguagem simples, cada relacionamento do diagrama de entidade-relacionamento.

| Relacionamento | Cardinalidade | O que significa |
|---|---|---|
| produto e lote | Um para zero ou muitos | Cada lote pertence a exatamente um produto, pela coluna produto_id. Um produto pode não ter nenhum lote ou ter vários. |
| lote e movimentacao | Um para zero ou muitos | Cada movimentação aponta para exatamente um lote, pela coluna lote_id. No banco, um lote pode existir sem movimentação; pelo sistema, todo lote já nasce com a movimentação de entrada inicial. |
| usuario e movimentacao | Um para zero ou muitos | Cada movimentação guarda a conta de quem a registrou, pela coluna registrado_por_id. Uma conta pode não ter registrado nenhuma movimentação ou ter registrado várias. |
| movimentacao e movimentacao | Zero ou um para zero ou um | Um estorno aponta para a movimentação que ele corrigiu, pela coluna movimentacao_origem_id; entradas e saídas deixam essa coluna vazia. Cada movimentação recebe no máximo um estorno. Quem garante esse limite é a aplicação, porque o banco não tem restrição de valor único nessa coluna. |

## 4. DIAGRAMAS DE SEQUÊNCIA

Esta seção mostra a troca de mensagens entre a tela, as classes do sistema e o banco nas operações principais. Em cada diagrama, o tempo corre de cima para baixo, a seta cheia é uma chamada e a seta tracejada é uma resposta. Os blocos alt mostram caminhos alternativos, os blocos loop mostram repetição e os blocos break mostram uma recusa que encerra a operação. Quando uma exceção sai do serviço, o TratadorDeErros a converte em ErroResponse com o código indicado. Cada operação de escrita roda numa única transação, então uma recusa no meio do caminho desfaz tudo o que já tinha sido feito.

### 4.1 ENTRAR NO SISTEMA

O usuário informa login e senha na tela de login, e o sistema devolve um token de acesso válido por 8 horas (UC01, RN20). Login inexistente, conta inativa e senha errada recebem a mesma recusa, sem dizer o motivo.

#### DIAGRAMA — SEQUÊNCIA DE ENTRADA NO SISTEMA

O primeiro bloco alt mostra os resultados possíveis da conferência feita pelo LoginService, na ordem em que ela acontece: primeiro a busca da conta, depois a situação da conta e só então a senha. O pedido que chega sem o login ou sem a senha é recusado antes dessa conferência, sem consultar o banco. O segundo bloco alt mostra a resposta que a tela recebe em cada caso.

<img width="4635" height="4072" alt="DIAGRAMA 7" src="https://github.com/user-attachments/assets/199dc825-2e82-4344-af72-992e64a04f91" />

### 4.2 REGISTRAR CHEGADA DE LOTE NOVO

O Farmacêutico ou o Farmacêutico RT cadastra um lote novo de um produto ativo (UC06, RN12, RN13). No mesmo pedido, o sistema grava o lote e a movimentação de entrada inicial, em nome de quem cadastrou.

#### DIAGRAMA — SEQUÊNCIA DE CHEGADA DE LOTE NOVO

Os blocos break mostram as recusas, na ordem em que são conferidas. LoteService e MovimentacaoService participam da mesma transação; por isso, uma recusa na entrada inicial desfaz também a gravação do lote.

<img width="8023" height="5112" alt="DIAGRAMA 8" src="https://github.com/user-attachments/assets/b22d1b42-6b74-4a2d-9c69-9cf9a2021466" />

### 4.3 REGISTRAR SAÍDA POR FEFO

O usuário do estoque informa só o produto, a quantidade e o setor de destino (UC09, RN01, RN02, RN03). A classe RegraFefo escolhe os lotes, do vencimento mais próximo para o mais distante, e cria uma movimentação de saída para cada lote usado. A nova quantidade de cada lote não é gravada por um repositório: o Hibernate a grava quando a transação é confirmada, junto com as movimentações.

#### DIAGRAMA — SEQUÊNCIA DE SAÍDA POR FEFO

O bloco alt mostra as duas recusas por falta de estoque e o caminho de sucesso. O bloco loop repete a baixa lote a lote até completar a quantidade pedida.

<img width="9376" height="5416" alt="DIAGRAMA 9" src="https://github.com/user-attachments/assets/464156b6-90ad-4f67-ac74-a5586221e6f8" />

### 4.4 ESTORNAR MOVIMENTAÇÃO

Só o Farmacêutico RT estorna uma movimentação, e precisa informar o motivo (UC10, RN10). O estorno é uma nova movimentação ligada à original, e a quantidade volta para o mesmo lote ou sai dele. A permissão de estorno é conferida duas vezes: pelo perfil do token, na camada de segurança, e pelo perfil atual da conta no banco, em validarUsuarioParaEstorno().

#### DIAGRAMA — SEQUÊNCIA DE ESTORNO DE MOVIMENTAÇÃO

O primeiro bloco alt mostra a camada de segurança, que confere o token e o perfil antes de chamar o controller. No caminho autorizado, os blocos break mostram as recusas, e as notas resumem as recusas do @Valid, da conta de quem estorna e do lote. O último bloco alt mostra como TipoMovimentacao.reverterNoLote() desfaz no lote o efeito da movimentação original.

<img width="9298" height="5770" alt="DIAGRAMA 10" src="https://github.com/user-attachments/assets/7784e3c4-fe71-470e-8843-01932645cebf" />

### 4.5 CONSULTAR PAINEL DE ALERTAS

O usuário do estoque abre a tela Alertas e vê quatro listas: lotes vencidos, lotes a vencer, produtos esgotados e produtos perto de esgotar (UC12, RN04, RN05, RN06). A API faz o cálculo a cada consulta e não grava nada. Lotes inativos ficam fora do saldo e dos alertas de validade.

#### DIAGRAMA — SEQUÊNCIA DO PAINEL DE ALERTAS

O primeiro loop percorre os lotes em ordem de validade, soma o saldo de cada produto e separa os alertas de validade. O segundo loop percorre os produtos ativos em ordem de nome e compara o saldo com o estoque mínimo.

<img width="5055" height="4012" alt="DIAGRAMA 11" src="https://github.com/user-attachments/assets/7918c10f-e9c7-4b70-84cf-0dada6183632" />

## 5. DIAGRAMA DE ATIVIDADES

Esta seção mostra, passo a passo, as decisões que o sistema toma numa saída de estoque pela regra FEFO (UC09, RN01, RN02, RN03, RN17). O pedido só chega a esse fluxo depois que a camada de segurança aceitou o token e o perfil.

### DIAGRAMA — ATIVIDADES DA SAÍDA POR FEFO

Os retângulos são ações, os losangos são decisões e os círculos marcam o início e o fim. Cada recusa encerra a operação sem gravar nada.

<img width="1912" height="6939" alt="DIAGRAMA 12" src="https://github.com/user-attachments/assets/f3b9095d-8f82-445e-8ffd-d18bebe3762d" />

## 6. DIAGRAMAS DE ESTADOS

Esta seção mostra os estados pelos quais passam um lote e uma movimentação, e quais operações mudam esses estados.

### 6.1 LOTE

O lote nasce ativo e só deixa de estar ativo quando é desativado (RN08, RN15). Nenhuma operação do sistema reativa um lote inativo. Enquanto está ativo, a situação da validade é calculada comparando a data de validade com a data de hoje no servidor (RN03, RN06), e o prazo de 30 dias é o valor padrão da configuração farmacia.alertas.dias-de-aviso. Como o sistema aceita qualquer data de validade, inclusive passada, a alteração da validade com alterarDados() também pode mudar a situação do lote.

#### DIAGRAMA — ESTADOS DO LOTE

O estado Ativo contém os três subestados de validade, e as setas entre Válido, A vencer e Vencido representam a passagem do tempo. O losango é a escolha do subestado pela data, feita no cadastro e a cada alteração da validade.

<img width="3931" height="1416" alt="DIAGRAMA 13" src="https://github.com/user-attachments/assets/9e28bd82-09ff-467f-a5fb-2d20c944cc15" />

### 6.2 MOVIMENTAÇÃO

Uma movimentação nunca é alterada nem apagada (RN07). O que muda com o tempo é se ela já tem um estorno ligado a ela (RN10). Essa situação não é uma coluna da tabela: a movimentação está estornada quando existe um estorno que aponta para ela pela coluna movimentacao_origem_id.

#### DIAGRAMA — ESTADOS DA MOVIMENTAÇÃO

Entradas e saídas começam em Registrada e passam a Estornada quando o Farmacêutico RT registra o estorno, que nasce como uma nova movimentação no estado Estorno registrado. Os dois estados com seta para o fim são finais, porque a movimentação estornada não recebe outro estorno e o estorno não pode ser estornado.

<img width="3304" height="784" alt="DIAGRAMA 14" src="https://github.com/user-attachments/assets/3eb4c1f0-1814-4203-b66d-a0a1d5e84f40" />

## 7. DIAGRAMA DE ARQUITETURA EM CAMADAS

Esta seção mostra como o sistema está dividido em camadas, no padrão MVC adaptado para API REST, num único projeto Maven com o pacote base br.edu.farmacia. No MVC, as telas estáticas fazem o papel de view, o pacote controller faz o papel de controller, e as entidades com suas regras fazem o papel de model. Os controllers nunca acessam os repositórios diretamente.

### DIAGRAMA — ARQUITETURA EM CAMADAS

As setas cheias mostram o caminho de um pedido, da tela até o PostgreSQL, passando pela camada de segurança, pelo controller, pelo serviço, pelas entidades e pelos repositórios. As setas tracejadas mostram o apoio dos pacotes config, dto e exception às camadas principais, e a seta tracejada que sai da aplicação mostra que ela entrega ao navegador os arquivos das telas.

<img width="1882" height="4042" alt="DIAGRAMA 15" src="https://github.com/user-attachments/assets/0ed577ae-0196-4f55-b20d-298333488a7b" />

## 8. DIAGRAMA DE IMPLANTAÇÃO

Esta seção mostra onde cada parte do sistema roda e como as partes se comunicam. O Docker Compose do projeto sobe dois contêineres, o PostgreSQL 18 e o Prometheus, os dois com a porta publicada só para a própria máquina. A aplicação não faz parte do Compose e roda na mesma máquina, pelo Maven Wrapper ou pela imagem gerada pelo Dockerfile. Essa imagem é montada em duas etapas, compila com o JDK 25 e executa com o JRE 25, com um usuário sem privilégio de administrador e com o fuso de São Paulo. A integração contínua no GitHub Actions é separada do ambiente de execução e roda a cada envio para a main e a cada pull request que altere a pasta backend ou o próprio arquivo da integração contínua.

### DIAGRAMA — IMPLANTAÇÃO

O navegador acessa a aplicação pela porta 8080, a aplicação grava os dados no PostgreSQL e o Prometheus coleta as métricas da aplicação a cada 5 segundos. Na integração contínua, o job sobe um PostgreSQL 18 temporário e roda a compilação, as verificações de formatação e de padrões de código e os testes.

<img width="2858" height="1385" alt="DIAGRAMA 16" src="https://github.com/user-attachments/assets/1808c5f4-dcc9-47f7-98b7-bf55fa3afb2d" />

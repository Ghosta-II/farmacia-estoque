# ESPECIFICAÇÃO DE REQUISITOS DE SOFTWARE — SISTEMA DE CONTROLE DE ESTOQUE DA FARMÁCIA HOSPITALAR

Esta é a Especificação de Requisitos de Software (SRS), também chamada Documento de Especificação de Requisitos de Software (ERS), do sistema web que controla, sempre por lote, o estoque de medicamentos e insumos da farmácia hospitalar. A estrutura segue, de forma simplificada, o modelo IEEE 830.

## 1. INTRODUÇÃO

Esta seção apresenta o propósito do documento, o escopo do software e os termos técnicos usados ao longo do texto.

### 1.1 PROPÓSITO

Este documento especifica o que o software faz (requisitos funcionais), como ele se comunica com o usuário e com outros programas (telas e API REST), quais restrições valem para os dados, quais qualidades ele deve ter (requisitos não funcionais), quais restrições técnicas foram adotadas e como cada requisito se liga aos objetivos de negócio.

Os requisitos de negócio (RQ) e as regras de negócio (RN) estão descritos no [BRD](brd.md) ([seção 6](brd.md#6-requisitos-de-negócio) e [seção 7](brd.md#7-regras-de-negócio)) e aqui são citados apenas pelos IDs. Os casos de uso (UC) e os diagramas UML e ER estão no [documento de diagramas](diagramas.md). A verificação dos requisitos está nos [cenários de teste](cenarios-de-teste.md).

### 1.2 ESCOPO DO SOFTWARE

O software controla, sempre por lote, a entrada e a saída de medicamentos e insumos da farmácia hospitalar, com rastreabilidade de cada movimentação e acesso controlado por perfil. O problema e os objetivos de negócio atendidos estão nas [seções 2 e 3 do BRD](brd.md#2-contexto-e-problema-de-negócio), e as funções oferecidas estão resumidas na seção 2.2 e detalhadas na seção 3.

Ficam fora do software, entre outros itens descritos na [seção 4.2 do BRD](brd.md#42-fora-do-escopo), compras e fornecedores, dispensação por paciente ou prescrição, inventário e ajuste de estoque, registro de descarte, relatórios exportáveis, notificações por e-mail e recuperação de senha pelo próprio usuário.

### 1.3 DEFINIÇÕES E SIGLAS

Os termos abaixo aparecem ao longo deste documento. Os termos de negócio, como lote, estorno e exclusão lógica, estão no [glossário do BRD](brd.md#11-glossário).

#### TABELA — DEFINIÇÕES E SIGLAS

A tabela lista cada termo técnico ou sigla e o seu significado neste documento.


| Termo           | Significado                                                                                                                                                                                    |
| --------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| API             | Interface de Programação de Aplicações. É o conjunto de rotas que as telas chamam para ler e gravar dados no sistema.                                                                     |
| BCrypt          | Algoritmo que transforma a senha em um código (hash) que não pode ser revertido. O banco guarda só esse código.                                                                            |
| BRD             | Documento de Requisitos de Negócio (Business Requirements Document), em [brd.md](brd.md). Descreve os objetivos, os requisitos e as regras de negócio.                                       |
| camelCase       | Forma de escrever nomes compostos sem espaço, com cada palavra seguinte começando em maiúscula, como `codigoInterno`.                                                                       |
| CI              | Integração Contínua (Continuous Integration). Compilação, verificação e testes automáticos a cada mudança enviada ao repositório.                                                    |
| CSRF            | Ataque que aproveita a sessão ou o cookie de quem está logado para enviar pedidos falsos. A proteção contra ele fica desativada porque o sistema não usa sessão nem cookie.              |
| Docker          | Ferramenta que empacota um programa e tudo de que ele precisa em uma imagem, executada como contêiner da mesma forma em qualquer máquina. O Docker Compose sobe vários contêineres juntos. |
| ERS             | Especificação de Requisitos de Software. É outro nome para a SRS.                                                                                                                           |
| FEFO            | First Expired, First Out, ou "primeiro que vence, primeiro que sai". É a regra que escolhe de quais lotes sai cada item.                                                                      |
| Hash            | Resultado de uma transformação de mão única. A partir dele não é possível descobrir o texto original, como a senha.                                                                     |
| HS256           | Assinatura do token com HMAC SHA-256, que usa uma chave secreta conhecida só pelo servidor.                                                                                                   |
| HTTP            | Protocolo de comunicação entre o navegador e o servidor. Define os métodos (GET, POST, PUT, DELETE) e os códigos de resposta (200, 404 etc.).                                              |
| JSON            | Formato de texto usado para enviar e receber dados pela API.                                                                                                                                   |
| JWT             | JSON Web Token. Formato de token assinado que leva o login, o perfil e o prazo de validade do acesso.                                                                                          |
| MVC             | Model-View-Controller. Padrão que separa os dados e as regras (model), as telas (view) e a recepção dos pedidos (controller).                                                               |
| ORM             | Mapeamento objeto-relacional. Técnica que liga as classes Java às tabelas do banco; no projeto, é feita com JPA e Hibernate.                                                                |
| Perfil          | Função do usuário no sistema, que define o que ele pode fazer. Os perfis são AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT e ADMINISTRADOR.                                                      |
| REST            | Estilo de API em que cada recurso tem uma rota e as operações usam os métodos do HTTP.                                                                                                      |
| RF              | Requisito funcional. Descreve uma função que o sistema oferece.                                                                                                                              |
| RN              | Regra de negócio. As regras estão definidas na [seção 7 do BRD](brd.md#7-regras-de-negócio).                                                                                              |
| RNF             | Requisito não funcional. Descreve uma qualidade ou restrição do sistema, como segurança ou desempenho.                                                                                     |
| RQ              | Requisito de negócio. Os requisitos de negócio estão definidos na [seção 6 do BRD](brd.md#6-requisitos-de-negócio).                                                                      |
| sessionStorage  | Área de armazenamento do navegador ligada à aba aberta, apagada quando a aba é fechada.                                                                                                     |
| SRS             | Software Requirements Specification, ou Especificação de Requisitos de Software. É este documento.                                                                                          |
| Swagger/OpenAPI | OpenAPI é o padrão de descrição de APIs REST. Swagger UI é a página interativa que mostra essa descrição e permite testar as rotas.                                                    |
| Token           | Credencial temporária entregue no login. As telas a enviam em cada pedido à API para provar quem está logado.                                                                               |
| UC              | Caso de uso. Os casos de uso estão na [seção 1 do documento de diagramas](diagramas.md#1-diagrama-de-casos-de-uso).                                                                         |

## 2. DESCRIÇÃO GERAL

Esta seção descreve o sistema como um todo, antes do detalhamento dos requisitos.

### 2.1 PERSPECTIVA DO PRODUTO

O sistema é uma aplicação web independente, formada por três partes que trabalham juntas. As telas e a API ficam na mesma aplicação Spring Boot, e o banco de dados roda separado. A representação visual das camadas e do ambiente de implantação está nas [seções 7 e 8 do documento de diagramas](diagramas.md#7-diagrama-de-arquitetura-em-camadas).

#### TABELA — PARTES DO SISTEMA

A tabela mostra o papel de cada parte e a tecnologia usada.


| Parte          | Papel                                                                                         | Tecnologia                                                                        |
| -------------- | --------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| Telas          | Páginas acessadas pelo navegador. Mostram os dados e enviam os pedidos do usuário à API.   | HTML, CSS (Bootstrap 5.3.9) e JavaScript puro, servidos pela própria aplicação |
| API REST       | Recebe os pedidos, confere o token e o perfil, aplica as regras de negócio e grava os dados. | Java 25 com Spring Boot 4.1.2                                                     |
| Banco de dados | Guarda produtos, lotes, movimentações e contas de usuário.                                 | PostgreSQL 18                                                                     |

### 2.2 FUNÇÕES PRINCIPAIS

O software oferece as funções abaixo, detalhadas na seção 3.

- Autenticar o usuário e liberar só as funções do seu perfil.
- Gerenciar as contas de usuário, sem autocadastro.
- Manter o cadastro de produtos (medicamentos e insumos).
- Registrar a chegada de lotes novos, com entrada automática da quantidade inicial.
- Registrar entradas em lotes existentes.
- Registrar saídas para os setores, com escolha automática dos lotes pela regra FEFO.
- Corrigir movimentações por estorno, sem editar nem apagar registros.
- Consultar o histórico de movimentações com filtros.
- Mostrar o painel de alertas de validade e de estoque.

### 2.3 CLASSES DE USUÁRIOS

O sistema tem quatro perfis fixos, definidos no código e não cadastrados no banco. A identificação das partes interessadas (stakeholders) e seus interesses, as responsabilidades detalhadas de cada perfil e a matriz completa de permissões estão na [seção 5 do BRD](brd.md#5-partes-interessadas-e-perfis).

#### TABELA — PERFIS DE USUÁRIO

A tabela relaciona o código de cada perfil no sistema ao nome mostrado nas telas e ao nome usado nos documentos. O que cada perfil pode fazer aparece na coluna Perfis de cada requisito funcional.


| Perfil no sistema | Nome nas telas   | Nome nos documentos                      |
| ----------------- | ---------------- | ---------------------------------------- |
| AUXILIAR          | Auxiliar         | Auxiliar de farmácia                    |
| FARMACEUTICO      | Farmacêutico    | Farmacêutico                            |
| FARMACEUTICO_RT   | Farmacêutico RT | Farmacêutico RT (Responsável Técnico) |
| ADMINISTRADOR     | Administrador    | Administrador (TI)                       |

### 2.4 AMBIENTE OPERACIONAL

O sistema funciona no navegador, sem instalação no computador do usuário. A tabela abaixo mostra onde cada parte é executada.

#### TABELA — AMBIENTE DE EXECUÇÃO

A tabela descreve o ambiente necessário para cada componente.


| Componente              | Ambiente                                                                                                                                       |
| ----------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------- |
| Cliente                 | Navegador web, na rede do hospital.                                                                                                            |
| Servidor de aplicação | Aplicação Spring Boot com Java 25, executada na própria máquina ou pela imagem Docker. Atende na porta 8080.                               |
| Banco de dados          | PostgreSQL 18. No ambiente local, sobe pelo Docker Compose, com a porta acessível só na própria máquina.                                   |
| Monitoramento           | Prometheus, no Docker Compose, coleta as métricas da aplicação a cada 5 segundos. A porta também fica acessível só na própria máquina. |
| Integração contínua  | GitHub Actions, em máquina Linux, com PostgreSQL 18 em contêiner.                                                                            |

### 2.5 RESTRIÇÕES DE PROJETO E IMPLEMENTAÇÃO

O projeto segue uma arquitetura definida e um conjunto fixo de tecnologias. As duas tabelas abaixo registram essas restrições.

#### TABELA — PACOTES DA ARQUITETURA EM CAMADAS

O backend é um único projeto Maven, com pacote base `br.edu.farmacia`, organizado em camadas no padrão MVC adaptado para API REST. A tabela mostra o papel de cada pacote; a camada de visão são as páginas estáticas, que consomem a API.


| Pacote       | Papel                                                                                                                                                                                                                                     |
| ------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `controller` | Recebe os pedidos HTTP, valida o formato dos dados com Bean Validation e chama o serviço. Classes AlertaController, HistoricoController, LoginController, LoteController, MovimentacaoController, ProdutoController e UsuarioController. |
| `service`    | Coordena cada operação, controla a transação e aplica as regras que dependem do banco. Classes AlertaService, HistoricoService, LoginService, LoteService, MovimentacaoService, ProdutoService, UsuarioService e RegraFefo.           |
| `repository` | Interfaces Spring Data JPA de acesso ao banco. Interfaces LoteRepository, MovimentacaoEstoqueRepository, ProdutoRepository e UsuarioRepository.                                                                                           |
| `entity`     | Entidades JPA que também guardam as regras de cada objeto. Classes Produto, Lote, Usuario e MovimentacaoEstoque e os enums Perfil, Categoria e TipoMovimentacao.                                                                         |
| `dto`        | Formatos de pedido e de resposta da API, escritos como records.                                                                                                                                                                           |
| `exception`  | Exceções de negócio e o tratador global de erros.                                                                                                                                                                                      |
| `config`     | Configuração de segurança (SegurancaConfig) e da documentação Swagger (SwaggerConfig).                                                                                                                                               |

Um pedido percorre, nesta ordem, a tela, o controller, o service, as entidades com suas regras, o repository e o PostgreSQL. Os controllers nunca acessam os repositórios diretamente. Cada operação de escrita do service roda em uma única transação, e as consultas dos serviços de produtos, lotes, contas, histórico e alertas usam transação somente leitura. O LoginService não declara transação própria e faz apenas a leitura da conta pelo repositório.

#### TABELA — TECNOLOGIAS E VERSÕES

A tabela lista as tecnologias adotadas e as versões usadas no projeto. Onde aparece "gerenciada", a versão é a definida pelo Spring Boot.


| Item                  | Escolha                                                                                                                                                                                                                                                           | Versão                                    |
| --------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------ |
| Linguagem             | Java, com Eclipse Temurin na imagem Docker e na CI                                                                                                                                                                                                                | 25                                         |
| Framework             | Spring Boot                                                                                                                                                                                                                                                       | 4.1.2                                      |
| API REST              | Spring Web MVC                                                                                                                                                                                                                                                    | Gerenciada                                 |
| Validação           | Bean Validation                                                                                                                                                                                                                                                   | Gerenciada                                 |
| Persistência         | Spring Data JPA com Hibernate; o Hibernate só valida o esquema do banco                                                                                                                                                                                          | Gerenciada                                 |
| Banco de dados        | PostgreSQL                                                                                                                                                                                                                                                        | 18                                         |
| Migrações           | Flyway com módulo PostgreSQL                                                                                                                                                                                                                                     | Gerenciada                                 |
| Segurança            | Spring Security com OAuth2 Resource Server; token JWT assinado com HMAC SHA-256 (HS256); sem sessão no servidor                                                                                                                                                  | Gerenciada                                 |
| Senhas                | BCrypt com custo 10                                                                                                                                                                                                                                               | Gerenciada                                 |
| Documentação da API | springdoc-openapi com Swagger UI                                                                                                                                                                                                                                  | 3.0.2                                      |
| Observabilidade       | Spring Boot Actuator (saúde e métricas) e Micrometer Prometheus; Prometheus no Docker Compose                                                                                                                                                                   | Prometheus v3.16.0                         |
| Telas                 | HTML, CSS e JavaScript puro, com o CSS do Bootstrap                                                                                                                                                                                                               | Bootstrap 5.3.9                            |
| Build                 | Maven com Maven Wrapper                                                                                                                                                                                                                                           | Maven 3.10.1, wrapper 3.3.4                |
| Formatação          | Spotless com google-java-format, conferido na fase validate do build                                                                                                                                                                                              | Spotless 3.11.0, google-java-format 2.0.0  |
| Padrões de código   | Checkstyle, também nos testes; o build falha em caso de violação                                                                                                                                                                                               | Checkstyle 14.4.0, plugin 3.6.0            |
| Testes                | JUnit, Mockito, MockMvc e testes com banco real (SpringBootTest)                                                                                                                                                                                                  | Gerenciada                                 |
| CI                    | GitHub Actions executando `./mvnw verify` com PostgreSQL 18 em contêiner                                                                                                                                                                                         | actions/checkout v4, actions/setup-java v4, actions/upload-artifact v4 |
| Contêiner            | Dockerfile multi-stage, que compila com JDK 25 e executa com JRE 25, com usuário sem privilégio de administrador e fuso America/Sao_Paulo                                                                                                                       | Java 25                                    |
| Ambiente local        | Docker Compose com PostgreSQL 18 e Prometheus, integrado ao Spring Boot                                                                                                                                                                                           | PostgreSQL 18, Prometheus v3.16.0          |
| Configuração        | Arquivo application.yaml; conexão com o banco e chave do token por variáveis de ambiente (SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD e JWT_SEGREDO), lidas também de um arquivo .env local opcional, fora do Git, com modelo em .env.example, que deixa em branco a senha do banco e a chave do token | Não se aplica                             |
| Padrão do editor     | Arquivo .editorconfig com UTF-8, fim de linha LF, indentação de 2 espaços e linhas Java de até 100 colunas                                                                                                                                                    | Não se aplica                             |

### 2.6 PREMISSAS E DEPENDÊNCIAS

Valem as premissas e restrições de negócio da [seção 9 do BRD](brd.md#9-premissas-e-restrições-de-negócio). Do ponto de vista técnico, o funcionamento correto do sistema depende também das condições abaixo.

- O dia de hoje, usado para validade e alertas, é a data do servidor. Na imagem Docker, o servidor usa o fuso horário de São Paulo, e as datas de vencimento e de registro seguem esse relógio.
- A aplicação precisa de um banco PostgreSQL acessível. O endereço, o usuário e a senha do banco e a chave de assinatura do token vêm de variáveis de ambiente; a senha do banco e a chave não têm valor padrão.
- A estrutura do banco é criada e atualizada pelas migrações Flyway quando a aplicação inicia.

## 3. REQUISITOS FUNCIONAIS

Os requisitos funcionais estão agrupados por módulo. Em cada tabela, a coluna Perfis usa os códigos do sistema e indica quem pode usar a função, e a coluna Regras relacionadas indica as [regras de negócio do BRD](brd.md#7-regras-de-negócio). A relação entre os casos de uso (UC01 a UC12) e os requisitos funcionais está na [seção 1 do documento de diagramas](diagramas.md#1-diagrama-de-casos-de-uso). Em qualquer função protegida, a falta de token válido gera 401 e o perfil sem permissão gera 403, conforme a seção 4.3.

### 3.1 AUTENTICAÇÃO

Este módulo trata da entrada, da identificação e da saída do usuário.

#### TABELA — REQUISITOS DE AUTENTICAÇÃO

A tabela descreve os requisitos de autenticação.


| ID   | Requisito                                                                                                                                                                                                                                                                                                                               | Perfis | Regras relacionadas |
| ---- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ | ------------------- |
| RF01 | Entrar no sistema. O usuário informa login e senha e, se estiverem corretos e a conta estiver ativa, recebe um token de acesso válido por 8 horas. Login inexistente, senha errada, login ou senha ausentes e conta inativa recebem a mesma recusa (401), sem indicar o motivo. Espaços no início e no fim do login são ignorados. | Todos  | RN18, RN20          |
| RF02 | Identificar o usuário logado. O sistema devolve o login e o perfil gravados no token de quem fez o pedido. As telas usam essa informação para conferir o acesso e montar o menu.                                                                                                                                                     | Todos  | RN19                |
| RF03 | Sair do sistema. O botão Sair apaga o token guardado no navegador e volta para a tela de login, e abrir a tela de login também apaga o token. Não há chamada à API para sair; o navegador apenas deixa de usar o token.                                                                                                            | Todos  | Não se aplica      |

### 3.2 CONTAS DE USUÁRIO

Este módulo trata da gestão das contas de acesso, feita só pelo Farmacêutico RT e pelo Administrador. Não existe autocadastro.

#### TABELA — REQUISITOS DE CONTAS DE USUÁRIO

A tabela descreve os requisitos de gestão de contas.


| ID   | Requisito                                                                                                                                                                                                                                                                                                                                                           | Perfis                         | Regras relacionadas |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------ | ------------------- |
| RF04 | Criar conta. O sistema cria a conta com nome completo (até 150 caracteres), login (até 60, único), senha (de 8 a 30) e perfil (um dos quatro), e a conta nasce ativa. Login já existente é recusado (409), e a resposta nunca traz a senha nem o hash.                                                                                                         | FARMACEUTICO_RT, ADMINISTRADOR | RN18, RN19          |
| RF05 | Listar contas. O sistema lista todas as contas em ordem alfabética de nome, com login, perfil, situação (ativa ou inativa) e data de criação.                                                                                                                                                                                                                  | FARMACEUTICO_RT, ADMINISTRADOR | RN18                |
| RF06 | Consultar conta. O sistema devolve os dados de uma conta pelo identificador. Conta inexistente é recusada (404).                                                                                                                                                                                                                                                   | FARMACEUTICO_RT, ADMINISTRADOR | RN18                |
| RF07 | Alterar nome e perfil. O sistema altera o nome completo e o perfil de uma conta, e o login não muda. O token já emitido para a conta mantém o perfil anterior até vencer. Nas movimentações, porém, o sistema confere também o perfil atual no banco e recusa (409) a conta que passou a ADMINISTRADOR e, no estorno, a conta que deixou de ser FARMACEUTICO_RT.                                                                                                                                                                                       | FARMACEUTICO_RT, ADMINISTRADOR | RN18, RN19          |
| RF08 | Trocar senha. O sistema troca a senha de uma conta por uma nova, de 8 a 30 caracteres, sem pedir a senha atual.                                                                                                                                                                                                                                                     | FARMACEUTICO_RT, ADMINISTRADOR | RN18                |
| RF09 | Desativar conta. O sistema desativa a conta (exclusão lógica), e a pessoa não consegue entrar novamente nem registrar movimentações. Ninguém pode desativar a própria conta (409). O token já emitido para a conta continua aceito até vencer nas demais rotas do seu perfil, porque só as movimentações conferem a situação atual da conta no banco. | FARMACEUTICO_RT, ADMINISTRADOR | RN08, RN17, RN18    |
| RF10 | Reativar conta. O sistema reativa uma conta desativada, que volta a poder entrar no sistema.                                                                                                                                                                                                                                                                        | FARMACEUTICO_RT, ADMINISTRADOR | RN08, RN18          |

### 3.3 PRODUTOS

Este módulo trata do cadastro de medicamentos e insumos, que precisa existir antes de qualquer lote.

#### TABELA — REQUISITOS DE PRODUTOS

A tabela descreve os requisitos do cadastro de produtos.


| ID   | Requisito                                                                                                                                                                                                                                                                                                                                                                                                                                                   | Perfis                                  | Regras relacionadas |
| ---- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- | ------------------- |
| RF11 | Cadastrar produto. O sistema cadastra o produto com código interno (até 30 caracteres, único), nome (até 150), categoria (MEDICAMENTO ou INSUMO), forma de apresentação (até 60), concentração (opcional, até 60), unidade de medida (até 30) e estoque mínimo (inteiro maior ou igual a zero). O produto nasce ativo, e as datas de criação e de atualização são preenchidas automaticamente. Código interno repetido é recusado (409). | FARMACEUTICO, FARMACEUTICO_RT           | RN11, RN16          |
| RF12 | Listar produtos. O sistema lista os produtos em ordem alfabética de nome, com filtro opcional por situação (ativo ou inativo). Sem o filtro, a lista traz ativos e inativos.                                                                                                                                                                                                                                                                             | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | RN08                |
| RF13 | Consultar produto. O sistema devolve os dados de um produto pelo identificador. Produto inexistente é recusado (404).                                                                                                                                                                                                                                                                                                                                      | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | Não se aplica      |
| RF14 | Alterar produto. O sistema altera todos os campos do cadastro, inclusive o código interno, que continua único. Código interno de outro produto é recusado (409), e produto inexistente gera 404.                                                                                                                                                                                                                                                        | FARMACEUTICO, FARMACEUTICO_RT           | RN11, RN16          |
| RF15 | Desativar produto. O sistema desativa o produto (exclusão lógica), sem opção de reativação. O produto inativo não aceita lote novo (409) e sai dos alertas de estoque. Os lotes já cadastrados não são desativados junto com o produto. Enquanto ativos, eles continuam aceitando entrada, saída e estorno pela API e continuam nos alertas de validade. Só as telas deixam de oferecer o produto nas listas de entrada e de saída.            | FARMACEUTICO, FARMACEUTICO_RT           | RN05, RN08, RN13    |

### 3.4 LOTES

Este módulo trata dos lotes de cada produto, com número, fabricante, validade e quantidade.

#### TABELA — REQUISITOS DE LOTES

A tabela descreve os requisitos de lotes.


| ID   | Requisito                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | Perfis                                  | Regras relacionadas          |
| ---- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- | ---------------------------- |
| RF16 | Registrar chegada de lote novo. O sistema cadastra o lote com produto, número do lote (até 60 caracteres, único no produto), fabricante (até 150), data de validade e quantidade inicial (inteiro maior que zero), e grava na mesma operação uma movimentação de ENTRADA com essa quantidade, em nome de quem cadastrou. A data de entrada é o momento do cadastro, e o sistema não exige que a validade seja futura. Produto inexistente gera 404; produto inativo, número já usado no mesmo produto, conta inativa ou perfil sem acesso ao estoque gera 409. | FARMACEUTICO, FARMACEUTICO_RT           | RN09, RN12, RN13, RN16, RN17 |
| RF17 | Listar lotes. O sistema lista os lotes ordenados pela validade, da mais próxima para a mais distante, com filtro opcional por produto. Filtro com produto inexistente é recusado (404).                                                                                                                                                                                                                                                                                                                                     | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | Não se aplica               |
| RF18 | Consultar lote. O sistema devolve os dados de um lote pelo identificador. Lote inexistente é recusado (404).                                                                                                                                                                                                                                                                                                                                                                                                                 | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | Não se aplica               |
| RF19 | Alterar dados do lote. O sistema altera o número, o fabricante e a validade do lote, e o número continua único no produto (409 se repetido). O produto e a quantidade não mudam por esta função, que existe só na API, sem tela.                                                                                                                                                                                                                                                                                       | FARMACEUTICO, FARMACEUTICO_RT           | RN12, RN14                   |
| RF20 | Desativar lote. O sistema desativa o lote (exclusão lógica), sem opção de reativação. O lote inativo não aceita entrada, saída nem estorno e sai do saldo do produto e dos alertas de validade. A função existe só na API, sem botão na tela.                                                                                                                                                                                                                                                                     | FARMACEUTICO, FARMACEUTICO_RT           | RN08, RN15                   |

### 3.5 MOVIMENTAÇÕES

Este módulo trata das entradas, das saídas, dos estornos e do histórico. Toda movimentação grava automaticamente quem registrou e quando.

#### TABELA — REQUISITOS DE MOVIMENTAÇÕES

A tabela descreve os requisitos de movimentação do estoque.


| ID   | Requisito                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | Perfis                                  | Regras relacionadas                      |
| ---- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------- | ---------------------------------------- |
| RF21 | Registrar entrada em lote existente. O usuário informa o lote e a quantidade (inteiro maior que zero), e o sistema soma a quantidade ao lote e grava uma movimentação de ENTRADA. A validade do lote não é conferida na entrada. Lote inexistente gera 404; lote inativo, conta inativa ou perfil sem acesso ao estoque gera 409.                                                                                                                                                                                                                           | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | RN09, RN15, RN16, RN17                   |
| RF22 | Registrar saída para setor. O usuário informa produto, quantidade (inteiro maior que zero) e setor de destino (até 100 caracteres), e o sistema escolhe os lotes pela regra FEFO e grava uma movimentação de SAIDA para cada lote usado. Uma saída maior que o saldo dos lotes válidos é recusada por inteiro (409), assim como a saída quando só há lotes vencidos com quantidade (409); produto inexistente gera 404, e conta inativa ou perfil sem acesso ao estoque gera 409.                                                                                                                               | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | RN01, RN02, RN03, RN09, RN15, RN16, RN17 |
| RF23 | Estornar movimentação. O usuário informa a movimentação de origem e o motivo (até 255 caracteres), e o sistema grava uma movimentação de ESTORNO ligada à original, que devolve a quantidade ao lote (estorno de saída) ou a retira do lote (estorno de entrada). Cada entrada ou saída pode ser estornada uma única vez, e um estorno não pode ser estornado. Movimentação inexistente gera 404; movimentação já estornada, estorno de estorno, lote inativo, conta inativa, perfil atual diferente de FARMACEUTICO_RT e, no estorno de entrada, lote vencido ou saldo insuficiente geram 409.          | FARMACEUTICO_RT                         | RN07, RN09, RN10, RN15, RN17             |
| RF24 | Consultar histórico. O sistema lista todas as movimentações, da mais recente para a mais antiga, com filtros opcionais e combináveis por produto, lote, tipo (ENTRADA, SAIDA ou ESTORNO), data inicial e data final. As datas usam o formato AAAA-MM-DD, valem pelo dia do registro e incluem as duas pontas, e filtro em formato inválido gera 400. Filtro com produto ou lote inexistente devolve lista vazia, sem erro. Cada movimentação traz tipo, quantidade, lote, produto, setor de destino, origem e motivo do estorno, quem registrou e quando. | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | RN07, RN09                               |

### 3.6 ALERTAS

Este módulo trata do painel que avisa sobre validade dos lotes e saldo dos produtos.

#### TABELA — REQUISITOS DE ALERTAS

A tabela descreve o requisito do painel de alertas.


| ID   | Requisito                                                                                                                                                                                                                                                                                                                                                                                                                      | Perfis                                  | Regras relacionadas    |
| ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------- | ---------------------- |
| RF25 | Consultar painel de alertas. O sistema devolve quatro listas, calculadas no momento da consulta: lotes vencidos, lotes a vencer (validade em até 30 dias, prazo configurável), produtos esgotados e produtos perto de esgotar. As listas de lotes trazem produto, número, validade e quantidade, em ordem de validade, e as de produtos trazem código, nome, saldo, unidade de medida e estoque mínimo, em ordem de nome. | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | RN04, RN05, RN06, RN15 |

### 3.7 TELAS

Este módulo reúne os comportamentos comuns a todas as telas. O conteúdo de cada tela está na seção 4.1.

#### TABELA — REQUISITOS COMUNS DAS TELAS

A tabela descreve os requisitos que valem para todas as telas.


| ID   | Requisito                                                                                                                                                                                                                                                                                                                                                                                                                         | Perfis | Regras relacionadas |
| ---- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ | ------------------- |
| RF26 | Controlar o acesso nas telas. Toda tela, exceto a de login, confere o token ao abrir e, sem token válido, volta para a tela de login. O menu mostra só as telas do perfil, o login e o nome do perfil de quem entrou e o botão Sair; esconder o link é apenas conforto, porque quem barra o acesso é a API (403).                                                                                                            | Todos  | RN19, RN20          |
| RF27 | Mostrar mensagens ao usuário. Todas as telas, exceto a de login e a de início, mostram sucesso em verde e erro em vermelho no topo, e as mensagens de erro da API (400, 404 e 409) aparecem como vieram. O código 401 mostra "Seu login venceu. Saia e entre de novo.", o 403 mostra "Seu perfil não tem permissão para isso." e a falta de conexão mostra "Não foi possível falar com o servidor." Desativar produto e desativar conta pedem confirmação antes. A tela de login tem mensagens próprias, descritas na seção 4.1, e a de início não mostra mensagens. | Todos  | Não se aplica      |

## 4. REQUISITOS DE INTERFACE

Esta seção descreve as interfaces do sistema com o usuário (telas) e com outros programas (API REST), além do formato das respostas de erro.

### 4.1 INTERFACES COM O USUÁRIO

O sistema tem sete telas, todas páginas HTML servidas pela própria aplicação e escritas em português. As datas aparecem como dd/mm/aaaa, e as datas com hora como dd/mm/aaaa hh:mm.

#### TABELA — TELAS DO SISTEMA

A tabela lista cada tela, o arquivo, os perfis que a veem no menu e o que ela contém.


| Tela             | Arquivo                           | Perfis no menu                          | Conteúdo                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| ---------------- | --------------------------------- | --------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Login            | index.html (também abre na raiz) | Pública                                | Campos de login e senha e botão Entrar. Ao abrir, apaga o token guardado. Em 401 mostra "Login ou senha incorretos."; em qualquer outra falha, avisa que não foi possível falar com o servidor.                                                                                                                                                                                                                                                                                                                                                                                                           |
| Início          | inicio.html                       | Todos                                   | Mostra o login e o perfil de quem entrou e orienta a usar o menu.                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| Produtos         | produtos.html                     | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | Tabela com todos os produtos, ativos e inativos (código, nome, categoria, apresentação, concentração, unidade, estoque mínimo, situação e ações), com botão Lotes para todos. O formulário de novo produto aparece só para FARMACEUTICO e FARMACEUTICO_RT, e os botões Alterar e Desativar aparecem só para esses perfis e só em produtos ativos. O quadro de lotes do produto escolhido mostra número, fabricante, validade, quantidade, entrada e situação, com os lotes vencidos marcados como "(vencido)" e destacados em vermelho, conforme a data do computador de quem usa a tela. |
| Entrada e saída | movimentacoes.html                | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | Formulários "Chegada de lote novo" (só para FARMACEUTICO e FARMACEUTICO_RT), "Entrada em lote que já existe" e "Saída para um setor", com listas só de produtos ativos. Na entrada, a lista de lotes mostra os lotes ativos do produto com número, validade e saldo; na saída, a mensagem de sucesso diz quanto saiu de cada lote. Abaixo, a tabela das 10 movimentações mais recentes tem a coluna Estorno, que mostra "Estornada" nas já estornadas e, para FARMACEUTICO_RT, o botão Estornar nas demais que não são estorno; o botão pede o motivo.                                         |
| Alertas          | alertas.html                      | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | Quatro quadros, cada um com a sua contagem, para lotes vencidos, lotes a vencer, produtos esgotados e produtos perto de esgotar. Quadro sem itens mostra "Nenhum alerta deste tipo."                                                                                                                                                                                                                                                                                                                                                                                                                         |
| Histórico       | historico.html                    | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | Filtros por produto, lote (a lista depende do produto escolhido), tipo, data inicial e data final, com botões Filtrar e Limpar filtros. Mostra a quantidade encontrada e a tabela com número, data e hora, tipo, produto, lote, quantidade, detalhe (setor na saída; origem e motivo no estorno) e quem registrou. Não tem botão de estorno.                                                                                                                                                                                                                                                            |
| Usuários        | usuarios.html                     | FARMACEUTICO_RT, ADMINISTRADOR          | Formulário de nova conta e de alteração, com o login travado e a senha opcional na alteração (senha vazia não muda). Tabela com nome, login, perfil, situação, data de criação e as ações Alterar e Desativar ou Reativar.                                                                                                                                                                                                                                                                                                                                                                       |

### 4.2 INTERFACE DA API REST

A API usa o prefixo `/api` e recebe e devolve dados em JSON. Nas rotas protegidas, o token vai no cabeçalho `Authorization`, no formato `Bearer <token>`. A documentação da API segue o padrão OpenAPI e pode ser consultada e testada na página do Swagger UI, que tem um botão para informar o token.

#### TABELA — ROTAS DA API REST

A tabela lista cada rota, os perfis que podem chamá-la, a resposta de sucesso e o requisito funcional atendido. As recusas possíveis seguem a seção 4.3.


| Método | Rota                                                                                     | Perfis                                  | Sucesso                                                | RF   |
| ------- | ---------------------------------------------------------------------------------------- | --------------------------------------- | ------------------------------------------------------ | ---- |
| POST    | `/api/login`                                                                             | Pública                                | 200 com o token                                        | RF01 |
| GET     | `/api/eu`                                                                                | Qualquer perfil autenticado             | 200 com login e perfil                                 | RF02 |
| POST    | `/api/usuarios`                                                                          | FARMACEUTICO_RT, ADMINISTRADOR          | 201 com a conta criada                                 | RF04 |
| GET     | `/api/usuarios`                                                                          | FARMACEUTICO_RT, ADMINISTRADOR          | 200 com a lista de contas                              | RF05 |
| GET     | `/api/usuarios/{id}`                                                                     | FARMACEUTICO_RT, ADMINISTRADOR          | 200 com a conta                                        | RF06 |
| PUT     | `/api/usuarios/{id}`                                                                     | FARMACEUTICO_RT, ADMINISTRADOR          | 200 com a conta alterada                               | RF07 |
| PUT     | `/api/usuarios/{id}/senha`                                                               | FARMACEUTICO_RT, ADMINISTRADOR          | 204 sem corpo                                          | RF08 |
| DELETE  | `/api/usuarios/{id}`                                                                     | FARMACEUTICO_RT, ADMINISTRADOR          | 204 sem corpo                                          | RF09 |
| POST    | `/api/usuarios/{id}/reativacao`                                                          | FARMACEUTICO_RT, ADMINISTRADOR          | 200 com a conta reativada                              | RF10 |
| POST    | `/api/produtos`                                                                          | FARMACEUTICO, FARMACEUTICO_RT           | 201 com o produto criado                               | RF11 |
| GET     | `/api/produtos` (filtro opcional `ativo`)                                                | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 200 com a lista de produtos                            | RF12 |
| GET     | `/api/produtos/{id}`                                                                     | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 200 com o produto                                      | RF13 |
| PUT     | `/api/produtos/{id}`                                                                     | FARMACEUTICO, FARMACEUTICO_RT           | 200 com o produto alterado                             | RF14 |
| DELETE  | `/api/produtos/{id}`                                                                     | FARMACEUTICO, FARMACEUTICO_RT           | 204 sem corpo                                          | RF15 |
| POST    | `/api/lotes`                                                                             | FARMACEUTICO, FARMACEUTICO_RT           | 201 com o lote criado                                  | RF16 |
| GET     | `/api/lotes` (filtro opcional `produtoId`)                                               | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 200 com a lista de lotes                               | RF17 |
| GET     | `/api/lotes/{id}`                                                                        | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 200 com o lote                                         | RF18 |
| PUT     | `/api/lotes/{id}`                                                                        | FARMACEUTICO, FARMACEUTICO_RT           | 200 com o lote alterado                                | RF19 |
| DELETE  | `/api/lotes/{id}`                                                                        | FARMACEUTICO, FARMACEUTICO_RT           | 204 sem corpo                                          | RF20 |
| POST    | `/api/movimentacoes/entradas`                                                            | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 201 com a movimentação                               | RF21 |
| POST    | `/api/movimentacoes/saidas`                                                              | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 201 com a lista de movimentações, uma por lote usado | RF22 |
| POST    | `/api/movimentacoes/{id}/estornos`                                                       | FARMACEUTICO_RT                         | 201 com o estorno                                      | RF23 |
| GET     | `/api/movimentacoes` (filtros opcionais `produtoId`, `loteId`, `tipo`, `inicio` e `fim`) | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 200 com a lista de movimentações                     | RF24 |
| GET     | `/api/alertas`                                                                           | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT | 200 com as quatro listas de alertas                    | RF25 |

Algumas rotas respondem sem token. São públicas a rota `POST /api/login`, as rotas de saúde e de métricas (`/actuator/health` e `/actuator/prometheus`), as páginas da documentação (`/swagger-ui.html`, `/swagger-ui/**` e `/v3/api-docs/**`) e os arquivos das telas (`/`, `/*.html`, `/css/**` e `/js/**`). Os arquivos das telas são públicos, mas os dados que elas mostram só chegam pela API, com token. Qualquer outra rota exige token válido, e o que não está liberado para um perfil é negado.

### 4.3 RESPOSTAS DE ERRO

As regras de acesso e de negócio da API usam cinco códigos de erro. Os códigos 400, 404 e 409 trazem um corpo com o mesmo formato, e os códigos 401 e 403 voltam sem corpo.

#### TABELA — CÓDIGOS DE ERRO

A tabela mostra quando cada código ocorre e o que vem no corpo da resposta.


| Código | Quando ocorre                                                                                                                                                                                                                                                                                                              | Corpo da resposta                                                                                                                                                                                          |
| ------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 400     | Campo obrigatório ausente, texto acima do tamanho, número fora da faixa, JSON malformado ou parâmetro em formato errado, como data fora do formato AAAA-MM-DD ou tipo inexistente.                                                                                                                                      | Objeto de erro. Na validação, as mensagens de todos os campos com problema vêm juntas; em JSON malformado ou parâmetro inválido, a mensagem é "Requisição inválida ou formato de dado incorreto." |
| 401     | Rota protegida sem token, com token inválido ou com token vencido. No login, credenciais inválidas, login ou senha ausentes ou conta inativa.                                                                                                                                                                            | Sem corpo.                                                                                                                                                                                                 |
| 403     | Token válido, mas o perfil não tem permissão para a rota.                                                                                                                                                                                                                                                               | Sem corpo.                                                                                                                                                                                                 |
| 404     | Registro inexistente, seja produto, lote, movimentação ou conta de usuário.                                                                                                                                                                                                                                             | Objeto de erro, com mensagem que indica o registro não encontrado.                                                                                                                                        |
| 409     | Regra de negócio violada, como código interno, número de lote ou login repetido, lote para produto inativo, movimentação em lote inativo, saldo insuficiente, lote vencido, movimentação já estornada, estorno de estorno, desativação da própria conta, conta inativa ou sem perfil de estoque ao movimentar e conta que deixou de ser FARMACEUTICO_RT ao estornar. | Objeto de erro, com a mensagem da regra violada.                                                                                                                                                           |

#### TABELA — CAMPOS DO OBJETO DE ERRO

A tabela descreve os campos do objeto de erro devolvido nos códigos 400, 404 e 409.


| Campo      | Conteúdo                                                                      |
| ---------- | ------------------------------------------------------------------------------ |
| `status`   | Número do código HTTP (400, 404 ou 409).                                     |
| `erro`     | Nome padrão do código HTTP, em inglês (Bad Request, Not Found ou Conflict). |
| `mensagem` | Texto em português que explica o problema.                                    |
| `momento`  | Data e hora em que o erro foi gerado.                                          |

## 5. REQUISITOS DE DADOS

Os dados ficam em quatro tabelas do PostgreSQL: `usuario`, `produto`, `lote` e `movimentacao`. A classe `MovimentacaoEstoque` é gravada na tabela `movimentacao`. Na API, os campos aparecem com nomes no formato camelCase, como `codigoInterno` e `produtoId`, e o hash da senha nunca é devolvido.

Em todos os campos de texto, exceto a senha, os espaços no início e no fim são removidos antes da gravação. A concentração do produto enviada em branco é gravada sem valor (nula). Os identificadores (`id`) são gerados pelo banco.

### 5.1 USUÁRIO

A tabela `usuario` guarda as contas de acesso ao sistema.

#### TABELA — CAMPOS DE USUÁRIO

A tabela descreve as restrições de cada campo da conta de usuário.


| Campo           | Tipo      | Tamanho ou faixa    | Obrigatório | Regra                                                                                                     |
| --------------- | --------- | ------------------- | ------------ | --------------------------------------------------------------------------------------------------------- |
| `id`            | BIGINT    | Gerado pelo banco   | Sim          | Chave primária.                                                                                          |
| `nome_completo` | VARCHAR   | Até 150 caracteres | Sim          | Pode ser alterado (RF07).                                                                                 |
| `login`         | VARCHAR   | Até 60 caracteres  | Sim          | Único e imutável depois da criação (RN18).                                                            |
| `senha_hash`    | VARCHAR   | Até 100 caracteres | Sim          | Guarda só o hash BCrypt. A senha digitada tem de 8 a 30 caracteres e nunca é devolvida pela API (RN18). |
| `perfil`        | VARCHAR   | Até 20 caracteres  | Sim          | AUXILIAR, FARMACEUTICO, FARMACEUTICO_RT ou ADMINISTRADOR (RN19).                                          |
| `ativo`         | BOOLEAN   | Verdadeiro ou falso | Sim          | Nasce verdadeiro e muda na desativação e na reativação (RN08).                                        |
| `criado_em`     | TIMESTAMP | Data e hora         | Sim          | Preenchido automaticamente na criação.                                                                  |

### 5.2 PRODUTO

A tabela `produto` guarda o cadastro de medicamentos e insumos.

#### TABELA — CAMPOS DE PRODUTO

A tabela descreve as restrições de cada campo do produto.


| Campo                | Tipo      | Tamanho ou faixa              | Obrigatório | Regra                                                           |
| -------------------- | --------- | ----------------------------- | ------------ | --------------------------------------------------------------- |
| `id`                 | BIGINT    | Gerado pelo banco             | Sim          | Chave primária.                                                |
| `codigo_interno`     | VARCHAR   | Até 30 caracteres            | Sim          | Único, também na alteração (RN11).                          |
| `nome`               | VARCHAR   | Até 150 caracteres           | Sim          | Define a ordem das listas de produtos.                          |
| `categoria`          | VARCHAR   | Até 20 caracteres            | Sim          | MEDICAMENTO ou INSUMO.                                          |
| `forma_apresentacao` | VARCHAR   | Até 60 caracteres            | Sim          | Forma em que o produto é apresentado.                          |
| `concentracao`       | VARCHAR   | Até 60 caracteres            | Não         | Texto em branco é gravado como nulo.                           |
| `unidade_medida`     | VARCHAR   | Até 30 caracteres            | Sim          | Unidade em que as quantidades são contadas.                    |
| `estoque_minimo`     | INTEGER   | Inteiro maior ou igual a zero | Sim          | Base do alerta de produto perto de esgotar (RN05, RN16).        |
| `ativo`              | BOOLEAN   | Verdadeiro ou falso           | Sim          | Nasce verdadeiro; a desativação não tem reativação (RN08). |
| `criado_em`          | TIMESTAMP | Data e hora                   | Sim          | Preenchido automaticamente na criação.                        |
| `atualizado_em`      | TIMESTAMP | Data e hora                   | Sim          | Atualizado automaticamente a cada alteração do registro.      |

### 5.3 LOTE

A tabela `lote` guarda os lotes de cada produto e a quantidade atual de cada um.

#### TABELA — CAMPOS DE LOTE

A tabela descreve as restrições de cada campo do lote.


| Campo              | Tipo      | Tamanho ou faixa                   | Obrigatório | Regra                                                                                               |
| ------------------ | --------- | ---------------------------------- | ------------ | --------------------------------------------------------------------------------------------------- |
| `id`               | BIGINT    | Gerado pelo banco                  | Sim          | Chave primária.                                                                                    |
| `produto_id`       | BIGINT    | Referência a `produto`            | Sim          | Produto existente e ativo no cadastro do lote; não muda depois (RN13, RN14).                       |
| `numero_lote`      | VARCHAR   | Até 60 caracteres                 | Sim          | Único dentro do mesmo produto (RN12).                                                              |
| `fabricante`       | VARCHAR   | Até 150 caracteres                | Sim          | Fabricante do lote.                                                                                 |
| `data_validade`    | DATE      | Data, no formato AAAA-MM-DD na API | Sim          | O lote vale até o último dia da validade e está vencido a partir do dia seguinte (RN03).         |
| `quantidade_atual` | INTEGER   | Inteiro maior ou igual a zero      | Sim          | Começa com a quantidade inicial, maior que zero, e só muda por movimentação (RN02, RN13, RN14). |
| `data_entrada`     | TIMESTAMP | Data e hora                        | Sim          | Momento do cadastro, preenchido pelo sistema; desempata a ordem FEFO (RN01, RN13).                  |
| `ativo`            | BOOLEAN   | Verdadeiro ou falso                | Sim          | Nasce verdadeiro; a desativação não tem reativação (RN08, RN15).                               |

### 5.4 MOVIMENTAÇÃO

A tabela `movimentacao` guarda cada entrada, saída e estorno. Os registros só são incluídos, nunca alterados ou apagados.

#### TABELA — CAMPOS DE MOVIMENTAÇÃO

A tabela descreve as restrições de cada campo da movimentação.


| Campo                    | Tipo      | Tamanho ou faixa            | Obrigatório   | Regra                                                                     |
| ------------------------ | --------- | --------------------------- | -------------- | ------------------------------------------------------------------------- |
| `id`                     | BIGINT    | Gerado pelo banco           | Sim            | Chave primária; aparece nas telas como número da movimentação.        |
| `lote_id`                | BIGINT    | Referência a `lote`        | Sim            | Lote movimentado (RN09).                                                  |
| `tipo`                   | VARCHAR   | Até 20 caracteres          | Sim            | ENTRADA, SAIDA ou ESTORNO.                                                |
| `quantidade`             | INTEGER   | Inteiro maior que zero      | Sim            | Quantidade movimentada (RN16).                                            |
| `setor_destino`          | VARCHAR   | Até 100 caracteres         | Só na saída  | Setor que recebeu os itens (RN09).                                        |
| `movimentacao_origem_id` | BIGINT    | Referência a `movimentacao` | Só no estorno | Movimentação estornada; cada uma só pode ser estornada uma vez (RN10). |
| `motivo`                 | VARCHAR   | Até 255 caracteres         | Só no estorno | Justificativa do estorno (RN10).                                          |
| `registrado_por_id`      | BIGINT    | Referência a `usuario`     | Sim            | Usuário logado que registrou a movimentação (RN09).                    |
| `registrado_em`          | TIMESTAMP | Data e hora                 | Sim            | Momento do registro, preenchido automaticamente (RN09).                   |

### 5.5 REGRAS GARANTIDAS PELO BANCO DE DADOS

O banco repete parte das regras como segunda proteção, mesmo que a aplicação já as confira antes de gravar.

#### TABELA — REGRAS GARANTIDAS PELO BANCO DE DADOS

A tabela lista as regras que o próprio banco garante e o mecanismo usado.


| Regra                                       | Tabela                 | Mecanismo                                                             |
| ------------------------------------------- | ---------------------- | --------------------------------------------------------------------- |
| Código interno único                      | `produto`              | UNIQUE em `codigo_interno`                                            |
| Login único                                | `usuario`              | UNIQUE em `login`                                                     |
| Número de lote único por produto          | `lote`                 | UNIQUE em (`produto_id`, `numero_lote`)                               |
| Estoque mínimo não negativo               | `produto`              | CHECK (`estoque_minimo` >= 0)                                         |
| Quantidade do lote não negativa            | `lote`                 | CHECK (`quantidade_atual` >= 0)                                       |
| Quantidade da movimentação maior que zero | `movimentacao`         | CHECK (`quantidade` > 0)                                              |
| Campos obrigatórios preenchidos            | Todas                  | NOT NULL nas colunas marcadas como obrigatórias nas tabelas acima    |
| Tamanho máximo dos textos                  | Todas                  | Tamanho declarado em cada coluna VARCHAR                              |
| Referências válidas                       | `lote`, `movimentacao` | Chaves estrangeiras para `produto`, `lote`, `usuario` e `movimentacao` |

Outras regras são garantidas só pela aplicação, e o banco não as confere. Entre elas estão a proibição de alterar ou apagar movimentações, a ausência de exclusão física de produtos, lotes e contas, o limite de um estorno por movimentação (não há UNIQUE em `movimentacao_origem_id`), a obrigatoriedade de `setor_destino` na saída e de `motivo` e `movimentacao_origem_id` no estorno, os valores aceitos em `perfil`, `categoria` e `tipo`, o tamanho da senha, a regra FEFO e a recusa de saída de lote vencido.

### 5.6 CARGAS INICIAIS DAS MIGRAÇÕES

O banco é criado e preenchido por três migrações Flyway, aplicadas em ordem quando a aplicação inicia.

#### TABELA — CARGAS INICIAIS DAS MIGRAÇÕES

A tabela descreve o que cada migração faz.


| Migração | Arquivo                       | Conteúdo                                                                                                                                                                                                                                                                                                             |
| ---------- | ----------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| V1         | V1__cria_tabelas.sql          | Cria as tabelas `usuario`, `produto`, `lote` e `movimentacao`, com chaves primárias, chaves estrangeiras, restrições UNIQUE e CHECK.                                                                                                                                                                               |
| V2         | V2__usuarios_iniciais.sql     | Cria uma conta inicial para cada perfil, todas ativas, com a senha guardada só como hash BCrypt.                                                                                                                                                                                                                     |
| V3         | V3__dados_de_demonstracao.sql | Carrega dados de demonstração com 5 produtos (3 medicamentos e 2 insumos), 7 lotes e 12 movimentações (7 entradas, 4 saídas e 1 estorno). As datas são calculadas a partir do dia em que o banco é criado, e, num banco recém-criado, cada um dos quatro quadros do painel de alertas tem pelo menos um item. |

## 6. REQUISITOS NÃO FUNCIONAIS

Os requisitos não funcionais descrevem as qualidades do sistema e as restrições que valem para todas as funções.

### TABELA — REQUISITOS NÃO FUNCIONAIS

A tabela lista cada requisito não funcional com a sua categoria.


| ID    | Categoria                     | Requisito                                                                                                                                                                                                                                                                                                |
| ----- | ----------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| RNF01 | Segurança                    | Toda rota da API, exceto as rotas públicas listadas na seção 4.2, exige token de acesso válido, e o que não está liberado para um perfil é negado.                                                                                                                                                |
| RNF02 | Segurança                    | O token é um JWT assinado com HMAC SHA-256 (HS256) e válido por 8 horas, e o servidor não guarda sessão.                                                                                                                                                                                             |
| RNF03 | Segurança                    | As senhas são guardadas apenas como hash BCrypt (custo 10), e a API nunca devolve a senha nem o hash.                                                                                                                                                                                                   |
| RNF04 | Segurança                    | A permissão de cada rota é conferida pelo perfil gravado no token no momento da entrada. Nas movimentações, o sistema confere também no banco se a conta está ativa e se o perfil atual tem acesso ao estoque e, no estorno, se o perfil atual é FARMACEUTICO_RT.                                                                                                              |
| RNF05 | Segurança                    | A chave de assinatura do token e a senha do banco vêm de variáveis de ambiente ou de um arquivo .env local, fora do Git, e não ficam no repositório.                                                                                                                                                 |
| RNF06 | Segurança                    | No navegador, o token fica guardado só na aba (sessionStorage), vai apenas no cabeçalho Authorization e nunca em cookie. Os textos vindos da API são exibidos como texto puro, nunca como HTML, e a proteção CSRF fica desativada porque a API não usa sessão nem cookie.                         |
| RNF07 | Segurança                    | Login inexistente, senha errada e conta inativa recebem a mesma resposta (401), sem revelar o motivo da recusa.                                                                                                                                                                                          |
| RNF08 | Integridade                   | Cada operação de escrita é atômica, ou seja, é gravada inteira ou não é gravada. Uma saída que usa vários lotes e a chegada de lote novo com a sua entrada inicial seguem essa regra.                                                                                                           |
| RNF09 | Integridade                   | O banco repete as regras essenciais (valores únicos, quantidades não negativas, chaves estrangeiras e campos obrigatórios) como segunda proteção, conforme a seção 5.5.                                                                                                                           |
| RNF10 | Integridade                   | A estrutura do banco é versionada por migrações Flyway, e o Hibernate só valida o esquema, sem nunca alterá-lo sozinho.                                                                                                                                                                             |
| RNF11 | Usabilidade                   | Telas e mensagens em português, datas exibidas como dd/mm/aaaa, layout responsivo com Bootstrap, confirmação antes de desativar produto ou conta e menu só com as telas do perfil.                                                                                                                   |
| RNF12 | Interoperabilidade            | API REST com JSON, documentada em OpenAPI, com página interativa (Swagger UI) que permite informar o token e testar as rotas.                                                                                                                                                                           |
| RNF13 | Padronização de erros       | Os erros 400, 404 e 409 das rotas da seção 4.2 seguem o mesmo formato (status, erro, mensagem e momento), com mensagem em português, e os erros 401 e 403 voltam sem corpo.                                                                                                                                                    |
| RNF14 | Observabilidade               | A aplicação expõe, sem token, as rotas de saúde e de métricas no formato do Prometheus. No ambiente local, o Prometheus coleta essas métricas a cada 5 segundos.                                                                                                                                   |
| RNF15 | Manutenibilidade              | O código é organizado em camadas. A formatação Google Java Format é conferida pelo Spotless, os padrões de código pelo Checkstyle, e o build falha se houver violação.                                                                                                                          |
| RNF16 | Testabilidade                 | Há testes automatizados de entidades, serviços, controladores, regras de acesso e gravação no banco, com JUnit, Mockito, MockMvc e testes com banco real.                                                                                                                                            |
| RNF17 | Qualidade contínua           | A integração contínua no GitHub Actions compila, confere formatação e padrões e roda os testes com PostgreSQL real a cada envio para a main e a cada pull request que altere a pasta backend ou o próprio arquivo da integração contínua. Em caso de falha, os relatórios de teste ficam guardados. |
| RNF18 | Portabilidade e implantação | A imagem Docker é multi-stage, com Java 25, e executa com usuário sem privilégio de administrador e fuso horário de São Paulo. O banco e o Prometheus sobem com Docker Compose.                                                                                                                     |
| RNF19 | Configurabilidade             | O prazo do alerta de vencimento é configurável, com padrão de 30 dias, e a conexão com o banco e a chave do token são definidas por variáveis de ambiente.                                                                                                                                         |

## 7. MATRIZ DE RASTREABILIDADE

A matriz liga os [requisitos de negócio](brd.md#6-requisitos-de-negócio) do BRD às [regras de negócio](brd.md#7-regras-de-negócio) que os detalham e aos requisitos funcionais que os atendem.

### TABELA — MATRIZ DE RASTREABILIDADE

A tabela mostra, para cada RQ, as RN e os RF relacionados.


| RQ   | RN                           | RF                                                                     |
| ---- | ---------------------------- | ---------------------------------------------------------------------- |
| RQ01 | RN04, RN12, RN13, RN14, RN15 | RF16, RF17, RF18, RF19, RF20                                           |
| RQ02 | RN02, RN07, RN13, RN14, RN16 | RF16, RF19, RF21, RF22, RF23                                           |
| RQ03 | RN09, RN17                   | RF16, RF21, RF22, RF23, RF24                                           |
| RQ04 | RN01, RN03, RN06             | RF22, RF25                                                             |
| RQ05 | RN02, RN04, RN05             | RF22, RF25                                                             |
| RQ06 | RN17, RN18, RN19, RN20       | RF01, RF02, RF03, RF04, RF05, RF06, RF07, RF08, RF09, RF10, RF26, RF27 |
| RQ07 | RN07, RN08, RN09, RN10       | RF23, RF24                                                             |
| RQ08 | RN08, RN11, RN13, RN16       | RF11, RF12, RF13, RF14, RF15                                           |

## 8. REQUISITOS E REGRAS DE NEGÓCIO

Para evitar duplicação entre documentos, os requisitos de negócio (RQ01 a RQ08) e as regras operacionais de negócio (RN01 a RN20) são mantidos no [BRD](brd.md) e rastreados nesta SRS nas seções [3](#3-requisitos-funcionais), [5.5](#55-regras-garantidas-pelo-banco-de-dados) e [7](#7-matriz-de-rastreabilidade). Eles estão organizados nas seções abaixo do BRD.

- [Seção 6 — Requisitos de Negócio](brd.md#6-requisitos-de-negócio): necessidades de negócio atendidas pelo sistema (RQ01 a RQ08).
- [Seção 7 — Regras de Negócio](brd.md#7-regras-de-negócio): regras operacionais válidas em todas as funções (RN01 a RN20), divididas em cinco grupos:
  - [7.1 Saída de estoque e validade](brd.md#71-saída-de-estoque-e-validade) (RN01 a RN03).
  - [7.2 Saldo e alertas](brd.md#72-saldo-e-alertas) (RN04 a RN06).
  - [7.3 Produtos, lotes e exclusão lógica](brd.md#73-produtos-lotes-e-exclusão-lógica) (RN08 e RN11 a RN15).
  - [7.4 Movimentações e histórico](brd.md#74-movimentações-e-histórico) (RN07, RN09, RN10 e RN16).
  - [7.5 Contas e acesso](brd.md#75-contas-e-acesso) (RN17 a RN20).

## 9. MODELOS E DIAGRAMAS

Os modelos visuais do sistema, em notação UML e entidade-relacionamento, estão reunidos em [docs/diagramas.md](diagramas.md), e os respectivos códigos-fonte em Mermaid ficam em [docs/mermaid/](mermaid/).

### TABELA — MODELOS E DIAGRAMAS

A tabela relaciona cada seção do documento de diagramas ao conteúdo modelado.


| Modelo ou diagrama                                                                            | Conteúdo                                                                                                                                 |
| --------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
| [1. Diagrama de casos de uso](diagramas.md#1-diagrama-de-casos-de-uso)                        | Atores por perfil, casos de uso UC01 a UC12 (com UC06A e UC09A) e relação de cada caso de uso com os requisitos funcionais.              |
| [2. Diagramas de classes](diagramas.md#2-diagramas-de-classes)                                | Classes de domínio, classes das camadas da aplicação (estoque e acesso/contas) e hierarquia de exceções com códigos HTTP.                |
| [3. Diagrama de entidade-relacionamento](diagramas.md#3-diagrama-de-entidade-relacionamento)  | Tabelas `usuario`, `produto`, `lote` e `movimentacao`, colunas, chaves, restrições e cardinalidades.                                     |
| [4. Diagramas de sequência](diagramas.md#4-diagramas-de-sequência)                            | Troca de mensagens na entrada no sistema, chegada de lote novo, saída por FEFO, estorno de movimentação e consulta ao painel de alertas. |
| [5. Diagrama de atividades](diagramas.md#5-diagrama-de-atividades)                            | Fluxo de decisões e validações na saída de estoque pela regra FEFO.                                                                      |
| [6. Diagramas de estados](diagramas.md#6-diagramas-de-estados)                                | Estados e transições do lote (situação cadastral e validade) e da movimentação (registrada, estornada e estorno registrado).             |
| [7. Diagrama de arquitetura em camadas](diagramas.md#7-diagrama-de-arquitetura-em-camadas)    | Organização MVC adaptada para API REST, pacotes da aplicação e caminho do pedido da tela ao PostgreSQL.                                  |
| [8. Diagrama de implantação](diagramas.md#8-diagrama-de-implantação)                          | Ambiente de execução com navegador, aplicação Spring Boot, PostgreSQL 18 e Prometheus via Docker Compose, além da integração contínua.   |

## 10. CRITÉRIOS DE ACEITAÇÃO

A comprovação de que os requisitos desta SRS foram implementados corretamente depende do cumprimento conjunto das três condições abaixo.

- Atendimento aos resultados esperados, às regras de validação, às permissões por perfil e aos códigos HTTP especificados em cada requisito funcional da [seção 3](#3-requisitos-funcionais) e nos contratos de telas, rotas e respostas de erro da [seção 4](#4-requisitos-de-interface).
- Aprovação integral da compilação, das verificações estáticas de formatação e padrões de código (Spotless e Checkstyle) e da suíte de testes automatizados com PostgreSQL real na execução de `./mvnw verify`, tanto localmente quanto na integração contínua, conforme os requisitos RNF15, RNF16 e RNF17 da [seção 6](#6-requisitos-não-funcionais).
- Aprovação dos cenários automatizados (CT01 a CT88) e dos cenários manuais das telas (CM01 a CM18) descritos em [cenarios-de-teste.md](cenarios-de-teste.md), organizados em:
  - [Estratégia de testes](cenarios-de-teste.md#2-estratégia-de-testes): tipos de teste (unitários, integração com banco, controlador isolado, ponta a ponta da API e manual pelas telas) e ambiente necessário.
  - [Cenários automatizados](cenarios-de-teste.md#3-cenários-automatizados): 88 cenários (CT01 a CT88) ligados aos métodos JUnit que os executam.
  - [Cenários manuais das telas](cenarios-de-teste.md#4-cenários-manuais-das-telas): 18 roteiros passo a passo no navegador (CM01 a CM18).
  - [Cobertura dos requisitos](cenarios-de-teste.md#5-cobertura-dos-requisitos): mapeamento de cada RF (RF01 a RF27) e dos RNF verificáveis por teste para os cenários correspondentes.

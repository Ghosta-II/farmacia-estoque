# SISTEMA DE CONTROLE DE ESTOQUE — FARMÁCIA HOSPITALAR

Sistema web que controla a entrada, a saída e a validade dos medicamentos e insumos de uma farmácia hospitalar, sempre por lote. Cada movimentação fica registrada com o lote, a quantidade, o responsável e o momento em que foi feita.

## SUMÁRIO

O sumário lista as seções deste documento, na ordem em que aparecem.

1. [Sobre o projeto](#1-sobre-o-projeto)
2. [Funcionalidades](#2-funcionalidades)
3. [Perfis de acesso](#3-perfis-de-acesso)
4. [Tecnologias](#4-tecnologias)
5. [Arquitetura](#5-arquitetura)
6. [Estrutura do repositório](#6-estrutura-do-repositório)
7. [Como executar](#7-como-executar)
   - [7.1 Pré-requisitos](#71-pré-requisitos)
   - [7.2 Obter o código](#72-obter-o-código)
   - [7.3 Configuração](#73-configuração)
   - [7.4 Execução com o Maven](#74-execução-com-o-maven)
   - [7.5 Execução com a imagem do Docker Hub](#75-execução-com-a-imagem-do-docker-hub)
   - [7.6 Acesso](#76-acesso)
   - [7.7 Dados iniciais](#77-dados-iniciais)
8. [Testes e qualidade](#8-testes-e-qualidade)
9. [Imagem Docker](#9-imagem-docker)
10. [Documentação](#10-documentação)
11. [Padrão de branches e commits](#11-padrão-de-branches-e-commits)

## 1. SOBRE O PROJETO

O sistema ajuda a farmácia a evitar dois problemas: a falta de itens e a perda de produtos que vencem parados no estoque. Para isso, a saída escolhe sozinha os lotes que vencem primeiro (regra FEFO), e um painel de alertas avisa sobre lotes vencidos ou a vencer e produtos esgotados ou perto de esgotar. Todo o histórico fica disponível para consulta e não pode ser alterado; um erro é corrigido por estorno.

O projeto tem três partes. As telas são acessadas pelo navegador, a API REST aplica as regras de negócio e o banco de dados PostgreSQL guarda as informações. As telas e a API são servidas pela mesma aplicação Spring Boot.

## 2. FUNCIONALIDADES

As funções abaixo estão disponíveis nas telas e na API, de acordo com o perfil de quem entrou no sistema.

### TABELA — FUNCIONALIDADES

Cada linha resume uma área do sistema.

| Área | O que o sistema faz |
|---|---|
| Acesso | Entrada com login e senha, acesso válido por 8 horas e menu apenas com as telas do perfil |
| Contas de usuário | Criação, consulta, alteração de nome e perfil, troca de senha, desativação e reativação de contas |
| Produtos | Cadastro, consulta, alteração e desativação de medicamentos e insumos |
| Lotes | Registro da chegada de lote novo, com entrada automática da quantidade inicial, e consulta dos lotes de cada produto |
| Entradas | Registro de nova quantidade em um lote já cadastrado |
| Saídas | Registro da saída para um setor do hospital, com escolha automática dos lotes pela regra FEFO |
| Estornos | Correção de uma movimentação por meio de uma nova movimentação ligada à original |
| Histórico | Consulta das movimentações com filtros por produto, lote, tipo e período |
| Painel de alertas | Lotes vencidos, lotes a vencer em até 30 dias, produtos esgotados e produtos perto de esgotar |

## 3. PERFIS DE ACESSO

Cada conta tem um único perfil, e o perfil define o que a pessoa pode fazer. Não existe autocadastro: as contas são criadas pelo Farmacêutico RT ou pelo Administrador.

### TABELA — PERFIS DE ACESSO

A tabela resume as permissões de cada perfil. A matriz completa está no BRD.

| Perfil | O que pode fazer |
|---|---|
| Auxiliar | Consulta produtos, lotes, histórico e alertas; registra entrada em lote existente e saída para setor |
| Farmacêutico | Tudo o que o Auxiliar faz, mais cadastrar, alterar e desativar produtos e lotes |
| Farmacêutico RT | Tudo o que o Farmacêutico faz, mais estornar movimentações e gerenciar contas de usuário |
| Administrador | Apenas gerenciar contas de usuário, sem acesso ao estoque |

## 4. TECNOLOGIAS

O backend é escrito em Java com Spring Boot, e as telas usam HTML, CSS e JavaScript puro. A qualidade do código é conferida a cada build e na integração contínua.

### TABELA — TECNOLOGIAS

A tabela lista as principais tecnologias e as versões usadas no projeto.

| Camada | Tecnologia | Versão |
|---|---|---|
| Linguagem | Java (Eclipse Temurin) | 25 |
| Framework | Spring Boot (Web MVC, Data JPA, Validation, Security) | 4.1.2 |
| Banco de dados | PostgreSQL | 18 |
| Migrações | Flyway | Gerenciada pelo Spring Boot |
| Segurança | Spring Security com token JWT (HS256) e senhas em BCrypt | Gerenciada pelo Spring Boot |
| Documentação da API | springdoc-openapi (Swagger UI) | 3.0.2 |
| Observabilidade | Spring Boot Actuator, Prometheus e Grafana | Prometheus v3.16.0, Grafana 13.3.1 |
| Telas | HTML, CSS e JavaScript puro com Bootstrap | Bootstrap 5.3.9 |
| Build | Maven com Maven Wrapper | Maven 3.10.1 |
| Qualidade | Spotless (google-java-format) e Checkstyle | Spotless 3.11.0, Checkstyle 14.4.0 |
| Testes | JUnit, Mockito e MockMvc | Gerenciadas pelo Spring Boot |
| Contêineres | Docker e Docker Compose | Não se aplica |
| Integração contínua | GitHub Actions | Não se aplica |

## 5. ARQUITETURA

O backend segue uma arquitetura em camadas, no padrão MVC adaptado para API REST, dentro do pacote `br.edu.farmacia`. Um pedido passa pelo controller, pelo service, pelas entidades com suas regras e pelo repository até chegar ao banco. Os controllers nunca acessam os repositórios diretamente.

### TABELA — PACOTES DO BACKEND

A tabela mostra o papel de cada pacote do código.

| Pacote | Papel |
|---|---|
| `controller` | Recebe os pedidos HTTP, valida o formato dos dados e chama o serviço |
| `service` | Coordena cada operação, controla a transação e aplica a regra FEFO |
| `repository` | Acesso ao banco com Spring Data JPA |
| `entity` | Entidades que guardam os dados e as regras de cada objeto |
| `dto` | Formatos de pedido e de resposta da API |
| `exception` | Exceções de negócio e tratador global de erros |
| `config` | Configuração de segurança e da documentação Swagger |

## 6. ESTRUTURA DO REPOSITÓRIO

O repositório reúne o código, a documentação e a integração contínua no mesmo histórico.

### TABELA — ESTRUTURA DO REPOSITÓRIO

A tabela descreve as principais pastas e arquivos.

| Caminho | Conteúdo |
|---|---|
| `backend/` | Projeto Maven da API e das telas |
| `backend/src/main/java/br/edu/farmacia/` | Código-fonte, organizado nos pacotes da seção 5 |
| `backend/src/main/resources/static/` | Telas do sistema (HTML, CSS e JavaScript) |
| `backend/src/main/resources/db/migration/` | Migrações Flyway, numeradas em ordem (V1, V2 e V3) |
| `backend/src/test/java/br/edu/farmacia/` | Testes automatizados, nos mesmos pacotes do código-fonte |
| `backend/compose.yaml` | Contêineres do PostgreSQL, do Prometheus e do Grafana, usados nas duas formas de execução (e o PostgreSQL nos testes) |
| `backend/prometheus.yml` | Configuração que define como o Prometheus coleta as métricas da aplicação |
| `backend/grafana/` | Configuração da fonte de dados Prometheus e painel pronto do sistema no Grafana (`farmacia.json`) |
| `backend/Dockerfile` | Imagem Docker da aplicação |
| `backend/.env.example` | Modelo das variáveis de ambiente, sem valores reais |
| `frontend/` | Pasta reservada, ainda sem conteúdo |
| `docs/` | Documentação do projeto (BRD, SRS, diagramas e cenários de teste) |
| `.github/workflows/ci.yml` | Integração contínua no GitHub Actions |
| `.editorconfig` | Padrão de codificação e espaçamento dos arquivos |

## 7. COMO EXECUTAR

Esta seção explica como preparar o ambiente e iniciar o sistema na própria máquina. O sistema pode ser executado de duas formas: pelo Maven, a partir do código-fonte, ou pela imagem publicada no Docker Hub. Os passos 7.1 a 7.3 valem para as duas formas.

### 7.1 PRÉ-REQUISITOS

Os programas necessários dependem da forma de execução escolhida. O Docker precisa estar aberto e em funcionamento antes de qualquer comando.

#### TABELA — PROGRAMAS NECESSÁRIOS

A tabela indica o que precisa estar instalado em cada forma de execução.

| Programa | Execução com o Maven | Execução com a imagem do Docker Hub |
|---|---|---|
| Git, para baixar o repositório | Sim | Sim |
| Docker com Docker Compose, para subir o PostgreSQL, o Prometheus e o Grafana | Sim | Sim |
| Java 25 (JDK) | Sim | Não |

Na execução com o Maven, o Maven não precisa ser instalado, porque o projeto traz o Maven Wrapper.

### 7.2 OBTER O CÓDIGO

Mesmo na execução pela imagem do Docker Hub, o repositório é necessário, porque ele traz o `compose.yaml`, que sobe o banco, o Prometheus e o Grafana, os arquivos de configuração do monitoramento e o modelo do arquivo `.env`. Baixe o repositório e entre na pasta `backend/`, onde todos os comandos seguintes são executados.

```bash
git clone https://github.com/Ghosta-II/farmacia-estoque.git
cd farmacia-estoque/backend
```

### 7.3 CONFIGURAÇÃO

As senhas e a chave do token ficam fora do repositório, em um arquivo `.env` dentro da pasta `backend/`. Crie esse arquivo a partir do modelo. O comando abaixo funciona no terminal do Linux, do macOS e no PowerShell do Windows.

```bash
cp .env.example .env
```

Em seguida, abra o arquivo `.env` em um editor de texto e preencha pelo menos `SPRING_DATASOURCE_PASSWORD` e `JWT_SEGREDO`, que vêm vazios no modelo. Sem esses dois valores, o banco e a aplicação não iniciam.

#### TABELA — VARIÁVEIS DE AMBIENTE

A tabela descreve cada variável do arquivo `.env`.

| Variável | Para que serve |
|---|---|
| `POSTGRES_PORT` | Porta do PostgreSQL na máquina (padrão 5432); se a porta já estiver ocupada, por exemplo por um PostgreSQL instalado no computador, use outra, como 5433, e ajuste a mesma porta em `SPRING_DATASOURCE_URL` |
| `SPRING_DATASOURCE_DB` | Nome do banco de dados (padrão `farmacia`); se usar outro nome, troque também `farmacia` no fim de `SPRING_DATASOURCE_URL` |
| `SPRING_DATASOURCE_URL` | Endereço de conexão com o banco; a porta precisa ser a mesma de `POSTGRES_PORT` |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco (padrão `farmacia`) |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco, escolhida por quem executa; obrigatória e sem valor padrão |
| `JWT_SEGREDO` | Chave que assina os tokens de acesso; obrigatória, com um texto aleatório de 32 caracteres ou mais |

### 7.4 EXECUÇÃO COM O MAVEN

Com o arquivo `.env` preenchido, inicie a aplicação dentro da pasta `backend/`. O Spring Boot sobe sozinho os contêineres do `compose.yaml`, e o Flyway cria as tabelas e carrega os dados iniciais na primeira execução. O comando muda conforme o sistema operacional.

#### TABELA — COMANDO DE EXECUÇÃO COM O MAVEN

A tabela mostra o comando para cada terminal.

| Terminal | Comando |
|---|---|
| Linux e macOS | `./mvnw spring-boot:run` |
| Windows (PowerShell ou Prompt de Comando) | `.\mvnw.cmd spring-boot:run` |

A aplicação fica no ar enquanto o terminal estiver aberto. Para encerrar, use Ctrl+C; o Spring Boot para também os contêineres do banco, do Prometheus e do Grafana, sem apagar os dados.

### 7.5 EXECUÇÃO COM A IMAGEM DO DOCKER HUB

Nesta forma, a aplicação roda em um contêiner criado a partir da imagem `carloseduardo67/farmacia-estoque`, publicada no Docker Hub, sem compilar o código e sem instalar o Java. O banco, o Prometheus e o Grafana continuam vindo do `compose.yaml`, e o arquivo `.env` da seção 7.3 continua sendo usado.

#### TABELA — VERSÕES DISPONÍVEIS

A versão da imagem é escolhida pela tag, que vem depois dos dois-pontos no nome. As duas tags publicadas são para computadores com processador de arquitetura amd64 (x86-64).

| Tag | Nome completo da imagem | Quando usar |
|---|---|---|
| `latest` | `carloseduardo67/farmacia-estoque:latest` | Para usar sempre a versão mais recente publicada |
| `1.0.0` | `carloseduardo67/farmacia-estoque:1.0.0` | Para usar uma versão fixa, que não muda com novas publicações |

Em computadores com processador ARM, como os Mac com chip Apple, acrescente `--platform linux/amd64` ao comando `docker run` para que o Docker execute a imagem por emulação.

#### 7.5.1 SUBIR O BANCO, O PROMETHEUS E O GRAFANA

O primeiro passo é subir os contêineres do PostgreSQL, do Prometheus e do Grafana. Dentro da pasta `backend/`, use o comando abaixo.

```bash
docker compose up -d
```

O Docker Compose cria uma rede chamada `backend_default`, porque o nome da rede vem da pasta onde está o `compose.yaml`. A aplicação vai entrar nessa mesma rede para encontrar o banco pelo nome `postgres`. Para conferir o nome da rede, use `docker network ls`.

#### 7.5.2 EXECUTAR A VERSÃO MAIS RECENTE

Ainda dentro da pasta `backend/`, baixe a imagem com a tag `latest` e crie o contêiner da aplicação. O segundo comando é uma única linha, para funcionar da mesma forma no terminal do Linux, do macOS e do Windows.

```bash
docker pull carloseduardo67/farmacia-estoque:latest
docker run -d --name farmacia-app --network backend_default -p 8080:8080 --env-file .env -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/farmacia carloseduardo67/farmacia-estoque:latest
```

#### 7.5.3 EXECUTAR A VERSÃO 1.0.0

Para usar a versão 1.0.0, os comandos são os mesmos, trocando apenas a tag no fim do nome da imagem.

```bash
docker pull carloseduardo67/farmacia-estoque:1.0.0
docker run -d --name farmacia-app --network backend_default -p 8080:8080 --env-file .env -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/farmacia carloseduardo67/farmacia-estoque:1.0.0
```

Só pode existir um contêiner com o nome `farmacia-app`. Para trocar de versão, remova primeiro o contêiner atual com `docker rm -f farmacia-app` e depois execute o `docker run` da outra versão. O banco continua com os mesmos dados.

#### TABELA — OPÇÕES DO COMANDO DOCKER RUN

A tabela explica cada opção usada para criar o contêiner da aplicação.

| Opção | Para que serve |
|---|---|
| `-d` | Executa o contêiner em segundo plano |
| `--name farmacia-app` | Dá um nome ao contêiner, usado nos comandos de acompanhamento |
| `--network backend_default` | Coloca a aplicação na mesma rede do banco criado pelo Docker Compose |
| `-p 8080:8080` | Libera a porta 8080 da máquina para acessar as telas e a API |
| `--env-file .env` | Lê as variáveis de ambiente do arquivo `.env` da seção 7.3 |
| `-e SPRING_DATASOURCE_URL=...` | Aponta a conexão para o contêiner `postgres`, na porta interna 5432, no lugar do endereço do `.env`; se `SPRING_DATASOURCE_DB` tiver outro nome, troque `farmacia` no fim do endereço |

Na primeira execução, o Flyway cria as tabelas e carrega os dados iniciais, do mesmo jeito que na execução com o Maven. A aplicação leva alguns segundos para ficar pronta, o que pode ser acompanhado com `docker logs -f farmacia-app`.

#### 7.5.4 ACOMPANHAR E ENCERRAR

Depois de criado, o contêiner pode ser acompanhado e controlado pelo nome `farmacia-app`. Os comandos do Docker Compose devem ser executados na pasta `backend/`.

#### TABELA — COMANDOS DO CONTÊINER

A tabela reúne os comandos mais usados no dia a dia.

| Ação | Comando |
|---|---|
| Ver o registro de execução da aplicação | `docker logs -f farmacia-app` |
| Parar a aplicação | `docker stop farmacia-app` |
| Iniciar de novo a aplicação parada | `docker start farmacia-app` |
| Remover o contêiner, por exemplo para trocar de versão | `docker rm -f farmacia-app` |
| Parar o banco, o Prometheus e o Grafana, mantendo os dados | `docker compose stop` |
| Iniciar de novo o banco, o Prometheus e o Grafana | `docker compose start` |
| Remover o banco, o Prometheus e o Grafana, apagando os dados | `docker compose down -v` |

### 7.6 ACESSO

A aplicação atende na porta 8080 da máquina, nas duas formas de execução. A tabela mostra os principais endereços.

#### TABELA — ENDEREÇOS DA APLICAÇÃO

Os endereços valem depois que a aplicação e os contêineres estiverem no ar.

| Recurso | Endereço |
|---|---|
| Telas do sistema (tela de login) | `localhost:8080` |
| Documentação interativa da API (Swagger UI) | `localhost:8080/swagger-ui.html` |
| Saúde da aplicação | `localhost:8080/actuator/health` |
| Métricas no formato do Prometheus | `localhost:8080/actuator/prometheus` |
| Painel do Prometheus | `localhost:9090` |
| Painel do Grafana | `localhost:3000` |

Na documentação da API, chame `POST /api/login`, copie o token devolvido e informe-o no botão Authorize para testar as rotas protegidas.

O painel do Grafana em `localhost:3000` abre direto na tela **Farmácia Hospitalar — visão geral**, sem pedir login e em modo somente leitura. Ele já vem conectado ao Prometheus, atualiza os dados a cada 5 segundos e reúne indicadores de saúde e tempo no ar da aplicação, pedidos HTTP (volume, tempo de resposta, erros e logins negados), linhas de log por nível e uso de recursos (memória da JVM, conexões com o banco e CPU). Para que os gráficos exibam dados, a aplicação precisa estar em execução na porta 8080.

### 7.7 DADOS INICIAIS

Na primeira execução, as migrações preparam o banco para uso e demonstração.

#### TABELA — MIGRAÇÕES

A tabela descreve o que cada migração faz.

| Migração | Conteúdo |
|---|---|
| `V1__cria_tabelas.sql` | Cria as tabelas de usuários, produtos, lotes e movimentações, com as regras de integridade |
| `V2__usuarios_iniciais.sql` | Cria uma conta inicial ativa para cada um dos quatro perfis |
| `V3__dados_de_demonstracao.sql` | Carrega 5 produtos, 7 lotes e 12 movimentações, de modo que cada quadro do painel de alertas tenha pelo menos um item |

As datas dos dados de demonstração são calculadas a partir do dia em que o banco é criado, e por isso todo banco novo começa com os quatro quadros de alerta preenchidos. Depois da criação, as datas ficam fixas, e os alertas mudam com o passar dos dias.

#### TABELA — CONTAS DE DEMONSTRAÇÃO

As contas criadas pela migração V2 permitem entrar no sistema com cada um dos perfis. Todas usam a senha `farmacia123`, que deve ser trocada na tela Usuários em qualquer uso fora de demonstração.

| Perfil | Login |
|---|---|
| Auxiliar | `charles.oliveira` |
| Farmacêutico | `amanda.nunes` |
| Farmacêutico RT | `anderson.silva` |
| Administrador | `vitor.belfort` |

## 8. TESTES E QUALIDADE

Os testes automatizados cobrem as entidades, os serviços, os controladores, as regras de acesso e a gravação no banco. Cada cenário testado, com o resultado esperado e os requisitos que ele comprova, está descrito em `docs/cenarios-de-teste.md`, junto com os cenários manuais das telas. Alguns testes usam um PostgreSQL real, por isso o banco precisa estar no ar antes de rodar o build. Dentro da pasta `backend/`, com o arquivo `.env` da seção 7.3 preenchido, use os comandos abaixo. No Windows, troque `./mvnw` por `.\mvnw.cmd`.

```bash
docker compose up -d postgres
./mvnw verify
```

O comando `verify` confere a formatação com o Spotless e os padrões de código com o Checkstyle, compila o projeto e roda os testes. O build falha se houver qualquer violação. Para corrigir a formatação automaticamente, use `./mvnw spotless:apply`.

A integração contínua no GitHub Actions executa o mesmo `verify`, com um PostgreSQL temporário, a cada envio para a branch `main` e a cada pull request que altere a pasta `backend/` ou o próprio arquivo da integração contínua.

## 9. IMAGEM DOCKER

O `Dockerfile` gera a imagem da aplicação em duas etapas. A primeira compila o projeto com o JDK 25, e a segunda executa a aplicação com o JRE 25, com um usuário sem privilégios de administrador e o fuso horário de São Paulo.

### 9.1 GERAR E PUBLICAR A IMAGEM

A imagem é gerada a partir da pasta `backend/` e publicada no Docker Hub com os comandos abaixo, executados na raiz do repositório. Cada versão nova recebe a sua própria tag, como `1.0.0`, e também a tag `latest`, que passa a apontar para ela. No exemplo, troque `1.0.0` pelo número da versão que está sendo publicada.

```bash
docker build -t carloseduardo67/farmacia-estoque:1.0.0 -t carloseduardo67/farmacia-estoque:latest ./backend
docker login
docker push carloseduardo67/farmacia-estoque:1.0.0
docker push carloseduardo67/farmacia-estoque:latest
```

Depois da publicação, a nova versão pode ser usada por qualquer pessoa com os passos da seção 7.5. Para trocar um contêiner antigo pela versão nova, remova o contêiner, baixe a imagem de novo com `docker pull` e execute outra vez o comando `docker run`.

## 10. DOCUMENTAÇÃO

A pasta `docs/` reúne os documentos de requisitos, os diagramas e os cenários de teste do sistema.

### TABELA — DOCUMENTOS

A tabela descreve cada documento da pasta `docs/`.

| Arquivo | Conteúdo |
|---|---|
| `docs/brd.md` | Documento de Requisitos de Negócio (BRD), com contexto, escopo, perfis, requisitos de negócio, regras de negócio, processos e critérios de sucesso |
| `docs/srs.md` | Especificação de Requisitos de Software (SRS), com requisitos funcionais e não funcionais, telas, rotas da API, dados, rastreabilidade e critérios de aceitação |
| `docs/diagramas.md` | Diagramas de casos de uso, de classes, de entidade-relacionamento, de sequência, de atividades, de estados, de arquitetura e de implantação |
| `docs/mermaid/` | Código-fonte em Mermaid de cada diagrama, um arquivo por diagrama |
| `docs/cenarios-de-teste.md` | Cenários de teste automatizados e manuais, com o resultado esperado, os testes que os executam e a cobertura de cada requisito |

## 11. PADRÃO DE BRANCHES E COMMITS

O trabalho segue um padrão de nomes para manter o histórico fácil de ler. Cada mudança é feita em uma branch própria e chega à branch `main` por pull request.

### TABELA — PADRÃO DE BRANCHES E COMMITS

A tabela mostra o padrão adotado, com exemplos.

| Item | Padrão | Exemplo |
|---|---|---|
| Branch de funcionalidade | `feat/` seguido de um nome curto | `feat/telas` |
| Branch de reorganização | `refactor/` seguido de um nome curto | `refactor/estrutura-camadas` |
| Mensagem de commit | Conventional Commits: tipo, dois-pontos e descrição curta | `feat: adiciona tela de historico` |
| Tipos de commit | `feat`, `fix`, `docs`, `test`, `refactor`, `build` e `chore` | `build: adiciona Dockerfile multi-stage` |

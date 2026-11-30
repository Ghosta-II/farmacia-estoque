# CENÁRIOS DE TESTE — SISTEMA DE CONTROLE DE ESTOQUE DA FARMÁCIA HOSPITALAR

Este documento descreve os cenários de teste do sistema de controle de estoque da farmácia hospitalar. Ele mostra o que é testado, como cada teste é feito, qual resultado é esperado e quais requisitos cada cenário comprova.

## 1. OBJETIVO DO DOCUMENTO

O objetivo deste documento é reunir, em linguagem simples, os cenários que comprovam que o sistema cumpre os requisitos da SRS e as regras de negócio do BRD. Ele serve a quem desenvolve, a quem avalia o projeto e a quem precisa conferir o sistema antes de uma entrega.

Os cenários estão divididos em dois grupos. Os cenários automatizados (CT) correspondem aos testes que já existem no código e rodam a cada build. Os cenários manuais (CM) conferem o comportamento das telas, que não têm testes automatizados.

## 2. ESTRATÉGIA DE TESTES

Esta seção explica os tipos de teste usados no projeto, o ambiente de que eles precisam e como ler as tabelas de cenários.

### 2.1 TIPOS DE TESTE

Os testes automatizados usam JUnit, Mockito e MockMvc e ficam em `backend/src/test/java/br/edu/farmacia/`, nos mesmos pacotes do código que testam. Cada tipo de teste confere uma parte diferente do sistema.

#### TABELA — TIPOS DE TESTE

A tabela descreve cada tipo de teste, o que ele confere e as classes que o usam.

| Tipo | O que confere | Como roda | Classes de teste |
|---|---|---|---|
| Unitário | As regras de cada objeto, como débito no lote, validade e estorno, e a escolha dos lotes pela regra FEFO | Sem banco e sem servidor, criando os objetos direto no teste | LoteTest, MovimentacaoEstoqueTest, ProdutoTest, UsuarioTest e RegraFefoTest |
| Integração com o banco | As operações completas dos serviços, a gravação e a leitura das entidades pelos repositórios e a subida da aplicação, usando o PostgreSQL de verdade | Sobe a aplicação inteira e desfaz o que gravou no fim de cada teste | AlertaServiceTest, HistoricoServiceTest, LoteServiceTest, MovimentacaoServiceTest, ProdutoServiceTest, UsuarioServiceTest, GravacaoTest e BackendApplicationTests |
| Controlador isolado | As rotas da API, a validação dos dados e o tratador de erros | Sobe só o controlador, com o serviço simulado pelo Mockito e um usuário logado simulado | LoteControllerTest, MovimentacaoControllerTest e ProdutoControllerTest |
| Ponta a ponta da API | O login, o token, as regras de acesso por perfil e a documentação da API | Sobe a aplicação inteira com a segurança real e, quando precisa de token, entra com as contas iniciais da migração V2 | RegrasDeAcessoTest, SwaggerConfigTest, LoginControllerTest, HistoricoControllerTest e UsuarioControllerTest |
| Manual pelas telas | O comportamento das telas no navegador | Uma pessoa segue os passos e compara com o resultado esperado | Não se aplica |

### 2.2 AMBIENTE DOS TESTES

Os testes de integração e de ponta a ponta precisam de um PostgreSQL no ar, com as migrações V1, V2 e V3 aplicadas. Os testes de ponta a ponta que precisam de token entram no sistema com as contas iniciais criadas pela migração V2. Como o banco também tem os dados de demonstração da V3, cada teste confere apenas os registros que ele mesmo criou.

Os testes que gravam no banco desfazem tudo no fim, então podem rodar várias vezes sem deixar sujeira. Na maior parte dos testes de validade, saída e estorno, o dia de hoje é informado pelo próprio teste. Os dois testes que usam o dia atual, um de saída e um de estorno, criam lotes com validade dois anos à frente. Assim, o resultado não depende do dia em que o teste roda. Os comandos para rodar os testes estão na seção 8 do README.

### 2.3 COMO LER OS CENÁRIOS

Cada cenário tem um código, uma descrição, o resultado esperado, os requisitos que ele comprova e os testes que o executam. Os requisitos usam os mesmos códigos da SRS (RF e RNF) e do BRD (RN).

#### TABELA — COLUNAS DAS TABELAS DE CENÁRIOS

A tabela explica o conteúdo de cada coluna.

| Coluna | Conteúdo |
|---|---|
| ID | Código do cenário: CT para os automatizados e CM para os manuais |
| Cenário | Situação testada, descrita em linguagem simples |
| Resultado esperado | O que o sistema deve fazer nessa situação |
| Requisitos | Requisitos funcionais (RF), regras de negócio (RN) e requisitos não funcionais (RNF) comprovados |
| Testes automatizados | Classe e método de teste no formato `Classe.metodo` |
| Passos | Nos cenários manuais, o que a pessoa faz na tela |

## 3. CENÁRIOS AUTOMATIZADOS

Esta seção reúne os cenários cobertos pelos testes automatizados, agrupados por módulo. Todos os testes existentes no código aparecem em pelo menos um cenário.

### 3.1 AUTENTICAÇÃO E ACESSO

Estes cenários conferem a entrada no sistema, o uso do token e as permissões de cada perfil. Nos cenários CT16 e CT18, o pedido vai sem corpo, e o teste confere apenas que a regra de acesso deixa o pedido passar, ou seja, que a resposta não é 403.

#### TABELA — CENÁRIOS DE AUTENTICAÇÃO E ACESSO

A tabela lista os cenários de autenticação e de permissões.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT01 | Entrar com login e senha corretos | Resposta 200 com um token preenchido | RF01 | LoginControllerTest.loginComSenhaCertaDevolveToken |
| CT02 | Entrar com a senha errada | Resposta 401 | RF01, RNF07 | LoginControllerTest.loginComSenhaErradaDevolve401 |
| CT03 | Entrar com uma conta desativada, usando a senha certa | Resposta 401, igual à de senha errada | RF01, RN18, RNF07 | LoginControllerTest.usuarioInativoNaoEntraMesmoComASenhaCerta |
| CT04 | Chamar uma rota protegida sem token | Resposta 401 | RNF01 | LoginControllerTest.pedidoSemTokenDevolve401 |
| CT05 | Chamar uma rota protegida com um token falso | Resposta 401 | RNF01, RNF02 | LoginControllerTest.pedidoComTokenFalsoDevolve401 |
| CT06 | Consultar quem está logado com um token válido | Resposta 200 com o login e o perfil da conta | RF02 | LoginControllerTest.pedidoComTokenDevolveLoginEPerfil |
| CT07 | Consultar a saúde e as métricas da aplicação sem token | Resposta 200 nas duas rotas | RNF14 | RegrasDeAcessoTest.saudeDaAplicacaoAbreSemToken, RegrasDeAcessoTest.metricasDoPrometheusAbremSemToken |
| CT08 | Abrir a documentação da API sem token | A descrição da API não pede token, e a resposta não é 401 | RNF12 | RegrasDeAcessoTest.documentacaoDaApiNaoPedeToken |
| CT09 | Abrir a tela de login, os arquivos das telas e o endereço raiz sem token | Resposta 200, e o endereço raiz mostra a tela de login | RF26 | RegrasDeAcessoTest.telaDeLoginAbreSemToken, RegrasDeAcessoTest.arquivosDasTelasAbremSemToken, RegrasDeAcessoTest.raizLevaParaATelaDeLogin |
| CT10 | Administrador consulta produtos | Resposta 403 | RN19 | RegrasDeAcessoTest.administradorNaoConsultaProduto |
| CT11 | Administrador registra uma entrada | Resposta 403 | RN17, RN19 | RegrasDeAcessoTest.administradorNaoRegistraEntrada |
| CT12 | Administrador consulta o histórico e o painel de alertas | Resposta 403 nas duas rotas | RN19 | RegrasDeAcessoTest.administradorNaoConsultaHistorico, RegrasDeAcessoTest.administradorNaoConsultaAlertas |
| CT13 | Auxiliar consulta lotes, histórico e painel de alertas | O acesso é liberado; histórico e alertas respondem 200 | RN19 | RegrasDeAcessoTest.auxiliarPassaPelaRegraDeConsulta, RegrasDeAcessoTest.auxiliarConsultaHistorico, RegrasDeAcessoTest.auxiliarConsultaAlertas |
| CT14 | Auxiliar cadastra um produto ou um lote | Resposta 403 nas duas rotas | RN19 | RegrasDeAcessoTest.auxiliarNaoCadastraProduto, RegrasDeAcessoTest.auxiliarNaoCadastraLote |
| CT15 | Auxiliar abre a gestão de contas de usuário | Resposta 403 | RN18, RN19 | LoginControllerTest.auxiliarNaoAcessaOCadastroDeUsuarios |
| CT16 | Farmacêutico cadastra um produto | A regra de acesso deixa o pedido passar | RN19 | RegrasDeAcessoTest.farmaceuticoPassaPelaRegraDeCadastro |
| CT17 | Farmacêutico estorna uma movimentação | Resposta 403 | RN10, RN19 | RegrasDeAcessoTest.farmaceuticoNaoRegistraEstorno |
| CT18 | Farmacêutico RT estorna uma movimentação | A regra de acesso deixa o pedido passar | RN10, RN19 | RegrasDeAcessoTest.farmaceuticoRtPassaPelaRegraDoEstorno |
| CT19 | Farmacêutico cria uma conta de usuário | Resposta 403 | RN18, RN19 | UsuarioControllerTest.farmaceuticoNaoCadastraConta |

### 3.2 CONTAS DE USUÁRIO

Estes cenários conferem a criação, a consulta, a alteração, a troca de senha, a desativação e a reativação das contas.

#### TABELA — CENÁRIOS DE CONTAS DE USUÁRIO

A tabela lista os cenários de gestão de contas.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT20 | Criar uma conta | A conta é gravada ativa, e o banco guarda só o hash da senha, que confere com a senha digitada | RF04, RNF03 | UsuarioServiceTest.cadastrarGravaContaAtivaComASenhaEmHash, UsuarioTest.novoUsuarioNasceAtivoSemIdESemData |
| CT21 | Administrador cria uma conta pela API | Resposta 201 com identificador, login, perfil e situação ativa, sem a senha e sem o hash | RF04, RNF03 | UsuarioControllerTest.administradorCadastraContaEARespostaNaoMostraASenha |
| CT22 | Entrar com uma conta recém-criada | O login funciona, e a consulta de quem está logado devolve o novo login | RF01, RF04 | UsuarioControllerTest.contaCriadaPelaApiConsegueEntrar |
| CT23 | Criar uma conta com um login que já existe, inclusive com espaços nas pontas | O cadastro é recusado com 409 e a mensagem de login repetido | RF04, RN18 | UsuarioServiceTest.cadastrarRecusaLoginRepetido, UsuarioControllerTest.loginRepetidoDevolve409 |
| CT24 | Criar uma conta com senha de menos de 8 caracteres | Resposta 400 com a mensagem do tamanho da senha | RF04, RN18 | UsuarioControllerTest.senhaCurtaDevolve400 |
| CT25 | Criar uma conta sem nome, login, senha ou perfil, ou com espaços nas pontas do nome e do login | Os campos ausentes são recusados, e os espaços nas pontas são removidos | RF04 | UsuarioTest.textoObrigatorioAusenteLancaDadoInvalido, UsuarioTest.perfilNuloLancaDadoInvalido, UsuarioTest.novoRemoveEspacosDasPontas |
| CT26 | Listar as contas | As contas aparecem em ordem alfabética de nome | RF05 | UsuarioServiceTest.listarDevolveAsContasEmOrdemDeNome |
| CT27 | Consultar uma conta que não existe | A consulta é recusada como registro não encontrado (404) | RF06 | UsuarioServiceTest.buscarContaInexistenteLancaNaoEncontrado, UsuarioControllerTest.contaInexistenteDevolve404 |
| CT28 | Alterar o nome e o perfil de uma conta | Nome e perfil mudam, o login continua o mesmo, e um perfil vazio é recusado sem mudar nada | RF07, RN18 | UsuarioServiceTest.alterarMudaNomeEPerfilEMantemOLogin, UsuarioTest.alterarTrocaNomePerfilESenhaMasNaoOLogin, UsuarioTest.alterarDadosInvalidoNaoMudaNada |
| CT29 | Trocar a senha de uma conta | A senha nova passa a valer e a antiga deixa de valer | RF08 | UsuarioServiceTest.trocarSenhaPassaAValerANovaENaoAAntiga |
| CT30 | Desativar uma conta | A conta deixa de poder entrar no sistema | RF09, RN08 | UsuarioServiceTest.desativarImpedeAEntrada, UsuarioTest.desativarImpedeEntradaEReativarLibera |
| CT31 | Desativar a própria conta | A desativação é recusada, e a conta continua ativa | RF09, RN18 | UsuarioServiceTest.ninguemDesativaAPropriaConta |
| CT32 | Reativar uma conta desativada | A conta volta a ficar ativa e a poder entrar | RF10, RN08 | UsuarioServiceTest.reativarLiberaAEntradaDeNovo |

### 3.3 PRODUTOS

Estes cenários conferem o cadastro, a consulta, a alteração e a desativação de medicamentos e insumos.

#### TABELA — CENÁRIOS DE PRODUTOS

A tabela lista os cenários do cadastro de produtos.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT33 | Cadastrar um produto | Resposta 201; o produto é gravado ativo, com as datas de criação e de atualização preenchidas automaticamente | RF11 | ProdutoServiceTest.cadastrarPersisteProdutoAtivoERecusaCodigoInternoDuplicado, ProdutoTest.novoProdutoNasceAtivoSemIdESemDatas, ProdutoControllerTest.cadastrarRetorna201ComProdutoCriado |
| CT34 | Cadastrar um produto com um código interno que já existe, inclusive com espaços nas pontas | O cadastro é recusado como regra de negócio violada | RF11, RN11 | ProdutoServiceTest.cadastrarPersisteProdutoAtivoERecusaCodigoInternoDuplicado |
| CT35 | Cadastrar um produto sem código, nome, forma de apresentação, unidade ou categoria, ou com estoque mínimo negativo | O cadastro é recusado; estoque mínimo zero é aceito | RF11, RN16 | ProdutoTest.textoObrigatorioAusenteLancaDadoInvalido, ProdutoTest.categoriaNulaLancaDadoInvalido, ProdutoTest.estoqueMinimoNegativoLancaDadoInvalido |
| CT36 | Cadastrar um produto com a concentração em branco | A concentração fica sem valor (nula) | RF11 | ProdutoTest.concentracaoEmBrancoViraNula |
| CT37 | Listar os produtos, com e sem o filtro de situação | A lista vem em ordem alfabética; o filtro traz só os ativos ou só os inativos | RF12 | ProdutoServiceTest.listarRetornaOrdenadoPorNomeEFiltraPorAtivo, ProdutoControllerTest.listarEBuscarPorIdRetornam200 |
| CT38 | Consultar um produto pelo identificador, existente ou não | O produto existente é devolvido; o inexistente é recusado como não encontrado (404) | RF13 | ProdutoServiceTest.buscarPorIdRetornaProdutoELanca404QuandoInexistente, ProdutoControllerTest.listarEBuscarPorIdRetornam200, ProdutoControllerTest.tratadorGlobalDevolve400ParaValidacaoEMalformado404ParaInexistenteE409ParaRegra |
| CT39 | Alterar um produto | Resposta 200 com os campos alterados; um código interno de outro produto é recusado, e um dado inválido não muda nada | RF14, RN11 | ProdutoServiceTest.alterarAtualizaDadosERecusaCodigoDeOutroProduto, ProdutoTest.alterarDadosAtualizaCamposEValidaAntesDeMudarEstado, ProdutoControllerTest.alterarRetorna200EDesativarRetorna204 |
| CT40 | Desativar um produto, existente ou não | Resposta 204 e produto inativo; o inexistente é recusado como não encontrado | RF15, RN08 | ProdutoServiceTest.desativarMarcaProdutoComoInativo, ProdutoTest.desativarEReativarMudamOAtivo, ProdutoControllerTest.alterarRetorna200EDesativarRetorna204 |

### 3.4 LOTES

Estes cenários conferem a chegada de lote novo, a consulta, a alteração e a desativação dos lotes e a regra de validade de cada lote.

#### TABELA — CENÁRIOS DE LOTES

A tabela lista os cenários de lotes.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT41 | Registrar a chegada de um lote novo | Resposta 201; o lote é gravado ativo, com a data de entrada preenchida e uma única movimentação de entrada da quantidade inicial em nome de quem cadastrou | RF16, RN09, RN13 | LoteServiceTest.cadastrarPersisteLoteEGeraMovimentacaoDeEntradaParaUsuarioLogado, LoteControllerTest.cadastrarRetorna201RepassandoUsuarioAutenticado, LoteTest.novoLoteNasceAtivoSemIdEGuardaOProduto, MovimentacaoEstoqueTest.registrarEntradaLoteNovoMantemSaldoInicialECriaMovimentacao |
| CT42 | Registrar um lote para produto inexistente, para produto inativo ou com número já usado no mesmo produto | Recusa como não encontrado no primeiro caso e como regra de negócio violada nos outros dois | RF16, RN12, RN13 | LoteServiceTest.cadastrarRecusaProdutoInexistenteOuInativoENumeroLoteDuplicado |
| CT43 | Registrar um lote sem número, fabricante, produto, validade ou data de entrada, ou com quantidade negativa | O cadastro é recusado | RF16, RN16 | LoteTest.textoObrigatorioAusenteLancaDadoInvalido, LoteTest.produtoOuDataAusenteLancaDadoInvalido, LoteTest.quantidadeNegativaLancaDadoInvalido |
| CT44 | Gerar a entrada inicial para um lote ausente, sem quantidade ou inativo | A entrada inicial é recusada | RN13, RN15 | MovimentacaoEstoqueTest.registrarEntradaLoteNovoRecusaLoteNuloZeradoOuInativo |
| CT45 | Listar os lotes, com e sem o filtro de produto, e consultar um lote pelo identificador | A lista vem da validade mais próxima para a mais distante; o filtro traz só os lotes do produto, e um produto inexistente no filtro é recusado; a rota de consulta por identificador responde 200 com o lote, conferida no controlador com o serviço simulado | RF17, RF18 | LoteServiceTest.listarRetornaOrdenadoPorValidadeEFiltraPorProduto, LoteControllerTest.listarEBuscarPorIdRetornam200 |
| CT46 | Alterar os dados de um lote | Resposta 200; número, fabricante e validade mudam, a quantidade continua igual, um número já usado no mesmo produto é recusado, e um dado inválido não muda nada | RF19, RN12, RN14 | LoteServiceTest.alterarAtualizaDadosERecusaNumeroLoteDuplicadoNoMesmoProduto, LoteTest.alterarDadosAtualizaCamposEditaveisSemAlterarSaldo, LoteTest.alterarDadosInvalidoNaoMudaNada, LoteControllerTest.alterarRetorna200EDesativarRetorna204 |
| CT47 | Desativar um lote, existente ou não | Resposta 204 e lote inativo; o inexistente é recusado como não encontrado | RF20, RN08 | LoteServiceTest.desativarMarcaLoteComoInativo, LoteTest.desativarEReativarMudamOAtivo, LoteControllerTest.alterarRetorna200EDesativarRetorna204 |
| CT48 | Conferir a validade de um lote no dia anterior, no próprio dia e no dia seguinte à data de validade | O lote só está vencido a partir do dia seguinte à data de validade | RN03 | LoteTest.estaVencidoConsideraValidoAteADataDeValidade |

### 3.5 ENTRADAS EM LOTE EXISTENTE

Estes cenários conferem a reposição de um lote que já está cadastrado.

#### TABELA — CENÁRIOS DE ENTRADAS

A tabela lista os cenários de entrada em lote existente.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT49 | Registrar uma entrada em um lote existente | Resposta 201; a quantidade é somada ao lote, e a entrada é gravada com o lote, o produto, quem registrou e quando | RF21, RN09 | MovimentacaoServiceTest.registrarEntradaCreditaSaldoNoBancoEPersisteMovimentacao, MovimentacaoEstoqueTest.registrarEntradaAdicionalCreditaNoLoteECriaMovimentacao, MovimentacaoControllerTest.registrarEntradaRetorna201ComDadosDaMovimentacao |
| CT50 | Somar ao lote uma quantidade zero ou negativa, ou somar a um lote inativo | A entrada é recusada, e a quantidade do lote não muda | RN15, RN16 | LoteTest.creditarSomaQuantidadeQuandoLoteAtivoEQuantidadePositiva, MovimentacaoEstoqueTest.registrarEntradaAdicionalCreditaNoLoteECriaMovimentacao |
| CT51 | Registrar uma movimentação sem usuário, com o Administrador ou com uma conta desativada | A movimentação é recusada, e a quantidade do lote não muda | RN17 | MovimentacaoEstoqueTest.bloqueiaUsuarioNuloInativoOuAdministradorEMantemConstrutorProtegidoJpa |
| CT52 | Registrar entrada, saída ou estorno com lote, produto, movimentação de origem ou conta que não existem | A operação é recusada como registro não encontrado | RF21, RF22, RF23 | MovimentacaoServiceTest.lancaRecursoNaoEncontradoQuandoIdentificadoresNaoExistemNoBanco |
| CT53 | Registrar entrada, saída ou estorno sem os dados do pedido, uma entrada sem a quantidade ou um estorno sem a movimentação de origem | A operação é recusada como dado inválido | RF21, RF22, RF23 | MovimentacaoServiceTest.validaRequisicoesECamposObrigatoriosNulos |

### 3.6 SAÍDAS E REGRA FEFO

Estes cenários conferem a escolha automática dos lotes na saída para um setor e as recusas por saldo e por validade.

#### TABELA — CENÁRIOS DE SAÍDAS E REGRA FEFO

A tabela lista os cenários de saída.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT54 | Registrar uma saída de produto com dois lotes de validades diferentes | Sai do lote que vence antes, e o outro lote não muda | RF22, RN01 | RegraFefoTest.executarSaidaEscolhePrimeiroOLoteComValidadeMaisProxima |
| CT55 | Registrar uma saída maior que a quantidade do primeiro lote | O sistema esgota o primeiro lote, completa com o seguinte na ordem da validade e grava uma movimentação para cada lote usado | RF22, RN01 | RegraFefoTest.executarSaidaConsomeMultiplosLotesEmSequenciaFefoQuandoNecessario, MovimentacaoServiceTest.registrarSaidaConsomeLotesEmOrdemFefoEPersisteSaldosAtualizados, MovimentacaoControllerTest.registrarSaidaRetorna201ComListaDeMovimentacoesFefo |
| CT56 | Registrar uma saída de produto com dois lotes de mesma validade | Sai do lote que chegou antes | RN01 | RegraFefoTest.executarSaidaDesempataMesmaValidadePelaDataDeEntradaMaisAntiga |
| CT57 | Registrar uma saída de produto com lotes vencidos, inativos, zerados e um lote que vence no próprio dia | Só o lote que vence no próprio dia é usado; os demais não mudam | RN01, RN03, RN15 | RegraFefoTest.executarSaidaPulaLotesVencidosInativosEZerados, MovimentacaoServiceTest.registrarSaidaConsomeLotesEmOrdemFefoEPersisteSaldosAtualizados |
| CT58 | Registrar uma saída maior que a soma dos lotes válidos, ou de produto sem nenhum lote | A saída é recusada por saldo insuficiente, e nenhum lote é baixado | RF22, RN02 | RegraFefoTest.executarSaidaComSaldoTotalInsuficienteLancaExcecaoSemAlterarNenhumLote, RegraFefoTest.executarSaidaComListaVaziaLancaSaldoInsuficiente, MovimentacaoServiceTest.registrarSaidaPublicaUsaDataAtualEComSaldoInsuficienteNaoAlteraLotes |
| CT59 | Registrar uma saída de produto que só tem lotes vencidos com quantidade | A saída é recusada com o aviso de lote vencido, e o lote não muda | RF22, RN03 | RegraFefoTest.executarSaidaQuandoSoExisteEstoqueVencidoLancaLoteVencidoException |
| CT60 | Registrar uma saída com quantidade zero, setor em branco, sem lotes ou sem data, com o Administrador ou com lotes de produtos diferentes | A saída é recusada | RF22, RN16, RN17 | RegraFefoTest.executarSaidaValidaParametrosUsuarioEMisturaDeProdutos |
| CT61 | Registrar uma saída com setor de destino com espaços nas pontas, e depois com setor em branco | A primeira saída grava o setor sem os espaços; a segunda é recusada sem mudar o lote | RF22, RN09 | MovimentacaoEstoqueTest.registrarSaidaDebitaDoLoteENaoAlteraSaldoSeDadosForemInvalidos |
| CT62 | Retirar de um lote uma quantidade válida, zero ou negativa, maior que o saldo, de lote inativo ou de lote vencido | A retirada válida reduz a quantidade; as demais são recusadas sem mudar o lote | RN02, RN03, RN15, RN16 | LoteTest.debitarReduzQuantidadeQuandoLoteAtivoValidoEComSaldo, LoteTest.debitarQuantidadeNaoPositivaLancaDadoInvalido, LoteTest.debitarLoteInativoLancaRegraNegocio, LoteTest.debitarLoteVencidoLancaLoteVencidoException, LoteTest.debitarAcimaDoSaldoLancaSaldoInsuficienteException, MovimentacaoEstoqueTest.registrarSaidaPropagaErrosDeValidadeESaldoDoLote |
| CT63 | Enviar à API um pedido de saída com quantidade zero e setor em branco | Resposta 400, sem chamar o serviço | RF22 | MovimentacaoControllerTest.requisicoesInvalidasRetornam400SemAcionarService |

### 3.7 ESTORNOS

Estes cenários conferem a correção de movimentações por estorno.

#### TABELA — CENÁRIOS DE ESTORNOS

A tabela lista os cenários de estorno.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT64 | Estornar uma saída | Resposta 201; a quantidade volta ao lote, e o estorno fica ligado à saída original, com o motivo sem espaços nas pontas e em nome de quem registrou | RF23, RN09, RN10 | MovimentacaoEstoqueTest.registrarEstornoDeSaidaDevolveSaldoAoLote, MovimentacaoServiceTest.registrarEstornoDeSaidaReverteSaldoERecusaSegundoEstornoDaMesmaOrigem, MovimentacaoControllerTest.registrarEstornoRetorna201ComMovimentacaoDeEstorno |
| CT65 | Estornar de novo uma movimentação já estornada | O segundo estorno é recusado, e a quantidade do lote não muda | RF23, RN10 | MovimentacaoServiceTest.registrarEstornoDeSaidaReverteSaldoERecusaSegundoEstornoDaMesmaOrigem |
| CT66 | Estornar uma entrada | A quantidade da entrada é retirada do lote, e o estorno fica ligado à entrada original | RF23, RN10 | MovimentacaoServiceTest.registrarEstornoDeEntradaDebitaSaldoNoBanco |
| CT67 | Estornar uma entrada cujo saldo já saiu do lote, e repetir depois de uma nova entrada | O primeiro estorno é recusado por saldo insuficiente; depois da nova entrada, o estorno é aceito | RN02, RN10 | MovimentacaoEstoqueTest.registrarEstornoDeEntradaDebitaDoLoteEBloqueiaSeSaldoJaConsumido |
| CT68 | Estornar com o Auxiliar ou o Farmacêutico, sem motivo, sem a movimentação de origem, sem a data ou estornar um estorno | Todas as tentativas são recusadas; nas recusas por perfil e por dado ausente, a quantidade do lote não muda | RF23, RN10 | MovimentacaoEstoqueTest.registrarEstornoExigeFarmaceuticoRtEMotivoEImpedeEstornarOutroEstorno |

### 3.8 HISTÓRICO

Estes cenários conferem a consulta do histórico de movimentações e os seus filtros.

#### TABELA — CENÁRIOS DE HISTÓRICO

A tabela lista os cenários do histórico.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT69 | Consultar o histórico sem filtros | Todas as movimentações aparecem, da mais recente para a mais antiga | RF24 | HistoricoServiceTest.semFiltroTrazTudoEAMaisNovaVemPrimeiro |
| CT70 | Filtrar o histórico por produto, por lote ou por tipo | Só aparecem as movimentações do produto, do lote ou do tipo escolhido | RF24 | HistoricoServiceTest.filtroPorProdutoTrazSoAsMovimentacoesDele, HistoricoServiceTest.filtroPorLoteTrazSoAsMovimentacoesDele, HistoricoServiceTest.filtroPorTipoTrazSoAqueleTipo |
| CT71 | Filtrar o histórico por período | O período inclui o primeiro e o último dia; um período sem movimentações volta vazio | RF24 | HistoricoServiceTest.filtroPorPeriodoIncluiOsDoisDiasDasPontas |
| CT72 | Consultar o histórico pela API com filtros de tipo e de período válidos | Resposta 200 com uma lista | RF24 | HistoricoControllerTest.filtrosValidosDevolvemALista |
| CT73 | Consultar o histórico com data fora do formato AAAA-MM-DD ou com tipo inexistente | Resposta 400 com a mensagem de requisição inválida | RF24, RNF13 | HistoricoControllerTest.dataForaDoFormatoDevolve400, HistoricoControllerTest.tipoQueNaoExisteDevolve400 |

### 3.9 PAINEL DE ALERTAS

Estes cenários conferem o cálculo dos quatro tipos de alerta.

#### TABELA — CENÁRIOS DO PAINEL DE ALERTAS

A tabela lista os cenários do painel de alertas.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT74 | Lote com quantidade e validade já passada | Aparece em lotes vencidos e não em lotes a vencer | RF25, RN06 | AlertaServiceTest.loteVencidoComQuantidadeApareceComoVencido |
| CT75 | Lote com quantidade que vence no próprio dia | Aparece em lotes a vencer e não em lotes vencidos | RF25, RN03, RN06 | AlertaServiceTest.loteQueVenceHojeAindaNaoEstaVencido |
| CT76 | Lotes que vencem em 30 e em 31 dias | Só o lote de 30 dias aparece em lotes a vencer | RF25, RN06 | AlertaServiceTest.avisoDeVencimentoValeAteTrintaDias |
| CT77 | Lote vencido sem quantidade | Não aparece em nenhum alerta de validade | RF25, RN06 | AlertaServiceTest.loteVencidoSemQuantidadeNaoAparece |
| CT78 | Produto ativo sem nenhum lote | Aparece em produtos esgotados, com saldo zero | RF25, RN05 | AlertaServiceTest.produtoSemLoteApareceComoEsgotado |
| CT79 | Produto com saldo igual ao estoque mínimo | Aparece em produtos perto de esgotar e não em esgotados | RF25, RN05 | AlertaServiceTest.saldoIgualAoMinimoApareceComoPertoDeEsgotar |
| CT80 | Produto com dois lotes cuja soma passa do estoque mínimo | Não aparece em nenhum alerta de estoque | RF25, RN04, RN05 | AlertaServiceTest.saldoAcimaDoMinimoSomandoDoisLotesNaoTemAlerta |
| CT81 | Produto cujo único lote está inativo | O lote não conta no saldo, o produto aparece como esgotado, e o lote, que vence no próprio dia, não aparece em lotes a vencer | RF25, RN04, RN15 | AlertaServiceTest.loteInativoNaoContaNoSaldoNemNosAlertasDeValidade |

### 3.10 TRATAMENTO DE ERROS E DOCUMENTAÇÃO DA API

Estes cenários conferem o formato das respostas de erro e a descrição da API no Swagger.

#### TABELA — CENÁRIOS DE ERROS E DOCUMENTAÇÃO DA API

A tabela lista os cenários de respostas de erro e de documentação.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT82 | Enviar um produto com código em branco e estoque mínimo negativo, ou um lote com número em branco e quantidade inicial zero | Resposta 400 com o campo status e uma mensagem preenchida, sem chamar o serviço | RNF13 | ProdutoControllerTest.tratadorGlobalDevolve400ParaValidacaoEMalformado404ParaInexistenteE409ParaRegra, LoteControllerTest.requisicaoInvalidaRetorna400ComCorpoPadronizadoSemAcionarService |
| CT83 | Enviar uma categoria que não existe na lista fixa | Resposta 400 | RNF13 | ProdutoControllerTest.tratadorGlobalDevolve400ParaValidacaoEMalformado404ParaInexistenteE409ParaRegra |
| CT84 | O serviço recusa por registro inexistente, por regra de negócio ou por dado inválido | Respostas 404, 409 e 400, cada uma com o status e a mensagem do serviço | RNF13 | ProdutoControllerTest.tratadorGlobalDevolve400ParaValidacaoEMalformado404ParaInexistenteE409ParaRegra |
| CT85 | Consultar a descrição da API | A descrição traz o token do tipo bearer exigido nas rotas | RNF12 | SwaggerConfigTest.documentacaoDescreveOTokenDeAcesso |
| CT86 | Conferir a descrição do login, do painel de alertas e das movimentações | O login aparece como público e sem corpo no 401, as rotas não mostram respostas que não existem, histórico e movimentações ficam no mesmo grupo, e o 409 usa o formato de erro padrão | RNF12, RNF13 | SwaggerConfigTest.documentacaoRefleteSegurancaDoLoginTagsERespostasReaisDaApi |

### 3.11 GRAVAÇÃO NO BANCO E INICIALIZAÇÃO

Estes cenários conferem que as entidades são gravadas e lidas corretamente e que a aplicação inicia com o banco migrado.

#### TABELA — CENÁRIOS DE GRAVAÇÃO E INICIALIZAÇÃO

A tabela lista os cenários de persistência e de inicialização.

| ID | Cenário | Resultado esperado | Requisitos | Testes automatizados |
|---|---|---|---|---|
| CT87 | Gravar e ler de novo uma conta, um produto e um lote | Os registros voltam do banco com identificador, datas automáticas, perfil, categoria, concentração nula e o produto do lote | RF04, RF11, RF16 | GravacaoTest.usuarioGravadoVoltaDoBancoComIdEData, GravacaoTest.produtoGravadoVoltaDoBancoComIdEDatas, GravacaoTest.loteGravadoVoltaDoBancoComOProduto |
| CT88 | Iniciar a aplicação | A aplicação sobe, as migrações são aplicadas, e o esquema do banco confere com as entidades | RNF10 | BackendApplicationTests.contextLoads |

## 4. CENÁRIOS MANUAIS DAS TELAS

Esta seção reúne os cenários que conferem as telas no navegador, que não têm testes automatizados. Eles partem da aplicação no ar, com os dados de demonstração e as contas iniciais de cada perfil, conforme a seção 7 do README.

### TABELA — CENÁRIOS MANUAIS DAS TELAS

A tabela lista os passos de cada cenário manual e o resultado esperado.

| ID | Cenário | Passos | Resultado esperado | Requisitos |
|---|---|---|---|---|
| CM01 | Entrar no sistema pela tela de login | Abrir o endereço raiz, informar o login e a senha de uma conta inicial e clicar em Entrar | A tela Início abre e mostra o login e o perfil de quem entrou | RF01, RF02, RF26 |
| CM02 | Entrar com a senha errada | Informar um login válido com uma senha errada e clicar em Entrar | A tela de login mostra "Login ou senha incorretos." | RF01 |
| CM03 | Abrir uma tela interna sem ter entrado | Abrir direto a tela de produtos, sem passar pelo login | O sistema volta para a tela de login | RF26 |
| CM04 | Conferir o menu de cada perfil | Entrar com cada uma das quatro contas iniciais e observar o menu | O Administrador vê só Início e Usuários; Auxiliar e Farmacêutico veem Início, Produtos, Entrada e saída, Alertas e Histórico; o Farmacêutico RT vê todas as telas | RF26, RN19 |
| CM05 | Sair do sistema | Clicar em Sair e, em seguida, tentar abrir de novo uma tela interna | O sistema volta para a tela de login e exige uma nova entrada | RF03 |
| CM06 | Conferir a tela Produtos com o Auxiliar e com o Farmacêutico | Abrir Produtos com cada um dos dois perfis | O Auxiliar não vê o formulário nem os botões Alterar e Desativar; o Farmacêutico vê os dois | RF11, RF14, RF15, RF26 |
| CM07 | Cadastrar e desativar um produto | Com o Farmacêutico, preencher o formulário e salvar; depois clicar em Desativar no produto criado | O sistema mostra a mensagem de sucesso em verde, o produto aparece na tabela, a desativação pede confirmação e o produto passa a aparecer como inativo | RF11, RF12, RF15, RF27 |
| CM08 | Ver os lotes de um produto | Clicar em Lotes em um produto com lote vencido nos dados de demonstração | Os lotes aparecem da validade mais próxima para a mais distante, e o vencido aparece marcado como "(vencido)" e destacado em vermelho | RF17 |
| CM09 | Registrar a chegada de um lote novo | Com o Farmacêutico, abrir Entrada e saída, preencher o quadro Chegada de lote novo e enviar; repetir com o Auxiliar | O Farmacêutico registra o lote, vê a mensagem de sucesso e a entrada nas últimas movimentações; o Auxiliar não vê esse quadro | RF16, RF26 |
| CM10 | Registrar entrada em um lote existente | Escolher um produto, conferir a lista de lotes, escolher um lote, informar a quantidade e clicar em Registrar entrada; depois escolher de novo o mesmo produto | A lista mostra os lotes ativos com validade e saldo; depois do registro, a tela mostra a mensagem de sucesso, limpa o formulário e mostra a entrada nas últimas movimentações, e ao escolher de novo o produto o lote aparece com o saldo aumentado | RF21 |
| CM11 | Registrar uma saída que usa dois lotes | Na saída para um setor, informar uma quantidade maior que o saldo do lote que vence primeiro | A mensagem de sucesso informa quanto saiu de cada lote | RF22, RN01 |
| CM12 | Registrar uma saída maior que o saldo | Na saída para um setor, informar uma quantidade maior que o saldo total do produto | A tela mostra em vermelho a mensagem de saldo insuficiente enviada pela API | RF22, RF27 |
| CM13 | Estornar uma movimentação | Com o Farmacêutico RT, clicar em Estornar em uma das últimas movimentações, informar o motivo e confirmar; repetir com o motivo em branco; depois abrir a mesma tela com o Auxiliar e com o Farmacêutico | Com motivo, o estorno é registrado e a linha original passa a mostrar "Estornada"; com motivo em branco, nada é enviado; para os outros perfis, o botão Estornar não aparece | RF23, RN10 |
| CM14 | Conferir o painel de alertas | Abrir Alertas logo depois de criar o banco | Cada um dos quatro quadros mostra pelo menos um item e a contagem ao lado do título | RF25 |
| CM15 | Filtrar o histórico | Escolher um produto, conferir a lista de lotes, escolher um tipo e um período e clicar em Filtrar; depois clicar em Limpar filtros | A lista de lotes depende do produto escolhido, a tabela mostra só as movimentações filtradas com a quantidade encontrada, e Limpar filtros volta a mostrar todas | RF24 |
| CM16 | Gerenciar contas | Com o Administrador, criar uma conta, alterá-la informando uma senha nova, desativá-la e reativá-la | Na alteração, o login fica travado e a senha é opcional; a desativação pede confirmação; a conta criada aparece como Ativa na tabela, passa a Inativa na desativação e volta a Ativa na reativação | RF04, RF05, RF07, RF08, RF09, RF10 |
| CM17 | Desativar a própria conta | Com o Administrador, clicar em Desativar na própria conta e confirmar | A tela mostra em vermelho a mensagem de que não é possível desativar a própria conta | RF09, RF27 |
| CM18 | Perder a conexão com o servidor | Com a tela Produtos aberta, parar a aplicação e clicar em Lotes em um produto | A tela mostra "Não foi possível falar com o servidor." | RF27 |

## 5. COBERTURA DOS REQUISITOS

Esta seção mostra quais cenários comprovam cada requisito funcional e cada requisito não funcional verificado por teste. Ela permite conferir rapidamente se algum requisito ficou sem cenário.

### TABELA — COBERTURA DOS REQUISITOS FUNCIONAIS

A tabela relaciona cada requisito funcional da SRS aos cenários que o comprovam.

| Requisito | Cenários automatizados | Cenários manuais |
|---|---|---|
| RF01 | CT01, CT02, CT03, CT22 | CM01, CM02 |
| RF02 | CT06 | CM01 |
| RF03 | Nenhum | CM05 |
| RF04 | CT20, CT21, CT22, CT23, CT24, CT25, CT87 | CM16 |
| RF05 | CT26 | CM16 |
| RF06 | CT27 | Nenhum |
| RF07 | CT28 | CM16 |
| RF08 | CT29 | CM16 |
| RF09 | CT30, CT31 | CM16, CM17 |
| RF10 | CT32 | CM16 |
| RF11 | CT33, CT34, CT35, CT36, CT87 | CM06, CM07 |
| RF12 | CT37 | CM07 |
| RF13 | CT38 | Nenhum |
| RF14 | CT39 | CM06 |
| RF15 | CT40 | CM06, CM07 |
| RF16 | CT41, CT42, CT43, CT87 | CM09 |
| RF17 | CT45 | CM08 |
| RF18 | CT45 | Nenhum |
| RF19 | CT46 | Nenhum |
| RF20 | CT47 | Nenhum |
| RF21 | CT49, CT52, CT53 | CM10 |
| RF22 | CT52, CT53, CT54, CT55, CT58, CT59, CT60, CT61, CT63 | CM11, CM12 |
| RF23 | CT52, CT53, CT64, CT65, CT66, CT68 | CM13 |
| RF24 | CT69, CT70, CT71, CT72, CT73 | CM15 |
| RF25 | CT74, CT75, CT76, CT77, CT78, CT79, CT80, CT81 | CM14 |
| RF26 | CT09 | CM01, CM03, CM04, CM06, CM09 |
| RF27 | Nenhum | CM07, CM12, CM17, CM18 |

### TABELA — COBERTURA DOS REQUISITOS NÃO FUNCIONAIS

A tabela relaciona os requisitos não funcionais conferidos por teste aos cenários que os comprovam. A formatação e os padrões do código, os testes automatizados e a integração contínua (RNF15, RNF16 e RNF17) são conferidos pelo próprio build e pela integração contínua. Os demais requisitos não funcionais não têm cenário próprio neste documento.

| Requisito | Cenários automatizados |
|---|---|
| RNF01 | CT04, CT05 |
| RNF02 | CT05 |
| RNF03 | CT20, CT21 |
| RNF07 | CT02, CT03 |
| RNF10 | CT88 |
| RNF12 | CT08, CT85, CT86 |
| RNF13 | CT73, CT82, CT83, CT84, CT86 |
| RNF14 | CT07 |

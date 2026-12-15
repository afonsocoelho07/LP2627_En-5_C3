# Componente 3 — Guia de implementação do David Henriques

**Unidade curricular:** Laboratório de Programação 2026/2027  
**Equipa:** 5  
**Estudante:** David Henriques — n.º 53709  
**Projeto:** `LP2627_E5_C3`  
**Package:** `com.upt.lp.perdidosachadosclient`

> Este guia acompanha a versão de trabalho do cliente JavaFX. A estrutura Maven, o CSS comum e as páginas dos restantes elementos foram preservados. Os testes Postman estão preparados, mas os resultados reais da execução devem ser registados depois de executar a API e o cliente no ambiente da equipa.

## 1. Âmbito atribuído

O documento *Projeto – Componente 3* da Equipa 5 atribui ao David:

- Interface JavaFX da entidade **Utilizador**;
- **Login e gestão de sessão**;
- Interface JavaFX da entidade **Agendamento**;
- Documentação.

As interfaces de Objeto, Reclamação, Locais/Locky, Armazém e Prateleira permanecem atribuídas aos respetivos colegas. Os ecrãs desenvolvidos nesta versão são integrados no menu comum sem substituir os respetivos módulos.

## 2. Estrutura adicionada ou alterada

### Classes Java

| Package / ficheiro | Responsabilidade |
|---|---|
| `controller/LoginController.java` | Login por email/contacto, validação do perfil devolvido pela API, criação de sessão e navegação para o menu. |
| `controller/UtilizadoresController.java` | Listagem, filtro, criação, atribuição ao edifício e eliminação de utilizadores. |
| `controller/CriarUtilizadorController.java` | Formulário de criação de utilizador, incluindo seleção opcional de edifício para funcionário. |
| `controller/AtribuirFuncionarioController.java` | Lista funcionários e edifícios; executa PATCH para atribuir/remover o edifício. |
| `controller/CriarContaController.java` | Criação de conta de cliente. |
| `controller/MinhaContaController.java` | Consulta e eliminação da própria conta, usando o ID da sessão. |
| `controller/AgendamentosClienteController.java` | Consulta dos próprios agendamentos, seleção de objeto presencial elegível, criação, reagendamento e cancelamento. |
| `controller/AgendamentosFuncionarioController.java` | Consulta por intervalo e futuros, filtro pelo edifício, conclusão do levantamento e processamento opcional de expirados. |
| `dto/LoginPedido.java` | DTO de pedido do login: `identificador` e `password`. |
| `dto/UtilizadorDTO.java` | Resposta da API de utilizador. A propriedade `password` não é guardada na sessão. |
| `dto/CriarUtilizadorPedido.java` | Corpo JSON de criação de utilizador, de acordo com o DTO da C2. |
| `dto/AgendamentoDTO.java` | DTO de resposta de agendamento, incluindo `LocalDateTime`. |
| `dto/ReclamacaoDTO.java` | Campos da reclamação necessários para filtrar o levantamento presencial aprovado. |
| `dto/LocalResumoDTO.java` | Resumo do edifício devolvido por `GET /api/locais`. |
| `util/JsonUtil.java` | Configuração Jackson com `JavaTimeModule`. |
| `service/ApiService.java` | Serviço HTTP comum, preservando `get`, `post`, `put`, `patch` e `delete`. |
| `session/Sessao.java` | Guarda apenas ID, nome, perfil normalizado e dados do edifício do funcionário. Mantém também o método `iniciar(Long, String, String)` para compatibilidade com código anterior. |
| `util/Navegacao.java` | Carregamento de FXML e CSS; caminho corrigido para `/CSS/style.css`. |
| `controller/MenuController.java` | Liga as opções Utilizadores, Meus agendamentos, Minha conta e Agendamentos às respetivas páginas FXML. Mantém os restantes itens para integração pelos colegas. |

### Ficheiros FXML

| FXML | Controlador |
|---|---|
| `views/common/login.fxml` | `LoginController` |
| `views/admin/utilizadores.fxml` | `UtilizadoresController` |
| `views/admin/criar-utilizador.fxml` | `CriarUtilizadorController` |
| `views/admin/atribuir-funcionario.fxml` | `AtribuirFuncionarioController` |
| `views/cliente/criar-conta.fxml` | `CriarContaController` |
| `views/cliente/minha-conta.fxml` | `MinhaContaController` |
| `views/cliente/agendamentos.fxml` | `AgendamentosClienteController` |
| `views/funcionario/agendamentos.fxml` | `AgendamentosFuncionarioController` |

Os ficheiros usam o `CSS/style.css` existente. Não foi criado um CSS alternativo.

## 3. Contratos confirmados na Componente 2

Os pedidos abaixo foram conferidos nos controladores, serviços e DTOs da Componente 2 (`LP2627_En-5_C2.zip`). A implementação segue o código dos controladores, não exemplos presumidos.

### Autenticação

`POST /api/utilizadores/login`

```json
{
  "identificador": "cliente@exemplo.pt",
  "password": "palavra-passe"
}
```

`identificador` aceita email ou contacto. A API devolve `UtilizadorDTO`. O mapper da Componente 2 define a palavra-passe de resposta como `null`. A aplicação normaliza `Admin`/`Administrador`, `Funcionario`/`Funcionário` e `Cliente` para os três nomes apresentados na interface.

A opção escolhida no ComboBox não dá permissões: o login só continua quando o perfil devolvido pela API coincide com o selecionado.

### Utilizadores

| Método | Endpoint | Comportamento observado no controller C2 |
|---|---|---|
| GET | `/api/utilizadores` | Lista `UtilizadorDTO`. |
| GET | `/api/utilizadores/{id}` | Consulta um utilizador. |
| POST | `/api/utilizadores` | Recebe `UtilizadorDTO`; devolve 201. Campos usados: `tipoUtilizador`, `password`, `nomeUtilizador`, `email`, `contacto`, `localTrabalhoId`. |
| GET | `/api/utilizadores/tipo/{tipo}` | Lista por valor exato de tipo; o código usa `Funcionario` para procurar funcionários. |
| PATCH | `/api/utilizadores/{id}/local-trabalho?localTrabalhoId={id}` | Atribui edifício. |
| PATCH | `/api/utilizadores/{id}/local-trabalho` | Remove a atribuição, porque `localTrabalhoId` é opcional. |
| DELETE | `/api/utilizadores/{id}` | Elimina; devolve 204. A API bloqueia a eliminação de administradores (403) e pode bloquear contas ligadas a Locky ocupado (409). |

A atribuição é à entidade `Local` (edifício). Não é feita a um armazém ou prateleira.

### Agendamentos

| Método | Endpoint | Comportamento observado no controller C2 |
|---|---|---|
| POST | `/api/agendamentos?objetoId=...&utilizadorId=...&dataHora=...` | Cria a partir de parâmetros de query; devolve 201 e `AgendamentoDTO`. Não usa body JSON. |
| GET | `/api/agendamentos` | Lista todos os agendamentos. |
| GET | `/api/agendamentos/{id}` | Consulta por ID. |
| GET | `/api/agendamentos/utilizador/{utilizadorId}` | Lista os agendamentos de um utilizador. |
| GET | `/api/agendamentos/objeto/{objetoId}` | Consulta o agendamento de um objeto. |
| GET | `/api/agendamentos/intervalo?inicio=...&fim=...` | Consulta por intervalo ISO date-time. |
| GET | `/api/agendamentos/futuros` | Lista agendamentos futuros. |
| PUT | `/api/agendamentos/{id}?novaDataHora=...` | Reagenda por parâmetro query; devolve o DTO atualizado. |
| PUT | `/api/agendamentos/{id}/concluir?funcionarioId=...` | Conclui o levantamento; a API valida perfil e edifício do funcionário, marca o objeto `Concluído`, liberta a prateleira e remove o agendamento. |
| DELETE | `/api/agendamentos/{id}` | Cancela; a implementação devolve 200 com mensagem. |

O DTO de resposta `AgendamentoDTO` contém `id`, `dataHora`, `objetoId`, `objetoDescricao`, `localRecolha`, `utilizadorId` e `utilizadorNome`.

No ecrã do funcionário, `GET /api/agendamentos/intervalo` e `GET /api/agendamentos/futuros` são cruzados com `GET /api/objetos` para manter na tabela apenas os objetos cujo `localRecolhaId` corresponde ao edifício da sessão. O botão **Verificar expirados** chama `POST /api/agendamentos/expirados` apenas depois de confirmação explícita. Este endpoint não recebe `funcionarioId` nem `localId`: o serviço processa globalmente os agendamentos com data anterior a `LocalDateTime.now().minusDays(1)`. A operação pode afetar agendamentos de outros edifícios; por isso, o aviso de confirmação identifica expressamente esse âmbito. Não executar como teste de rotina sem autorização da equipa/docente e sem uma base de dados de teste.

## 4. Integração com reclamações e levantamento presencial

O percurso esperado antes de criar um agendamento presencial é:

1. O funcionário regista o objeto e este fica associado a um edifício.
2. O cliente apresenta uma reclamação sobre o objeto.
3. A reclamação é aprovada.
4. A interface da Reclamação (responsabilidade do Diogo) permite escolher levantamento presencial, através de `POST /api/reclamacoes/{id}/levantamento/presencial?utilizadorId=...&localId=...`.
5. A API atribui o objeto ao cliente e muda o estado para `Autorizado para Levantamento`.
6. O ecrã `Meus agendamentos` lista apenas objetos que correspondem a reclamação do cliente autenticado, aprovada, com `tipoLevantamento=PRESENCIAL`, e estado `Autorizado para Levantamento`.
7. O cliente escolhe o objeto e data/hora futura; o cliente JavaFX envia o POST de agendamento.

O cliente não cria um agendamento Locky. A seleção de Locky e a lógica respetiva pertencem ao fluxo da reclamação/Locky.

## 5. Limitação de autorização da API C2

A API recebida não implementa token, cookie de sessão ou autenticação por pedido. Vários endpoints recebem `utilizadorId`, `funcionarioId` ou `id` diretamente no URL. Assim, a sessão JavaFX não constitui uma barreira de segurança do lado do servidor.

Na interface, o ID usado nas consultas/criações do cliente vem de `Sessao`, a tabela apresenta apenas os agendamentos desse ID, e os métodos de reagendar/cancelar voltam a confirmar que o `AgendamentoDTO.utilizadorId` corresponde à sessão. Para descobrir os objetos presenciais, a API C2 só disponibiliza `GET /api/reclamacoes` sem filtro por cliente; o cliente filtra pelo ID de sessão. O funcionário recebe a lista de agendamentos e objetos da API e filtra os que têm `localRecolhaId` igual ao seu `localTrabalhoId`. A API volta a verificar o edifício na conclusão.

Estas medidas limitam a interface, mas não garantem autorização contra pedidos HTTP manipulados. A proteção real exige alterações na API, fora do âmbito dos controladores JavaFX atribuídos.

## 6. Abrir e executar no Eclipse

1. Instalar JDK 21 e confirmar `java -version`.
2. Abrir Eclipse com suporte Maven (m2e).
3. Selecionar `File > Import... > Maven > Existing Maven Projects`.
4. Escolher a pasta `LP2627_E5_C3` e importar o `pom.xml` existente. Não criar outro Maven project.
5. Clicar com o botão direito no projeto e escolher `Maven > Update Project...`.
6. Confirmar no `pom.xml` Java 21, JavaFX 21.0.13.1, Jackson 2.17.0 e `jackson-datatype-jsr310` 2.17.0.
7. Iniciar MySQL, Mailpit (se exigido pelo backend) e a aplicação Spring Boot da Componente 2, conforme a configuração da equipa.
8. Confirmar que a API está em `http://localhost:8080` ou definir a propriedade de JVM `-Dperdidosachados.api.url=http://host:porta`.
9. Executar `App.java` como Java Application ou executar `clean javafx:run` em `Run As > Maven Build`.
10. Para abrir um FXML no Scene Builder: botão direito no ficheiro em `src/main/resources/views` e `Open With > Scene Builder` (ou `File > Open` no Scene Builder). Verificar `fx:controller`, `fx:id` e `onAction` antes de guardar.

O ambiente de geração desta versão não tinha Maven instalado nem a API/base de dados em execução; por isso não foi possível confirmar uma compilação ou execução end-to-end nesta sessão. A verificação XML dos FXML e a correspondência dos IDs/eventos com os controladores foi feita estaticamente.

## 7. Testes Postman

Importar:

- `docs/David_Utilizadores_Agendamentos.postman_collection.json`
- `docs/David_C3.postman_environment.json`

Selecionar o ambiente `Equipa05 — David C3 (local)`. Confirmar `baseUrl`. O primeiro pedido consulta os edifícios e, se `localId` estiver vazio, seleciona o primeiro. É preferível definir manualmente um `localId` que tenha armazém e capacidade de prateleira para os dois objetos temporários.

Definir `adminId` para um administrador existente, para o teste negativo de tentativa de eliminação.

Executar a coleção pela ordem. A coleção gera email/contactos únicos e datas futuras/passadas dinamicamente. Os testes de agendamento criam dois objetos e duas reclamações temporárias através dos endpoints da C2, aprovam-nas e escolhem levantamento presencial para preparar os pedidos de agendamento. Estes pedidos de preparação não representam alteração das responsabilidades do David sobre as interfaces de Objeto e Reclamação.

A coleção testa:

- Consulta de utilizadores, funcionários e edifícios;
- Consulta de agendamentos por intervalo e de agendamentos futuros;
- Criação de funcionário e cliente temporários;
- PATCH de atribuição, remoção e nova atribuição ao edifício;
- Login por email e contacto; palavra-passe errada (401);
- Email/contacto duplicados (409) e criação com campo obrigatório em falta (400);
- Recusa de eliminar administrador (403);
- Agendamento com data passada (400), criação válida (201), consulta e listagem do cliente;
- Reagendamento inválido para o passado (400), reagendamento válido (200), cancelamento (200) e verificação de remoção (404);
- Conclusão inválida por cliente (403), conclusão válida por funcionário do edifício (200), objeto `Concluído` e agendamento removido;
- Processamento de expirados, opcional e desativado por predefinição (`executarExpirados=NAO`), porque o endpoint atua globalmente;
- Eliminação e verificação das contas temporárias (204/404).

A API C2 não exige corpo JSON no POST de agendamento nem no PUT de reagendamento; os valores são parâmetros de query. Os testes usam os códigos devolvidos pelos controladores reais e não a resposta genérica indicada em alguns elementos OpenAPI.

## 8. Testes na interface JavaFX

| Ecrã | Cenário válido | Cenário inválido / esperado |
|---|---|---|
| Login | Login por email e por contacto, com perfil coincidente | Palavra-passe errada; perfil escolhido diferente do perfil devolvido; erro apresentado e menu não aberto |
| Criar conta | Cliente com nome, email, contacto e palavra-passe válidos | Campos em branco, email inválido, contacto diferente de 9 algarismos, email/contacto repetido |
| Utilizadores | Carregar tabela e filtrar os três perfis | Falha de API apresenta mensagem; sem linha selecionada não permite eliminar |
| Criar utilizador | Criar Funcionário ou Cliente com dados válidos | Dados obrigatórios inválidos; duplicado devolve mensagem da API |
| Atribuir funcionário | Selecionar funcionário e edifício existente; guardar | Sem funcionário ou sem edifício selecionado não envia PATCH |
| Eliminar utilizador | Confirmar eliminação de conta descartável | Cancelar/fechar confirmação não envia DELETE; administrador não é eliminável |
| Minha conta | Consultar os dados da sessão | Sem sessão ativa não consulta; cancelar confirmação não elimina a conta |
| Meus agendamentos | Consultar registos próprios; criar para objeto com reclamação aprovada e levantamento presencial | Sem objeto elegível, data passada, hora inválida, sem registo selecionado, erro API |
| Reagendar | Selecionar um agendamento próprio e nova data futura | Data passada ou agendamento de outro utilizador é recusado no cliente/API |
| Cancelar | Confirmar cancelamento de agendamento próprio | Cancelar/fechar diálogo não envia DELETE |
| Agendamentos do funcionário | Pesquisar intervalo, consultar futuros e concluir um registo do edifício | Datas/horas inválidas; conta sem edifício; cliente não conclui; funcionário de outro edifício é recusado pela API |
| Verificar expirados | Confirmar explicitamente a operação e observar o número devolvido | Cancelar a confirmação não envia POST; lembrar que a operação trata o sistema inteiro e só deve ser usada em ambiente de teste autorizado |

Guardar capturas de ecrã reais, com dados de teste não sensíveis, depois de executar os testes.

## 9. Git — branch individual `david`

O ZIP `LP2627_E5_C3(4).zip` não contém a pasta `.git`. Por isso, não permite criar uma branch dentro do repositório partilhado. Deve clonar o repositório GitHub da Componente 3 criado pela equipa e trabalhar aí; não reutilizar o repositório Git da Componente 2.

### Eclipse

1. `File > Import > Git > Projects from Git (with smart import)`.
2. Clonar o repositório GitHub da C3 partilhado pela equipa.
3. Na perspetiva `Git Repositories`, expandir `Branches > Local`.
4. Clicar com o botão direito na branch base usada pela equipa e escolher `Switch To > New Branch`.
5. Nome: `david`; confirmar `Checkout new branch`.
6. Copiar/integrar os ficheiros desta versão para a cópia do repositório partilhado, preservando alterações recentes dos colegas.
7. Rever `Git Staging`, criar commits pequenos com mensagens claras e `Push Branch`.

### Comandos equivalentes

Substituir `<branch-base>` pela branch real do repositório (não assumir que se chama `main`):

```bash
git status
git switch <branch-base>
git pull
git switch -c david
# copiar/integrar os ficheiros revistos e testar
git add src pom.xml docs
git commit -m "Implementa login, utilizadores e agendamentos"
git push -u origin david
```

Antes de integrar na branch comum, fazer pull/review e resolver conflitos com Afonso/Diogo. Não substituir páginas de outras responsabilidades.

## 10. Explicação para a apresentação oral

### Percurso do login

1. `LoginController.onLogin()` valida perfil selecionado, identificador e palavra-passe.
2. Cria `LoginPedido(identificador, password)`.
3. Executa `Task<UtilizadorDTO>` para não bloquear a thread JavaFX.
4. Em `Task.call()`, Jackson serializa `LoginPedido` e `ApiService.post()` envia `POST /api/utilizadores/login`.
5. `UtilizadorController.fazerLogin()` chama `UtilizadorService.fazerLogin()` na C2.
6. `UtilizadorMapper.toDTO()` devolve dados do utilizador com `password=null`.
7. O cliente desserializa a resposta; `onSucceeded` normaliza/compara perfil e cria a `Sessao`.
8. `Navegacao.abrir()` carrega `/views/common/menu.fxml`.

### Percurso da criação de agendamento

1. `AgendamentosClienteController.onCriarAgendamento()` exige um objeto elegível e data/hora futura.
2. A aplicação usa `Sessao.getUtilizadorId()` em vez de pedir ao cliente para escrever o seu ID.
3. Codifica a data/hora ISO como parâmetro de query.
4. Um `Task` chama `ApiService.post()` com `POST /api/agendamentos?...` e sem body.
5. O controller C2 chama `AgendamentoService.criarAgendamento()`, que valida data, estado do objeto, Locky, duplicação e titularidade da reclamação presencial.
6. A API devolve 201 e `AgendamentoDTO`; o cliente atualiza a tabela.

### Percurso da gestão pelo funcionário

1. O funcionário pesquisa um intervalo, através de `onPesquisarIntervalo()`, ou seleciona `Futuros`, através de `onFuturos()`.
2. `consultar()` executa em `Task` os GET dos agendamentos e objetos.
3. Associa `AgendamentoDTO.objetoId` a `ObjetoDTO.localRecolhaId` e apresenta apenas os registos do edifício guardado na sessão.
4. Depois de confirmar, `onConcluirLevantamento()` envia `PUT /api/agendamentos/{id}/concluir?funcionarioId={sessaoId}`.
5. A C2 valida perfil e edifício. Em sucesso, marca o objeto `Concluído`, liberta a prateleira e remove o agendamento. A interface atualiza a tabela.

### Processamento de agendamentos expirados

O botão `Verificar expirados` chama `POST /api/agendamentos/expirados` após uma confirmação que avisa que a operação é global. O serviço C2 seleciona registos anteriores a `agora - 1 dia`, repõe o estado do objeto para `Em Armazém` ou `Aguardando Armazém`, conforme a existência de prateleira, elimina o agendamento e devolve a quantidade processada. Este endpoint não está limitado ao edifício nem ao funcionário autenticado. O teste Postman correspondente está desativado por predefinição e só deve ser ativado (`executarExpirados=SIM`) num ambiente de teste dedicado, depois de autorização da equipa.

### Critérios de avaliação (documento da professora)

A componente é avaliada com **70% implementação** e **30% apresentação oral**. Dentro da implementação, os pesos são: coerência com o Product Backlog 10%; boas práticas no desenho das classes 5%; validação e tratamento de erros 10%; funcionalidades selecionadas 55%; utilização do GitHub 10%; revisão/verificação do código 10%. Na discussão individual, cada estudante deve identificar o seu contributo, explicar o percurso do pedido interface/API/resposta/interface e explicar, testar ou modificar o código. A apresentação é obrigatória e a classificação mínima da Componente 3 e discussão individual é 10/20.

## 11. Estado de verificação desta entrega

- FXML: analisados como XML válido e verificados os IDs/eventos dos ecrãs adicionados contra os controladores correspondentes, incluindo pesquisa por intervalo, futuros, expirados e conclusão do funcionário.
- Contratos: conferidos nos controllers, services e DTOs da C2.
- Postman: coleção e ambiente criados; **não executados contra um servidor nesta sessão**.
- Maven: o ambiente de construção não disponibilizou o comando `mvn`; **a compilação não foi executada nesta sessão**.
- JavaFX: interface não foi iniciada com API/base de dados reais; **os resultados observados na UI permanecem por preencher**.

Antes da entrega, executar `mvn clean javafx:run`, correr os pedidos Postman, repetir os cenários na UI e registar os resultados reais no PDF `Equipa05_AI.pdf` e nas evidências de teste da equipa.

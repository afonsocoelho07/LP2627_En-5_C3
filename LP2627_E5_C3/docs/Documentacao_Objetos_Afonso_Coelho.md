# Objetos, Correspondências e Arquivo — Documentação

Afonso Coelho (n.º 53706) · Equipa 5 · LP2627_E5_C3 · branch Afonso_Coelho

Esta parte do cliente JavaFX permite gerir objetos perdidos e encontrados, pesquisar correspondências, consultar o arquivo e ver a estatística de entregas. Todos os dados vêm da API REST da Componente 2.

## 1. Funcionalidades e pedidos à API

| Perfil | Funcionalidade | Pedido HTTP |
| --- | --- | --- |
| Funcionário | Consultar e pesquisar objetos | GET /api/objetos, /marca, /tipo, /cor, /estado/{valor}, /pesquisa?palavra= |
| Funcionário | Registar objeto encontrado | POST /api/objetos/encontrados |
| Funcionário e Cliente | Editar objeto | PUT /api/objetos/{id} |
| Funcionário | Associar objetos | POST /api/objetos/{id1}/associacoes/{id2}?funcionarioId= |
| Funcionário | Desassociar objetos | DELETE /api/objetos/{id}/associacoes?funcionarioId= |
| Funcionário | Arquivar e destino final (Doado/Eliminado) | PUT /api/objetos/{id}/arquivo e /destino-final |
| Funcionário | Verificar expirações | POST /api/objetos/expiracoes |
| Funcionário | Pesquisar correspondências | POST /api/correspondencias |
| Cliente | Objetos disponíveis | GET /api/objetos/disponiveis e GET /api/locais |
| Cliente | Os meus objetos e registar perdido | GET /api/objetos/utilizador/{id} e POST /api/objetos |
| Administrador | Consultar arquivo | GET /api/arquivo?utilizadorId= |
| Administrador e Funcionário | Estatística de entregas | GET /api/objetos/estatisticas/entregas |

São usados GET, POST, PUT e DELETE. As relações 1:N usadas são Utilizador → Objetos (os meus objetos) e Local → Objetos (local de recolha e correspondências). O funcionário nunca escolhe nem consulta edifícios, armazéns ou prateleiras: o seu local de trabalho é lido em GET /api/utilizadores/{id}.

## 2. Organização do código

| Camada | Classes | Responsabilidade |
| --- | --- | --- |
| Vistas | views/objetos/*.fxml | Layout feito em FXML (Scene Builder) |
| Controllers | GestaoObjetosController, ObjetoFormController, … | Tratam os eventos da interface |
| Serviço | ObjetoService | Monta os pedidos e converte o JSON com Jackson |
| Comunicação | ApiService | Envia o pedido HTTP e verifica o código da resposta |
| DTO | ObjetoDTO, ObjetoRequest, CorrespondenciaRequest | Dados trocados com a API |
| Utilitários | TarefaApi, Alertas, Datas | Task em segundo plano, mensagens e datas |

## 3. Exemplos representativos

**Comunicação com a API.** O controller pede os dados ao ObjetoService, que usa o ApiService. Se a API responder com erro, o ApiService lança uma exceção com a mensagem enviada pela API.

```java
// ObjetoService
public List<ObjetoDTO> listarTodos() throws IOException, InterruptedException {
    return lerLista(apiService.get("/api/objetos"));
}
```

**Apresentação numa tabela.** Cada coluna indica o campo que mostra. O pedido corre numa Task para a janela não bloquear; a tabela só é atualizada no fim, na thread do JavaFX.

```java
colunaMarca.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().marca()));

TarefaApi.executar("consultar-objetos", objetoService::listarTodos,
        objetos -> tabela.getItems().setAll(objetos),
        erro -> Alertas.erro("Não foi possível consultar os objetos", erro));
```

**Validação de formulários.** Antes de enviar, o formulário verifica a data (formato dd/MM/aaaa HH:mm, não futura) e os campos obrigatórios. A API volta a validar.

```java
LocalDateTime data = Datas.lerInterface(campoData.getText());
if (data == null) {
    Alertas.erro("Data inválida", "Indique a data e a hora no formato dd/MM/aaaa HH:mm.");
    return;
}
```

**Tratamento de erros e confirmações.** Os erros da API aparecem com o código e a mensagem (por exemplo "Erro HTTP 409: Só é possível arquivar processos concluídos"). Com a API parada aparece "Não foi possível contactar a API". Desassociar, arquivar, destino final e verificar expirações pedem confirmação e só avançam com OK.

## 4. Pontos de atenção

1. **Arquivo.** O ArquivoService da Componente 2 só aceita o tipo "Admin"; o resto da API aceita "Admin" e "Administrador". Se o administrador estiver guardado como "Administrador", a API devolve 403 e a interface explica porquê. A correção seria uma linha no ArquivoService. Não foi aplicada: precisa de acordo da equipa.

   ```java
   if (!"Admin".equalsIgnoreCase(utilizador.getTipoUtilizador())
           && !"Administrador".equalsIgnoreCase(utilizador.getTipoUtilizador())) {
   ```

2. **Edição pelo cliente.** O cliente só vê e edita os objetos que registou (GET /api/objetos/utilizador/{id} e verificação no controller). A Componente 2 não limita a edição por estado, por isso a interface também não o faz.
3. **Reclamar objeto.** O botão está nos objetos disponíveis. Abre /views/reclamacoes/nova-reclamacao.fxml e entrega o objeto ao controller que implementar RecebeObjetoReclamado. Enquanto essa página não existir, mostra um aviso. A reclamação é implementada pelo Diogo Cardoso.
4. **Tipo do funcionário.** A API exige "Funcionario" (sem acento) nas operações de objetos.
5. **Pesquisa por "Doado/Eliminado".** O "/" no caminho do URL pode ser rejeitado pelo servidor. Não foi testado.

## 5. Executar e testar

1. Iniciar o MySQL, o Mailpit e a Componente 2 (porta 8080), com a configuração atual.
2. No Eclipse: Maven → Update Project.
3. Teste sem login: executar `src/test/java/.../TesteSessaoLauncher.java` (Run As → Java Application) e escolher um utilizador real. Repetir para administrador, funcionário e cliente. Esta classe é só para testes.
4. Com o login integrado: Run As → Maven build…, Goals `clean javafx:run`.

| Teste | Passos | Resultado esperado | Resultado observado |
| --- | --- | --- | --- |
| Consulta | Funcionário → Gestão de objetos | Tabela igual a GET /api/objetos no Postman | |
| Validação | Registar encontrado com data 31/02/2026 | Erro de data e nenhum pedido enviado | |
| Registo | Registar encontrado válido | Estado "Em Armazém" | |
| Associar | Perdido + encontrado do local | Estado "Autorizado para Levantamento" | |
| Desassociar | Cancelar e depois confirmar | Cancelar não muda nada; OK repõe os estados | |
| Correspondências | Marca, tipo e cor de um objeto em armazém | Mesma lista que POST /api/correspondencias | |
| Cliente | Os meus objetos → registar e editar | Objeto "Perdido" na lista; edição guardada | |
| Reclamar | Selecionar disponível → Reclamar objeto | Aviso de integração (sem página do Diogo) | |
| Arquivo | Administrador → Arquivo | Lista ou mensagem 403 explicada | |
| Estatística | Dashboard do administrador | Taxa igual a GET /api/objetos/estatisticas/entregas | |
| Erro | Parar a API e clicar Mostrar todos | "Não foi possível contactar a API" | |

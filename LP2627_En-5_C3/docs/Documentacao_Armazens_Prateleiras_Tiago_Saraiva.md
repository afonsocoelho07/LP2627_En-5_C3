# Armazéns e Prateleiras — Documentação

Tiago Saraiva (n.º 53814) · Equipa 5 · LP2627_E5_C3 · branch `Tiago_Saraiva`

Esta parte do cliente JavaFX permite ao **Administrador** consultar a estrutura hierárquica dos locais (Edifícios → Armazéns → Prateleiras) numa única `TreeTableView`, criar/editar/eliminar armazéns (associados a edifícios existentes) e criar prateleiras (associadas a armazéns existentes). Todos os dados são obtidos em tempo real da API REST da Componente 2.

---

## 1. Funcionalidades e pedidos à API

| Perfil | Funcionalidade | Pedido HTTP |
| --- | --- | --- |
| Administrador | Consultar edifícios (relação 1:N com armazéns) | `GET /api/locais` |
| Administrador | Consultar armazéns | `GET /api/armazens` |
| Administrador | Criar armazém associado a um edifício | `POST /api/armazens` |
| Administrador | Editar nome e/ou edifício de um armazém | `PUT /api/armazens/{id}` |
| Administrador | Verificar ocupação das prateleiras antes de eliminar | `GET /api/locais/detalhes` |
| Administrador | Eliminar armazém e prateleiras vazias em cascata | `DELETE /api/armazens/{id}` |
| Administrador | Consultar prateleiras | `GET /api/prateleiras` |
| Administrador | Criar prateleira associada a um armazém | `POST /api/prateleiras` |

- Estão implementadas e testáveis operações **GET, POST, PUT e DELETE** sobre a relação 1:N **Edifício → Armazém → Prateleira**.
- Não existe `PUT` para prateleiras na Componente 2, pelo que não foi criada edição de prateleiras.
- O `DELETE /api/prateleiras/{id}?funcionarioId=...` da Componente 2 exige perfil `Funcionario`, pelo que a eliminação individual de prateleiras não é exposta ao Administrador.
- O perfil **Funcionário** (e o perfil **Cliente**) não tem menus, consultas nem formulários de edifícios, armazéns ou prateleiras.

---

## 2. Organização do código

| Camada | Ficheiros | Responsabilidade |
| --- | --- | --- |
| Vistas | `views/locais/locais.fxml`, `armazem-form.fxml`, `prateleira-form.fxml`, `eliminar-armazem.fxml` | Layout em FXML compatível com Scene Builder e `style.css` comum |
| Controladores | `LocaisController`, `ArmazemFormController`, `PrateleiraFormController`, `EliminarArmazemController` | Eventos da interface, validações e atualização da `TreeTableView` |
| Serviço | `LocalArmazemService` | Chamadas HTTP via `ApiService` e conversão JSON com `JsonUtil.MAPPER` (Jackson) |
| DTOs | `ArmazemDTO`, `PrateleiraDTO`, `LocalDetalheDTO`, `LinhaLocal` (e reutilização de `LocalResumoDTO`) | Dados trocados com a API e modelo da `TreeTableView` |
| Comuns reutilizados | `ApiService`, `Sessao`, `Navegacao`, `MenuController`, `TarefaApi`, `Alertas`, `Perfis`, `style.css` | Estrutura base da Equipa 5 |

---

## 3. Integração com o trabalho do Filipe Neves

A página `Locais` (`/views/locais/locais.fxml`) é única e partilhada:
- Contém os botões `+ Criar edifício`, `+ Criar armazém` e `+ Criar prateleira` na mesma barra.
- O botão `+ Criar edifício` carrega `/views/locais/criar-edificio.fxml` (a implementar pelo Filipe Neves); enquanto esse ficheiro não existir na branch, apresenta um aviso informativo sem causar exceção.

---

## 4. Plano de testes (JavaFX)

Executar com MySQL e a Componente 2 ativos em `http://localhost:8080`, usando `clean javafx:run`.

| Teste | Passos | Resultado esperado | Resultado observado |
| --- | --- | --- | --- |
| Restrição de perfil | Entrar como Funcionário e Cliente | Menu `Locais` não aparece | |
| Consulta (`GET`) | Entrar como Administrador → `Locais` | `TreeTableView` igual aos dados reais da API | |
| Criar armazém (`POST`) | `+ Criar armazém` → nome vazio; depois nome válido + edifício | Erro de validação no vazio; criação e atualização da árvore no válido | |
| Editar armazém (`PUT`) | Selecionar armazém → `Editar armazém` → alterar nome/edifício | Pré-preenchimento correto; árvore atualizada após guardar | |
| Criar prateleira (`POST`) | `+ Criar prateleira` → lotação `0` ou texto; depois código e lotação `> 0` | Erro de validação no inválido; prateleira aparece no armazém escolhido | |
| Eliminar armazém com objetos | Selecionar armazém com objetos → `Eliminar armazém` | Aviso de objetos armazenados e botão desativado | |
| Eliminar armazém vazio (`DELETE`) | Selecionar armazém vazio → `Eliminar armazém` → Cancelar e depois OK | Cancelar mantém registo; OK elimina (`204`) e atualiza árvore | |
| API parada | Parar Componente 2 → `Atualizar` | Alerta de erro claro sem bloquear a janela | |

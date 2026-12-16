# Reclamações e escolha do levantamento — Diogo Cardoso

## Funcionalidades

- Cliente: consultar as próprias reclamações, criar uma reclamação sobre um objeto disponível, consultar o estado e o motivo da rejeição, eliminar uma reclamação pendente e escolher a modalidade de levantamento quando aprovada.
- Funcionário: consultar as reclamações ativas do seu edifício, aprovar e rejeitar com indicação do motivo.
- Levantamentos: consultar o local presencial ou o ponto Locky e o estado do cacifo. O levantamento presencial encaminha para a página de agendamentos.

A Componente 3 usa o ApiService, a sessão e a navegação existentes. Os pedidos são efetuados em segundo plano; os botões ficam bloqueados durante as operações.

## Pedidos à API

| Método | Caminho |
| --- | --- |
| GET | /api/reclamacoes |
| GET | /api/reclamacoes/funcionario/{funcionarioId} |
| POST | /api/reclamacoes |
| PUT | /api/reclamacoes/{id} |
| DELETE | /api/reclamacoes/{id} |
| GET | /api/objetos/{id} |
| GET | /api/locais/pontos-locky |
| POST | /api/reclamacoes/{id}/levantamento/presencial?utilizadorId={id}&localId={localId} |
| POST | /api/reclamacoes/{id}/levantamento/locky?utilizadorId={id}&pontoId={pontoId} |
| GET | /api/reclamacoes/{id}/levantamento?utilizadorId={id} |

## Testes manuais a realizar com a Componente 2

1. Entrar como cliente, selecionar um objeto disponível e criar uma reclamação. Verificar o ID e os detalhes na lista.
2. Entrar como funcionário do local, confirmar que a reclamação aparece e aprová-la. Testar a rejeição noutra reclamação com e sem motivo.
3. Voltar ao cliente, escolher levantamento presencial e confirmar que o respetivo objeto fica disponível nos agendamentos.
4. Aprovar outra reclamação e escolher Locky. Confirmar que apenas aparecem pontos do local de recolha com cacifos livres e consultar o estado do levantamento.
5. Criar uma reclamação pendente, eliminá-la e verificar a atualização da tabela. Confirmar que uma já aprovada não pode ser eliminada nesta interface.
6. Confirmar que outro cliente não vê estes registos e outro funcionário só vê reclamações do seu local.
7. Confirmar que os pedidos falhados mostram erro e que não é possível submeter duas vezes enquanto o pedido decorre.

O teste com a API real deve ser realizado no Eclipse com o MySQL, o Mailpit e a Componente 2 em execução.

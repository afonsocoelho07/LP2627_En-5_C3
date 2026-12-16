package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoRequestDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import javafx.beans.binding.Bindings;
import javafx.scene.control.TextInputDialog;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * controlador javafx da vista de gestao de reclamacoes pelo funcionario
 * permite consultar as reclamacoes do local filtrar por estado e aprovar ou rejeitar
 * atraves da api em segundo plano atualizando sempre a tabela
 *
 * @author diogo cardoso
 */
public class GestaoReclamacoesFuncionarioController {

    /** filtro pelo estado da reclamacao */
    @FXML
    private ComboBox<String> cmbFiltroEstado;

    /** botao que atualiza os dados da pagina */
    @FXML
    private Button btnAtualizar;

    /** botao que aprova a reclamacao selecionada */
    @FXML
    private Button btnAprovar;

    /** botao que rejeita a reclamacao selecionada */
    @FXML
    private Button btnRejeitar;

    /** texto que apresenta o estado da operacao */
    @FXML
    private Label lblStatus;

    /** tabela que apresenta as reclamacoes do local de trabalho */
    @FXML
    private TableView<ReclamacaoDTO> tblTodasReclamacoes;

    /** coluna do identificador da reclamacao */
    @FXML
    private TableColumn<ReclamacaoDTO, Long> colId;

    /** coluna do identificador do cliente */
    @FXML
    private TableColumn<ReclamacaoDTO, Long> colUtilizadorId;

    /** coluna do identificador do objeto */
    @FXML
    private TableColumn<ReclamacaoDTO, Long> colObjetoId;

    /** coluna dos detalhes da reclamacao */
    @FXML
    private TableColumn<ReclamacaoDTO, String> colDetalhes;

    /** coluna do estado da reclamacao */
    @FXML
    private TableColumn<ReclamacaoDTO, String> colEstado;

    /** coluna da modalidade de levantamento */
    @FXML
    private TableColumn<ReclamacaoDTO, String> colTipoLevantamento;

    /** servico que comunica com a api */
    private final ApiService apiService = new ApiService();

    /** lista dos registos de reclamacoes consultados */
    private List<ReclamacaoDTO> registos = List.of();

    /**
     * configura as colunas da tabela o filtro de estado e inicia o carregamento
     * das reclamacoes ativas do local
     */
    @FXML
    private void initialize() {
        tblTodasReclamacoes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        colUtilizadorId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().utilizadorId()));
        colObjetoId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().objetoId()));
        colDetalhes.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().detalhes() != null ? c.getValue().detalhes() : ""));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().estado() != null ? c.getValue().estado() : ""));
        colTipoLevantamento.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().tipoLevantamento() != null ? c.getValue().tipoLevantamento() : ""));

        cmbFiltroEstado.getItems().setAll("TODAS", "PENDENTE", "APROVADA");
        cmbFiltroEstado.setValue("TODAS");
        cmbFiltroEstado.setOnAction(e -> filtrarTabela());

        var semSelecao = Bindings.createBooleanBinding(() -> {
            ReclamacaoDTO r = tblTodasReclamacoes.getSelectionModel().getSelectedItem();
            return r == null || !"PENDENTE".equalsIgnoreCase(r.estado());
        }, tblTodasReclamacoes.getSelectionModel().selectedItemProperty());
        btnAprovar.disableProperty().bind(semSelecao.or(btnAtualizar.disableProperty()));
        btnRejeitar.disableProperty().bind(semSelecao.or(btnAtualizar.disableProperty()));

        carregarTodas();
    }

    /**
     * atualiza a lista de reclamacoes a partir da api
     */
    @FXML
    private void onAtualizar() {
        carregarTodas();
    }

    /**
     * aprova a reclamacao selecionada na tabela
     */
    @FXML
    private void onAprovar() {
        if (btnAprovar.isDisabled()) return;
        if (Alertas.confirmar("Aprovar reclamação", "Confirma a aprovação?")) {
            alterarEstado("APROVADA", null);
        }
    }

    /**
     * rejeita a reclamacao selecionada na tabela
     */
    @FXML
    private void onRejeitar() {
        if (btnRejeitar.isDisabled()) return;
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle("Rejeitar reclamação");
        dialogo.setHeaderText("Indique o motivo da rejeição");
        dialogo.showAndWait().ifPresent(motivo -> {
            if (motivo.isBlank()) {
                Alertas.erro("Validação", "Indique um motivo de rejeição.");
            } else {
                alterarEstado("REJEITADA", motivo.trim());
            }
        });
    }

    /**
     * atualiza o estado da reclamacao selecionada via put api reclamacoes id
     * e recarrega a tabela apos a operacao
     *
     * @param novoEstado novo estado a atribuir a reclamacao
     * @param motivo motivo da rejeicao
     */
    private void alterarEstado(String novoEstado, String motivo) {
        ReclamacaoDTO selecionada = tblTodasReclamacoes.getSelectionModel().getSelectedItem();
        if (btnAtualizar.isDisabled() || !Perfis.FUNCIONARIO.equals(Sessao.getPerfil())
                || selecionada == null || selecionada.id() == null || !"PENDENTE".equalsIgnoreCase(selecionada.estado())) {
            return;
        }

        ReclamacaoRequestDTO pedido = new ReclamacaoRequestDTO(
                selecionada.utilizadorId(),
                selecionada.objetoId(),
                selecionada.detalhes(),
                novoEstado,
                motivo);

        Long funcionarioId = Sessao.getUtilizadorId();
        if (funcionarioId == null) return;
        btnAtualizar.setDisable(true);
        lblStatus.setText("A atualizar reclamação #" + selecionada.id() + " para " + novoEstado + "...");

        TarefaApi.executar(
                "alterar-estado-reclamacao",
                () -> {
                    // confirma que a reclamacao continua pendente no local do funcionario
                    List<ReclamacaoDTO> atuais = JsonUtil.MAPPER.readValue(
                            apiService.get("/api/reclamacoes/funcionario/" + funcionarioId),
                            new TypeReference<List<ReclamacaoDTO>>() {});
                    if (atuais.stream().noneMatch(r -> selecionada.id().equals(r.id())
                            && "PENDENTE".equalsIgnoreCase(r.estado()))) {
                        throw new IllegalArgumentException("A reclamação já não está pendente no seu local.");
                    }
                    String json = JsonUtil.MAPPER.writeValueAsString(pedido);
                    return apiService.put("/api/reclamacoes/" + selecionada.id(), json);
                },
                resposta -> {
                    btnAtualizar.setDisable(false);
                    lblStatus.setText("Reclamação #" + selecionada.id() + " atualizada para " + novoEstado + ".");
                    carregarTodas();
                },
                erro -> {
                    btnAtualizar.setDisable(false);
                    lblStatus.setText("");
                    Alertas.erro("Erro ao alterar estado", erro);
                });
    }

    /**
     * obtem as reclamacoes ativas do local do funcionario
     */
    private void carregarTodas() {
        if (btnAtualizar.isDisabled()) return;
        Long funcionarioId = Sessao.getUtilizadorId();
        if (funcionarioId == null || !Perfis.FUNCIONARIO.equals(Sessao.getPerfil())) {
            lblStatus.setText("Sessão de funcionário necessária.");
            btnAtualizar.setDisable(true);
            return;
        }
        btnAtualizar.setDisable(true);
        lblStatus.setText("A carregar reclamações...");

        TarefaApi.executar(
                "carregar-reclamacoes-funcionario",
                () -> {
                    String json = apiService.get("/api/reclamacoes/funcionario/" + funcionarioId);
                    return JsonUtil.MAPPER.readValue(
                            json, new TypeReference<List<ReclamacaoDTO>>() {});
                },
                lista -> {
                    btnAtualizar.setDisable(false);
                    registos = lista;
                    filtrarTabela();
                    lblStatus.setText("Total de reclamações: " + registos.size());
                },
                erro -> {
                    btnAtualizar.setDisable(false);
                    registos = List.of();
                    filtrarTabela();
                    lblStatus.setText("Não foi possível consultar as reclamações do local.");
                    Alertas.erro("Erro ao carregar reclamações", erro);
                });
    }

    /**
     * filtra os registos em memoria consoante o estado selecionado
     */
    private void filtrarTabela() {
        String filtro = cmbFiltroEstado.getValue();
        if (filtro == null || "TODAS".equalsIgnoreCase(filtro)) {
            tblTodasReclamacoes.getItems().setAll(registos);
        } else {
            List<ReclamacaoDTO> filtrados = registos.stream()
                    .filter(r -> r.estado() != null && filtro.equalsIgnoreCase(r.estado().trim()))
                    .toList();
            tblTodasReclamacoes.getItems().setAll(filtrados);
        }
    }
}

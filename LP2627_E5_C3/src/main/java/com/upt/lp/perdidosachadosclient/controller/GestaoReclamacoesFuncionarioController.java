package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoRequestDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Controlador JavaFX da vista de gestão de reclamações pelo funcionário.
 * Permite consultar todas as reclamações, filtrar por estado e aprovar ou rejeitar
 * através da API em segundo plano, atualizando sempre a tabela.
 *
 * @author Diogo Cardoso
 */
public class GestaoReclamacoesFuncionarioController {

    @FXML
    private ComboBox<String> cmbFiltroEstado;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnAprovar;

    @FXML
    private Button btnRejeitar;

    @FXML
    private Label lblStatus;

    @FXML
    private TableView<ReclamacaoDTO> tblTodasReclamacoes;

    @FXML
    private TableColumn<ReclamacaoDTO, Long> colId;

    @FXML
    private TableColumn<ReclamacaoDTO, Long> colUtilizadorId;

    @FXML
    private TableColumn<ReclamacaoDTO, Long> colObjetoId;

    @FXML
    private TableColumn<ReclamacaoDTO, String> colDescricao;

    @FXML
    private TableColumn<ReclamacaoDTO, String> colEstado;

    @FXML
    private TableColumn<ReclamacaoDTO, String> colTipoLevantamento;

    private final ApiService apiService = new ApiService();

    private final ObjectMapper objectMapper = new ObjectMapper();

    private List<ReclamacaoDTO> registos = List.of();

    /**
     * Configura as colunas da tabela, o filtro de estado e inicia o carregamento
     * de todas as reclamações.
     */
    @FXML
    private void initialize() {
        tblTodasReclamacoes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        colUtilizadorId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().utilizadorId()));
        colObjetoId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().objetoId()));
        colDescricao.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().descricao() != null ? c.getValue().descricao() : ""));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().estado() != null ? c.getValue().estado() : ""));
        colTipoLevantamento.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().tipoLevantamento() != null ? c.getValue().tipoLevantamento() : ""));

        cmbFiltroEstado.getItems().setAll("TODAS", "PENDENTE", "APROVADA", "REJEITADA");
        cmbFiltroEstado.setValue("TODAS");
        cmbFiltroEstado.setOnAction(e -> filtrarTabela());

        var semSelecao = tblTodasReclamacoes.getSelectionModel().selectedItemProperty().isNull();
        btnAprovar.disableProperty().bind(semSelecao.or(btnAtualizar.disableProperty()));
        btnRejeitar.disableProperty().bind(semSelecao.or(btnAtualizar.disableProperty()));

        carregarTodas();
    }

    /**
     * Atualiza a lista de reclamações a partir da API.
     */
    @FXML
    private void onAtualizar() {
        carregarTodas();
    }

    /**
     * Aprova a reclamação selecionada na tabela.
     */
    @FXML
    private void onAprovar() {
        alterarEstado("APROVADA");
    }

    /**
     * Rejeita a reclamação selecionada na tabela.
     */
    @FXML
    private void onRejeitar() {
        alterarEstado("REJEITADA");
    }

    /**
     * Atualiza o estado da reclamação selecionada via {@code PUT /api/reclamacoes/{id}}
     * numa {@link Task} em segundo plano e recarrega a tabela após a operação.
     *
     * @param novoEstado novo estado a atribuir à reclamação
     */
    private void alterarEstado(String novoEstado) {
        ReclamacaoDTO selecionada = tblTodasReclamacoes.getSelectionModel().getSelectedItem();
        if (selecionada == null || selecionada.id() == null) {
            return;
        }

        ReclamacaoRequestDTO pedido = new ReclamacaoRequestDTO(
                selecionada.utilizadorId(),
                selecionada.objetoId(),
                selecionada.descricao(),
                novoEstado,
                selecionada.tipoLevantamento());

        btnAtualizar.setDisable(true);
        lblStatus.setText("A atualizar reclamação #" + selecionada.id() + " para " + novoEstado + "...");

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                String json = objectMapper.writeValueAsString(pedido);
                apiService.put("/api/reclamacoes/" + selecionada.id(), json);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            btnAtualizar.setDisable(false);
            lblStatus.setText("Reclamação #" + selecionada.id() + " atualizada para " + novoEstado + ".");
            carregarTodas();
        });

        task.setOnFailed(e -> {
            btnAtualizar.setDisable(false);
            lblStatus.setText("");
            mostrarErro("Erro ao alterar estado: " + task.getException().getMessage());
        });

        Thread worker = new Thread(task, "alterar-estado-reclamacao");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Obtém todas as reclamações registadas via {@code GET /api/reclamacoes}
     * numa {@link Task} em segundo plano.
     */
    private void carregarTodas() {
        btnAtualizar.setDisable(true);
        lblStatus.setText("A carregar reclamações...");

        Task<List<ReclamacaoDTO>> task = new Task<>() {
            @Override
            protected List<ReclamacaoDTO> call() throws Exception {
                String json = apiService.get("/api/reclamacoes");
                return objectMapper.readValue(json, new TypeReference<List<ReclamacaoDTO>>() {});
            }
        };

        task.setOnSucceeded(e -> {
            btnAtualizar.setDisable(false);
            registos = task.getValue();
            filtrarTabela();
            lblStatus.setText("Total de reclamações: " + registos.size());
        });

        task.setOnFailed(e -> {
            btnAtualizar.setDisable(false);
            lblStatus.setText("");
            mostrarErro("Erro ao carregar reclamações: " + task.getException().getMessage());
        });

        Thread worker = new Thread(task, "carregar-reclamacoes-funcionario");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Filtra os registos em memória consoante o estado selecionado.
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

    /**
     * Apresenta uma caixa de diálogo de erro ao funcionário.
     *
     * @param msg mensagem descritiva do erro
     */
    private void mostrarErro(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

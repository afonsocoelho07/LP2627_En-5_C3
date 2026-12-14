package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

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
 * Controlador JavaFX da vista de consulta das reclamações do cliente autenticado.
 * Carrega as reclamações via API numa {@link Task} em segundo plano, filtra pelo
 * utilizador em sessão e permite navegar para nova reclamação, escolha de
 * levantamento ou detalhe presencial.
 *
 * @author Diogo Cardoso
 */
public class MinhasReclamacoesController {

    @FXML
    private ComboBox<String> cmbEstadoFiltro;

    @FXML
    private Button btnAtualizar;

    @FXML
    private Button btnNovaReclamacao;

    @FXML
    private Button btnEscolherLevantamento;

    @FXML
    private Button btnDetalhePresencial;

    @FXML
    private Label lblFeedback;

    @FXML
    private TableView<ReclamacaoDTO> tblReclamacoes;

    @FXML
    private TableColumn<ReclamacaoDTO, Long> colId;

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

    private List<ReclamacaoDTO> todasReclamacoes = List.of();

    /**
     * Inicializa as colunas da tabela, o filtro de estado e o carregamento inicial
     * das reclamações do utilizador autenticado.
     */
    @FXML
    private void initialize() {
        tblReclamacoes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        colObjetoId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().objetoId()));
        colDescricao.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().descricao() != null ? c.getValue().descricao() : ""));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().estado() != null ? c.getValue().estado() : ""));
        colTipoLevantamento.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().tipoLevantamento() != null ? c.getValue().tipoLevantamento() : "Por definir"));

        cmbEstadoFiltro.getItems().setAll("TODAS", "PENDENTE", "APROVADA", "REJEITADA");
        cmbEstadoFiltro.setValue("TODAS");
        cmbEstadoFiltro.setOnAction(e -> aplicarFiltro());

        var semSelecao = tblReclamacoes.getSelectionModel().selectedItemProperty().isNull();
        btnEscolherLevantamento.disableProperty().bind(semSelecao.or(btnAtualizar.disableProperty()));
        btnDetalhePresencial.disableProperty().bind(semSelecao.or(btnAtualizar.disableProperty()));

        carregarReclamacoes();
    }

    /**
     * Atualiza a listagem de reclamações a partir da API.
     */
    @FXML
    private void onAtualizar() {
        carregarReclamacoes();
    }

    /**
     * Navega para a vista de criação de uma nova reclamação.
     */
    @FXML
    private void onNovaReclamacao() {
        Navegacao.abrirVista(btnNovaReclamacao, "/views/reclamacao/nova_reclamacao.fxml");
    }

    /**
     * Abre a vista de escolha da modalidade de levantamento para a reclamação selecionada.
     */
    @FXML
    private void onEscolherLevantamento() {
        ReclamacaoDTO selecionada = tblReclamacoes.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarAlerta("Seleção em falta", "Selecione uma reclamação na tabela.");
            return;
        }
        EscolherLevantamentoController.setReclamacaoSelecionada(selecionada);
        Navegacao.abrirVista(btnEscolherLevantamento, "/views/reclamacao/escolher_levantamento.fxml");
    }

    /**
     * Abre a vista de detalhe do levantamento presencial para a reclamação selecionada.
     */
    @FXML
    private void onDetalhePresencial() {
        ReclamacaoDTO selecionada = tblReclamacoes.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarAlerta("Seleção em falta", "Selecione uma reclamação na tabela.");
            return;
        }
        LevantamentoPresencialController.setReclamacaoSelecionada(selecionada);
        Navegacao.abrirVista(btnDetalhePresencial, "/views/reclamacao/levantamento_presencial.fxml");
    }

    /**
     * Executa uma {@link Task} em segundo plano para obter as reclamações via API
     * e filtrá-las pelo utilizador autenticado em {@link Sessao}.
     */
    private void carregarReclamacoes() {
        Long utilizadorId = Sessao.getUtilizadorId();
        if (utilizadorId == null) {
            mostrarAlerta("Sessão inválida", "Não foi possível obter o utilizador autenticado.");
            return;
        }

        btnAtualizar.setDisable(true);
        lblFeedback.setText("A carregar reclamações...");

        Task<List<ReclamacaoDTO>> task = new Task<>() {
            @Override
            protected List<ReclamacaoDTO> call() throws Exception {
                String json = apiService.get("/api/reclamacoes");
                List<ReclamacaoDTO> lista = objectMapper.readValue(json, new TypeReference<List<ReclamacaoDTO>>() {});
                return lista.stream()
                        .filter(r -> utilizadorId.equals(r.utilizadorId()))
                        .toList();
            }
        };

        task.setOnSucceeded(e -> {
            btnAtualizar.setDisable(false);
            todasReclamacoes = task.getValue();
            aplicarFiltro();
            lblFeedback.setText("Total de reclamações do utilizador: " + todasReclamacoes.size());
        });

        task.setOnFailed(e -> {
            btnAtualizar.setDisable(false);
            lblFeedback.setText("Erro ao carregar reclamações.");
            mostrarAlerta("Erro de comunicação", task.getException().getMessage());
        });

        Thread worker = new Thread(task, "carregar-minhas-reclamacoes");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Aplica o filtro de estado selecionado na interface sobre as reclamações carregadas.
     */
    private void aplicarFiltro() {
        String filtro = cmbEstadoFiltro.getValue();
        if (filtro == null || "TODAS".equalsIgnoreCase(filtro)) {
            tblReclamacoes.getItems().setAll(todasReclamacoes);
        } else {
            List<ReclamacaoDTO> filtradas = todasReclamacoes.stream()
                    .filter(r -> r.estado() != null && filtro.equalsIgnoreCase(r.estado().trim()))
                    .toList();
            tblReclamacoes.getItems().setAll(filtradas);
        }
    }

    /**
     * Apresenta uma caixa de diálogo informativa ao utilizador.
     *
     * @param titulo título da janela de alerta
     * @param mensagem mensagem informativa a apresentar
     */
    private void mostrarAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}

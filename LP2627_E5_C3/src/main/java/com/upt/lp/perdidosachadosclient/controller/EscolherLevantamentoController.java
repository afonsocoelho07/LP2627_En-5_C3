package com.upt.lp.perdidosachadosclient.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoRequestDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;

/**
 * Controlador JavaFX da vista de escolha da modalidade de levantamento (Presencial ou Locky)
 * para uma reclamação selecionada, permitindo também navegar para agendamentos e Locky.
 *
 * @author Diogo Cardoso
 */
public class EscolherLevantamentoController {

    private static ReclamacaoDTO reclamacaoSelecionada;

    @FXML
    private Label lblReclamacaoInfo;

    @FXML
    private RadioButton rbPresencial;

    @FXML
    private RadioButton rbLocky;

    @FXML
    private Button btnConfirmar;

    @FXML
    private Button btnIntegrarAgendamento;

    @FXML
    private Button btnIntegrarLocky;

    @FXML
    private Button btnVoltar;

    @FXML
    private Label lblEstadoOperacao;

    private final ToggleGroup grupoModalidade = new ToggleGroup();

    private final ApiService apiService = new ApiService();

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Define a reclamação selecionada na vista anterior antes da abertura deste ecrã.
     *
     * @param reclamacao objeto {@link ReclamacaoDTO} selecionado pelo cliente
     */
    public static void setReclamacaoSelecionada(ReclamacaoDTO reclamacao) {
        reclamacaoSelecionada = reclamacao;
    }

    /**
     * Inicializa o grupo de modalidade e preenche a informação da reclamação selecionada.
     */
    @FXML
    private void initialize() {
        rbPresencial.setToggleGroup(grupoModalidade);
        rbLocky.setToggleGroup(grupoModalidade);
        rbPresencial.setSelected(true);

        if (reclamacaoSelecionada != null) {
            lblReclamacaoInfo.setText("Reclamação #" + reclamacaoSelecionada.id()
                    + " | Objeto #" + reclamacaoSelecionada.objetoId()
                    + " | Estado: " + reclamacaoSelecionada.estado());
            if ("LOCKY".equalsIgnoreCase(reclamacaoSelecionada.tipoLevantamento())) {
                rbLocky.setSelected(true);
            }
        } else {
            lblReclamacaoInfo.setText("Nenhuma reclamação selecionada.");
            btnConfirmar.setDisable(true);
        }
    }

    /**
     * Guarda a modalidade de levantamento escolhida através do endpoint
     * {@code PUT /api/reclamacoes/{id}} numa {@link Task} em segundo plano.
     */
    @FXML
    private void onConfirmar() {
        if (reclamacaoSelecionada == null || reclamacaoSelecionada.id() == null) {
            return;
        }
        String modalidade = rbLocky.isSelected() ? "LOCKY" : "PRESENCIAL";

        ReclamacaoRequestDTO pedido = new ReclamacaoRequestDTO(
                reclamacaoSelecionada.utilizadorId(),
                reclamacaoSelecionada.objetoId(),
                reclamacaoSelecionada.descricao(),
                reclamacaoSelecionada.estado(),
                modalidade);

        btnConfirmar.setDisable(true);
        lblEstadoOperacao.setText("A guardar modalidade de levantamento...");

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                String json = objectMapper.writeValueAsString(pedido);
                apiService.put("/api/reclamacoes/" + reclamacaoSelecionada.id(), json);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            btnConfirmar.setDisable(false);
            lblEstadoOperacao.setText("Modalidade atualizada para: " + modalidade);
            reclamacaoSelecionada = new ReclamacaoDTO(
                    reclamacaoSelecionada.id(),
                    reclamacaoSelecionada.utilizadorId(),
                    reclamacaoSelecionada.objetoId(),
                    reclamacaoSelecionada.descricao(),
                    reclamacaoSelecionada.estado(),
                    modalidade,
                    reclamacaoSelecionada.agendamentoId(),
                    reclamacaoSelecionada.lockyId());
        });

        task.setOnFailed(e -> {
            btnConfirmar.setDisable(false);
            lblEstadoOperacao.setText("");
            mostrarErro("Erro ao guardar levantamento: " + task.getException().getMessage());
        });

        Thread worker = new Thread(task, "escolher-levantamento");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Navega para a vista de agendamentos do cliente.
     */
    @FXML
    private void onIntegrarAgendamento() {
        Navegacao.abrirVista(btnIntegrarAgendamento, "/views/agendamento/meus_agendamentos.fxml");
    }

    /**
     * Navega para a vista de cacifos Locky.
     */
    @FXML
    private void onIntegrarLocky() {
        Navegacao.abrirVista(btnIntegrarLocky, "/views/locky/locky.fxml");
    }

    /**
     * Regressa à vista das reclamações do cliente.
     */
    @FXML
    private void onVoltar() {
        Navegacao.abrirVista(btnVoltar, "/views/reclamacao/minhas_reclamacoes.fxml");
    }

    /**
     * Apresenta uma caixa de diálogo de erro ao utilizador.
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

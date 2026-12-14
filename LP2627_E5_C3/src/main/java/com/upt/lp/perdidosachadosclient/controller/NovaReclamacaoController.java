package com.upt.lp.perdidosachadosclient.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoRequestDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controlador JavaFX responsável pela criação de uma nova reclamação de objeto encontrado.
 * Valida os campos do formulário e submete o pedido via API em segundo plano.
 *
 * @author Diogo Cardoso
 */
public class NovaReclamacaoController {

    @FXML
    private TextField txtObjetoId;

    @FXML
    private TextArea txtDescricao;

    @FXML
    private Button btnSubmeter;

    @FXML
    private Button btnVoltar;

    @FXML
    private Label lblMensagem;

    private final ApiService apiService = new ApiService();

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Valida os campos obrigatórios e submete a reclamação através de
     * {@code POST /api/reclamacoes} numa {@link Task} em segundo plano.
     */
    @FXML
    private void onSubmeter() {
        Long utilizadorId = Sessao.getUtilizadorId();
        if (utilizadorId == null) {
            mostrarErro("Sessão inválida: utilizador não autenticado.");
            return;
        }

        String objetoIdTexto = txtObjetoId.getText() != null ? txtObjetoId.getText().trim() : "";
        String descricao = txtDescricao.getText() != null ? txtDescricao.getText().trim() : "";

        if (objetoIdTexto.isEmpty()) {
            mostrarErro("Indique o ID do objeto encontrado.");
            return;
        }

        long objetoId;
        try {
            objetoId = Long.parseLong(objetoIdTexto);
            if (objetoId <= 0) {
                mostrarErro("O ID do objeto deve ser um número inteiro positivo.");
                return;
            }
        } catch (NumberFormatException ex) {
            mostrarErro("O ID do objeto tem de ser numérico.");
            return;
        }

        if (descricao.isEmpty()) {
            mostrarErro("Preencha a descrição/justificação da reclamação.");
            return;
        }

        ReclamacaoRequestDTO pedido = new ReclamacaoRequestDTO(
                utilizadorId,
                objetoId,
                descricao,
                null,
                null);

        btnSubmeter.setDisable(true);
        btnVoltar.setDisable(true);
        lblMensagem.setText("A submeter reclamação...");

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                String json = objectMapper.writeValueAsString(pedido);
                apiService.post("/api/reclamacoes", json);
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            btnSubmeter.setDisable(false);
            btnVoltar.setDisable(false);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Reclamação criada");
            alert.setHeaderText(null);
            alert.setContentText("A reclamação foi submetida com sucesso.");
            alert.showAndWait();
            Navegacao.abrirVista(btnSubmeter, "/views/reclamacao/minhas_reclamacoes.fxml");
        });

        task.setOnFailed(e -> {
            btnSubmeter.setDisable(false);
            btnVoltar.setDisable(false);
            lblMensagem.setText("");
            mostrarErro("Não foi possível criar a reclamação: " + task.getException().getMessage());
        });

        Thread worker = new Thread(task, "criar-reclamacao");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Regressa à vista de consulta das reclamações do cliente.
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
        alert.setTitle("Validação / Erro");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

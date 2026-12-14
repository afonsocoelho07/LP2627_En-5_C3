package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
  controla a consulta e a eliminação da conta do utilizador autenticado
 */
public class MinhaContaController {

    @FXML private Label nome;
    @FXML private Label email;
    @FXML private Label contacto;
    @FXML private Label perfil;
    @FXML private Label localTrabalho;
    @FXML private Label mensagem;

    private final ApiService apiService = new ApiService();

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
    private void initialize() {
        carregarConta();
    }

    /**
      obtém os dados da conta autenticada
     */
    private void carregarConta() {
        Long id = Sessao.getUtilizadorId();
        if (id == null) {
            mensagem.setText("Não existe uma sessão ativa.");
            return;
        }
        mensagem.setText("A consultar os dados da conta...");
        Task<UtilizadorDTO> task = new Task<>() {
            @Override protected UtilizadorDTO call() throws Exception {
                String json = apiService.get("/api/utilizadores/" + id);
                return JsonUtil.MAPPER.readValue(json, UtilizadorDTO.class);
            }
        };
        task.setOnSucceeded(event -> {
            UtilizadorDTO utilizador = task.getValue();
            nome.setText(texto(utilizador.nomeUtilizador()));
            email.setText(texto(utilizador.email()));
            contacto.setText(utilizador.contacto() == null ? "—" : utilizador.contacto().toString());
            perfil.setText(texto(Sessao.normalizarPerfil(utilizador.tipoUtilizador())));
            localTrabalho.setText(utilizador.nomeLocalTrabalho() == null ? "—" : utilizador.nomeLocalTrabalho());
            mensagem.setText("");
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível consultar a conta", task.getException()));
        Thread worker = new Thread(task, "consultar-minha-conta");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onEliminarConta() {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Eliminar conta");
        confirmacao.setHeaderText("Confirmar eliminação da tua conta?");
        confirmacao.setContentText("A API elimina a conta e os registos associados. Se existir um objeto num cacifo ocupado, a eliminação pode ser impedida.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Long id = Sessao.getUtilizadorId();
        mensagem.setText("A eliminar a conta...");
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                apiService.delete("/api/utilizadores/" + id);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            Sessao.terminar();
            try {
                Stage stage = (Stage) nome.getScene().getWindow();
                Navegacao.abrir(stage, "/views/common/login.fxml");
                Alert sucesso = new Alert(Alert.AlertType.INFORMATION);
                sucesso.setHeaderText("Conta eliminada");
                sucesso.setContentText("A conta foi eliminada com sucesso.");
                sucesso.showAndWait();
            } catch (IOException e) {
                mostrarErro("Conta eliminada, mas não foi possível abrir o login", e);
            }
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível eliminar a conta", task.getException()));
        Thread worker = new Thread(task, "eliminar-minha-conta");
        worker.setDaemon(true);
        worker.start();
    }

    /**
      obtém um valor textual seguro para apresentação ou validação
     */
    private String texto(String valor) { return valor == null || valor.isBlank() ? "—" : valor; }

    /**
      apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String titulo, Throwable erro) {
        mensagem.setText(erro == null ? titulo : erro.getMessage());
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(titulo);
        alert.setContentText(erro == null ? "Erro inesperado." : erro.getMessage());
        alert.showAndWait();
    }
}

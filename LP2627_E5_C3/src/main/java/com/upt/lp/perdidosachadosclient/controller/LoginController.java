package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.dto.LoginPedido;
import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
  controla a autenticação e o início da sessão do utilizador
 */
public class LoginController {

    @FXML private ComboBox<String> tipoUtilizador;
    @FXML private TextField emailContacto;
    @FXML private PasswordField password;
    @FXML private Label mensagem;
    @FXML private Button botaoLogin;
    @FXML private Button botaoCriarConta;

    private final ApiService apiService = new ApiService();

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
    private void initialize() {
        tipoUtilizador.getItems().setAll("Administrador", "Funcionário", "Cliente");
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onLogin() {
        String perfilEscolhido = tipoUtilizador.getValue();
        String identificador = emailContacto.getText() == null ? "" : emailContacto.getText().trim();
        String palavraPasse = password.getText() == null ? "" : password.getText();

        if (perfilEscolhido == null) {
            mensagem.setText("Selecione o tipo de utilizador.");
            return;
        }
        if (identificador.isBlank()) {
            mensagem.setText("Introduza o email ou contacto.");
            return;
        }
        if (palavraPasse.isBlank()) {
            mensagem.setText("Introduza a palavra-passe.");
            return;
        }

        // Nunca manter uma sessão anterior se uma nova autenticação falhar.
        Sessao.terminar();
        LoginPedido pedido = new LoginPedido(identificador, palavraPasse);
        botaoLogin.setDisable(true);
        botaoCriarConta.setDisable(true);
        mensagem.setText("A autenticar...");

        Task<UtilizadorDTO> task = new Task<>() {
            @Override
    /**
      executa a operação de comunicação com a api
     */
            protected UtilizadorDTO call() throws Exception {
                String jsonPedido = JsonUtil.MAPPER.writeValueAsString(pedido);
                String resposta = apiService.post("/api/utilizadores/login", jsonPedido);
                return JsonUtil.MAPPER.readValue(resposta, UtilizadorDTO.class);
            }
        };

        task.setOnSucceeded(event -> {
            botaoLogin.setDisable(false);
            botaoCriarConta.setDisable(false);

            UtilizadorDTO utilizador = task.getValue();
            String perfilApi = Sessao.normalizarPerfil(utilizador.tipoUtilizador());
            if (perfilApi == null) {
                mensagem.setText("A API devolveu um perfil não reconhecido. Contacte a equipa.");
                return;
            }
            if (!perfilApi.equals(perfilEscolhido)) {
                mensagem.setText("O perfil selecionado não corresponde ao perfil da conta.");
                return;
            }

            try {
                Sessao.iniciar(utilizador);
                Stage stage = (Stage) botaoLogin.getScene().getWindow();
                Navegacao.abrir(stage, "/views/common/menu.fxml");
            } catch (IOException | RuntimeException e) {
                Sessao.terminar();
                mostrarErro("Não foi possível abrir o menu", e.getMessage());
            }
        });

        task.setOnFailed(event -> {
            botaoLogin.setDisable(false);
            botaoCriarConta.setDisable(false);
            mensagem.setText(task.getException() == null
                    ? "Não foi possível autenticar." : task.getException().getMessage());
        });

        Thread worker = new Thread(task, "autenticacao-utilizador");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onCriarConta() {
        try {
            Stage stage = (Stage) botaoCriarConta.getScene().getWindow();
            Navegacao.abrir(stage, "/views/cliente/criar-conta.fxml");
        } catch (IOException e) {
            mostrarErro("Não foi possível abrir a criação de conta", e.getMessage());
        }
    }

    /**
      apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String cabecalho, String detalhe) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(cabecalho);
        alert.setContentText(detalhe == null ? "Erro inesperado." : detalhe);
        alert.showAndWait();
    }
}

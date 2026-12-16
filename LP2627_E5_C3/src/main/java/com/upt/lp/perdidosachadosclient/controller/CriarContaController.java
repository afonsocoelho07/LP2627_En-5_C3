package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.dto.CriarUtilizadorPedido;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * controla a criacao de contas de cliente
 */
public class CriarContaController {

    /** campo do nome do utilizador */
    @FXML private TextField nome;
    /** campo do email do utilizador */
    @FXML private TextField email;
    /** campo do contacto do utilizador */
    @FXML private TextField contacto;
    /** campo da palavra passe */
    @FXML private PasswordField password;
    /** texto que apresenta as mensagens da operacao */
    @FXML private Label mensagem;
    /** botao que confirma a criacao */
    @FXML private Button botaoCriar;
    /** botao que regressa a pagina anterior */
    @FXML private Button botaoVoltar;

    /** servico que comunica com a api */
    private final ApiService apiService = new ApiService();

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onCriar() {
        String nomeValor = campo(nome);
        String emailValor = campo(email);
        String contactoValor = campo(contacto);
        String passwordValor = password.getText() == null ? "" : password.getText();

        if (nomeValor.isBlank() || emailValor.isBlank() || contactoValor.isBlank() || passwordValor.isBlank()) {
            mensagem.setText("Preencha todos os campos.");
            return;
        }
        if (!emailValor.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            mensagem.setText("Introduza um endereço de email válido.");
            return;
        }
        if (!contactoValor.matches("\\d{9}")) {
            mensagem.setText("O contacto deve conter exatamente 9 algarismos.");
            return;
        }

        int numeroContacto;
        try {
            numeroContacto = Integer.parseInt(contactoValor);
        } catch (NumberFormatException e) {
            mensagem.setText("O contacto indicado não é válido.");
            return;
        }

        CriarUtilizadorPedido pedido = new CriarUtilizadorPedido(
                Perfis.CLIENTE, passwordValor, nomeValor, emailValor, numeroContacto, null);
        // durante o pedido nao e possivel criar outra vez nem sair da pagina
        botaoCriar.setDisable(true);
        botaoVoltar.setDisable(true);
        mensagem.setText("A criar conta de cliente...");

        Task<Void> task = new Task<>() {
            /**
             * envia o pedido de criacao da conta
             *
             * @return nulo quando a criacao termina
             * @throws Exception quando o pedido falha
             */
            @Override protected Void call() throws Exception {
                apiService.post("/api/utilizadores", JsonUtil.MAPPER.writeValueAsString(pedido));
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Conta criada");
            alert.setContentText("A conta de cliente foi criada. Pode agora iniciar sessão.");
            alert.showAndWait();
            voltarAoLogin();
        });
        task.setOnFailed(event -> {
            botaoCriar.setDisable(false);
            botaoVoltar.setDisable(false);
            mensagem.setText(task.getException() == null ? "Não foi possível criar a conta." : Alertas.mensagem(task.getException()));
        });
        Thread worker = new Thread(task, "criar-conta-cliente");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onVoltar() {
        voltarAoLogin();
    }

    /**
     * regressa ao ecra de autenticacao
     */
    private void voltarAoLogin() {
        try {
            Stage stage = (Stage) nome.getScene().getWindow();
            Navegacao.abrir(stage, "/views/common/login.fxml");
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Não foi possível voltar ao login");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * obtem um valor textual seguro para apresentacao ou validacao
     *
     * @param campo campo de texto consultado
     * @return texto do campo sem espacos no inicio ou no fim
     */
    private String campo(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }
}

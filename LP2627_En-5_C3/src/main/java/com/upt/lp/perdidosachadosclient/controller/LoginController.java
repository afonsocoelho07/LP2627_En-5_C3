package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.dto.LoginPedido;
import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;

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
 * controla a autenticacao e o inicio da sessao
 */
public class LoginController {

    /** lista com o perfil escolhido */
    @FXML
    private ComboBox<String> tipoUtilizador;

    /** campo do email ou contacto */
    @FXML
    private TextField emailContacto;

    /** campo da palavra passe */
    @FXML
    private PasswordField password;

    /** texto onde aparecem as mensagens */
    @FXML
    private Label mensagem;

    /** botao iniciar sessao */
    @FXML
    private Button botaoLogin;

    /** botao criar conta */
    @FXML
    private Button botaoCriarConta;

    /** servico comum de comunicacao com a api */
    private final ApiService apiService = new ApiService();

    /**
     * inicializa os tipos de utilizador
     * mostra os nomes administrador funcionario e cliente
     */
    @FXML
    private void initialize() {

        tipoUtilizador.getItems().setAll(
                Perfis.nomeApresentado(Perfis.ADMIN),
                Perfis.nomeApresentado(Perfis.FUNCIONARIO),
                Perfis.nomeApresentado(Perfis.CLIENTE));
    }

    /**
     * valida os dados e autentica o utilizador
     * pedido post api utilizadores login
     * o perfil escolhido tem de ser igual ao tipo da conta
     */
    @FXML
    private void onLogin() {

        String perfilEscolhido = tipoUtilizador.getValue();

        String identificador = emailContacto.getText() == null
                ? "" : emailContacto.getText().trim();

        String palavraPasse = password.getText() == null
                ? "" : password.getText();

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

        Sessao.terminar();

        LoginPedido pedido = new LoginPedido(
                identificador, palavraPasse);

        botaoLogin.setDisable(true);
        botaoCriarConta.setDisable(true);

        mensagem.setText("A autenticar...");

        Task<UtilizadorDTO> task = new Task<>() {

            /**
             * envia o pedido de autenticacao
             *
             * @return dados do utilizador autenticado
             * @throws Exception quando o pedido falha
             */
            @Override
            protected UtilizadorDTO call() throws Exception {

                String jsonPedido =
                        JsonUtil.MAPPER.writeValueAsString(pedido);

                String resposta = apiService.post(
                        "/api/utilizadores/login", jsonPedido);

                return JsonUtil.MAPPER.readValue(
                        resposta, UtilizadorDTO.class);
            }
        };

        task.setOnSucceeded(event -> {

            botaoLogin.setDisable(false);
            botaoCriarConta.setDisable(false);

            UtilizadorDTO utilizador = task.getValue();

            if (utilizador == null || utilizador.id() == null) {
                mensagem.setText("Resposta de autenticação inválida.");
                return;
            }

            String perfilApi = Perfis.normalizar(
                    utilizador.tipoUtilizador());

            if (perfilApi == null) {
                mensagem.setText("Tipo de utilizador não reconhecido.");
                return;
            }

            if (!perfilApi.equals(
                    Sessao.tipoParaApi(perfilEscolhido))) {

                mensagem.setText(
                        "O perfil selecionado não corresponde ao perfil da conta.");

                return;
            }

            try {

                Sessao.iniciar(utilizador);

                Stage stage = (Stage)
                        botaoLogin.getScene().getWindow();

                Navegacao.abrir(
                        stage, "/views/common/menu.fxml");

            } catch (IOException | RuntimeException e) {

                Sessao.terminar();

                mostrarErro(
                        "Não foi possível abrir o menu",
                        e.getMessage());
            }
        });

        task.setOnFailed(event -> {

            botaoLogin.setDisable(false);
            botaoCriarConta.setDisable(false);

            Sessao.terminar();

            mensagem.setText(task.getException() == null
                    ? "Não foi possível autenticar."
                    : Alertas.mensagem(task.getException()));
        });

        Thread worker = new Thread(
                task, "autenticacao-utilizador");

        worker.setDaemon(true);
        worker.start();
    }

    /**
     * abre a pagina de criacao de conta
     */
    @FXML
    private void onCriarConta() {

        try {

            Stage stage = (Stage)
                    botaoCriarConta.getScene().getWindow();

            Navegacao.abrir(
                    stage, "/views/cliente/criar-conta.fxml");

        } catch (IOException e) {

            mostrarErro(
                    "Não foi possível abrir a criação de conta",
                    e.getMessage());
        }
    }

    /**
     * apresenta uma mensagem de erro
     *
     * @param cabecalho titulo do erro
     * @param detalhe texto do erro
     */
    private void mostrarErro(String cabecalho, String detalhe) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setHeaderText(cabecalho);

        alert.setContentText(
                detalhe == null ? "Erro inesperado." : detalhe);

        alert.showAndWait();
    }
}
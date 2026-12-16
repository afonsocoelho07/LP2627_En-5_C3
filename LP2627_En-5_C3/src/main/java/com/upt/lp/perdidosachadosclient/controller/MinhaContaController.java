package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * controla a consulta e a eliminacao da conta do utilizador autenticado
 */
public class MinhaContaController {

    /** campo do nome do utilizador */
    @FXML private Label nome;
    /** campo do email do utilizador */
    @FXML private Label email;
    /** campo do contacto do utilizador */
    @FXML private Label contacto;
    /** campo do perfil do utilizador */
    @FXML private Label perfil;
    /** campo do local de trabalho */
    @FXML private Label localTrabalho;
    /** texto que apresenta as mensagens da operacao */
    @FXML private Label mensagem;
    /** botao que elimina o registo selecionado ou a conta */
    @FXML private Button botaoEliminar;

    /** servico que comunica com a api */
    private final ApiService apiService = new ApiService();

    /**
     * inicializa os componentes e os dados da pagina
     */
    @FXML
    private void initialize() {
        carregarConta();
    }

    /**
     * obtem os dados da conta autenticada
     */
    private void carregarConta() {
        Long id = Sessao.getUtilizadorId();
        if (id == null) {
            mensagem.setText("Não existe uma sessão ativa.");
            return;
        }
        mensagem.setText("A consultar os dados da conta...");
        // a conta so pode ser eliminada depois de os dados serem lidos
        botaoEliminar.setDisable(true);
        Task<UtilizadorDTO> task = new Task<>() {
            /**
             * consulta os dados do utilizador
             *
             * @return dados da conta autenticada
             * @throws Exception quando o pedido falha
             */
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
            botaoEliminar.setDisable(false);
        });
        task.setOnFailed(event -> {
            botaoEliminar.setDisable(false);
            mostrarErro("Não foi possível consultar a conta", task.getException());
        });
        Thread worker = new Thread(task, "consultar-minha-conta");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onEliminarConta() {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Eliminar conta");
        confirmacao.setHeaderText("Confirmar eliminação da tua conta?");
        confirmacao.setContentText("A API elimina a conta e os registos associados. Se existir um objeto num cacifo ocupado, a eliminação pode ser impedida.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Long id = Sessao.getUtilizadorId();
        mensagem.setText("A eliminar a conta...");
        // impede que o pedido seja enviado duas vezes
        botaoEliminar.setDisable(true);
        Task<Void> task = new Task<>() {
            /**
             * envia o pedido de eliminacao da conta
             *
             * @return nulo quando a eliminacao termina
             * @throws Exception quando o pedido falha
             */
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
        task.setOnFailed(event -> {
            botaoEliminar.setDisable(false);
            mostrarErro("Não foi possível eliminar a conta", task.getException());
        });
        Thread worker = new Thread(task, "eliminar-minha-conta");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * obtem um valor textual seguro para apresentacao ou validacao
     *
     * @param valor valor recebido
     * @return texto recebido ou texto vazio
     */
    private String texto(String valor) { return valor == null || valor.isBlank() ? "—" : valor; }

    /**
     * apresenta uma mensagem de erro ao utilizador
     *
     * @param titulo titulo da mensagem ou janela
     * @param erro erro recebido durante a operacao
     */
    private void mostrarErro(String titulo, Throwable erro) {
        mensagem.setText(erro == null ? titulo : Alertas.mensagem(erro));
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(titulo);
        alert.setContentText(erro == null ? "Erro inesperado." : Alertas.mensagem(erro));
        alert.showAndWait();
    }
}

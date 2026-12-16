package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.CriarUtilizadorPedido;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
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
import javafx.util.StringConverter;

/**
 * controla a criacao de utilizadores pela administracao
 */
public class CriarUtilizadorController {

    @FXML private TextField nome;
    @FXML private TextField email;
    @FXML private TextField contacto;
    @FXML private PasswordField password;
    @FXML private ComboBox<String> tipoUtilizador;
    @FXML private Label labelLocal;
    @FXML private ComboBox<LocalResumoDTO> localTrabalho;
    @FXML private Label mensagem;
    @FXML private Button botaoCriar;

    private final ApiService apiService = new ApiService();

    /**
     * inicializa os componentes e os dados da pagina
     */
    @FXML
    private void initialize() {
        tipoUtilizador.getItems().setAll(
                Perfis.nomeApresentado(Perfis.FUNCIONARIO),
                Perfis.nomeApresentado(Perfis.CLIENTE),
                Perfis.nomeApresentado(Perfis.ADMIN));
        tipoUtilizador.setValue(Perfis.nomeApresentado(Perfis.FUNCIONARIO));
        localTrabalho.setConverter(new StringConverter<>() {
            @Override public String toString(LocalResumoDTO local) { return local == null ? "Sem local atribuído" : local.toString(); }
            @Override public LocalResumoDTO fromString(String value) { return null; }
        });
        tipoUtilizador.setOnAction(event -> atualizarCampoLocal());
        atualizarCampoLocal();
        carregarLocais();
    }

    /**
     * atualiza a visibilidade do campo de edificio
     */
    private void atualizarCampoLocal() {
        boolean funcionario = Perfis.FUNCIONARIO.equals(
                Perfis.doNomeApresentado(tipoUtilizador.getValue()));
        labelLocal.setVisible(funcionario);
        labelLocal.setManaged(funcionario);
        localTrabalho.setVisible(funcionario);
        localTrabalho.setManaged(funcionario);
        if (!funcionario) localTrabalho.setValue(null);
    }

    /**
     * obtem a lista de edificios disponiveis
     */
    private void carregarLocais() {
        Task<List<LocalResumoDTO>> task = new Task<>() {
            @Override protected List<LocalResumoDTO> call() throws Exception {
                String json = apiService.get("/api/locais");
                return JsonUtil.MAPPER.readValue(json, new TypeReference<List<LocalResumoDTO>>() {});
            }
        };
        task.setOnSucceeded(event -> localTrabalho.getItems().setAll(task.getValue()));
        task.setOnFailed(event -> mensagem.setText("Não foi possível consultar os edifícios: " + Alertas.mensagem(task.getException())));
        Thread worker = new Thread(task, "listar-locais-criar-utilizador");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onCriar() {
        String nomeValor = valor(nome);
        String emailValor = valor(email);
        String contactoValor = valor(contacto);
        String passwordValor = password.getText() == null ? "" : password.getText();
        String perfil = tipoUtilizador.getValue();

        if (nomeValor.isBlank() || emailValor.isBlank() || contactoValor.isBlank() || passwordValor.isBlank() || perfil == null) {
            mensagem.setText("Preencha todos os campos obrigatórios.");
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

        String tipo = Sessao.tipoParaApi(perfil);
        Long localId = Perfis.FUNCIONARIO.equals(tipo) && localTrabalho.getValue() != null
                ? localTrabalho.getValue().id() : null;
        CriarUtilizadorPedido pedido = new CriarUtilizadorPedido(
                tipo, passwordValor, nomeValor, emailValor, numeroContacto, localId);

        mensagem.setText("A criar conta...");
        // impede que a mesma conta seja enviada duas vezes
        botaoCriar.setDisable(true);
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                apiService.post("/api/utilizadores", JsonUtil.MAPPER.writeValueAsString(pedido));
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Utilizador criado");
            alert.setContentText("A conta foi criada com sucesso.");
            alert.showAndWait();
            fechar();
        });
        task.setOnFailed(event -> {
            botaoCriar.setDisable(false);
            mostrarErro("Não foi possível criar o utilizador", task.getException());
        });
        Thread worker = new Thread(task, "criar-utilizador");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onCancelar() { fechar(); }

    /**
     * obtem um valor textual seguro para apresentacao ou validacao
     */
    private String valor(TextField campo) { return campo.getText() == null ? "" : campo.getText().trim(); }

    /**
     * fecha a janela atual
     */
    private void fechar() {
        ((Stage) nome.getScene().getWindow()).close();
    }

    /**
     * apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String titulo, Throwable erro) {
        mensagem.setText(erro == null ? titulo : Alertas.mensagem(erro));
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(titulo);
        alert.setContentText(erro == null ? "Erro inesperado." : Alertas.mensagem(erro));
        alert.showAndWait();
    }
}

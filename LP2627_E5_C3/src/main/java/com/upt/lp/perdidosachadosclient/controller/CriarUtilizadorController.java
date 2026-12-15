package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.CriarUtilizadorPedido;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
  controla a criação de utilizadores pela administração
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

    private final ApiService apiService = new ApiService();

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
    private void initialize() {
        tipoUtilizador.getItems().setAll("Funcionário", "Cliente", "Administrador");
        tipoUtilizador.setValue("Funcionário");
        localTrabalho.setConverter(new StringConverter<>() {
            @Override public String toString(LocalResumoDTO local) { return local == null ? "Sem local atribuído" : local.toString(); }
            @Override public LocalResumoDTO fromString(String value) { return null; }
        });
        tipoUtilizador.setOnAction(event -> atualizarCampoLocal());
        atualizarCampoLocal();
        carregarLocais();
    }

    /**
      atualiza a visibilidade do campo de edifício
     */
    private void atualizarCampoLocal() {
        boolean funcionario = "Funcionário".equals(tipoUtilizador.getValue());
        labelLocal.setVisible(funcionario);
        labelLocal.setManaged(funcionario);
        localTrabalho.setVisible(funcionario);
        localTrabalho.setManaged(funcionario);
        if (!funcionario) localTrabalho.setValue(null);
    }

    /**
      obtém a lista de edifícios disponíveis
     */
    private void carregarLocais() {
        Task<List<LocalResumoDTO>> task = new Task<>() {
            @Override protected List<LocalResumoDTO> call() throws Exception {
                String json = apiService.get("/api/locais");
                return JsonUtil.MAPPER.readValue(json, new TypeReference<List<LocalResumoDTO>>() {});
            }
        };
        task.setOnSucceeded(event -> localTrabalho.getItems().setAll(task.getValue()));
        task.setOnFailed(event -> mensagem.setText("Não foi possível consultar os edifícios: " + task.getException().getMessage()));
        Thread worker = new Thread(task, "listar-locais-criar-utilizador");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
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

        Long localId = "Funcionário".equals(perfil) && localTrabalho.getValue() != null
                ? localTrabalho.getValue().id() : null;
        CriarUtilizadorPedido pedido = new CriarUtilizadorPedido(
                Sessao.tipoParaApi(perfil), passwordValor, nomeValor, emailValor, numeroContacto, localId);

        mensagem.setText("A criar conta...");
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
        task.setOnFailed(event -> mostrarErro("Não foi possível criar o utilizador", task.getException()));
        new Thread(task, "criar-utilizador").start();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onCancelar() { fechar(); }

    /**
      obtém um valor textual seguro para apresentação ou validação
     */
    private String valor(TextField campo) { return campo.getText() == null ? "" : campo.getText().trim(); }

    /**
      fecha a janela atual
     */
    private void fechar() {
        ((Stage) nome.getScene().getWindow()).close();
    }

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

package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
  controla a atribuição de funcionários a edifícios
 */
public class AtribuirFuncionarioController {

    @FXML private TableView<UtilizadorDTO> tabelaFuncionarios;
    @FXML private TableColumn<UtilizadorDTO, Long> colunaId;
    @FXML private TableColumn<UtilizadorDTO, String> colunaNome;
    @FXML private TableColumn<UtilizadorDTO, String> colunaEmail;
    @FXML private TableColumn<UtilizadorDTO, Integer> colunaContacto;
    @FXML private TableColumn<UtilizadorDTO, String> colunaLocalAtual;
    @FXML private ComboBox<LocalResumoDTO> novoLocal;
    @FXML private Label informacao;
    @FXML private Label mensagem;

    private final ApiService apiService = new ApiService();
    private UtilizadorDTO funcionarioSelecionado;

    /**
      executa a operação indicada pelo método
     */
    private record Dados(List<UtilizadorDTO> funcionarios, List<LocalResumoDTO> locais) { }

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
    private void initialize() {
        colunaId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colunaNome.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().nomeUtilizador()));
        colunaEmail.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().email()));
        colunaContacto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().contacto()));
        colunaLocalAtual.setCellValueFactory(c -> new SimpleObjectProperty<>(
                c.getValue().nomeLocalTrabalho() == null ? "—" : c.getValue().nomeLocalTrabalho()));
        novoLocal.setConverter(new StringConverter<>() {
            @Override public String toString(LocalResumoDTO local) { return local == null ? "Selecionar edifício" : local.toString(); }
            @Override public LocalResumoDTO fromString(String value) { return null; }
        });
        tabelaFuncionarios.getSelectionModel().selectedItemProperty().addListener(
                (obs, antigo, atual) -> selecionarFuncionario(atual));
        carregarDados();
    }

    /**
      obtém os dados necessários através da api
     */
    private void carregarDados() {
        mensagem.setText("A consultar funcionários e edifícios...");
        Task<Dados> task = new Task<>() {
            @Override protected Dados call() throws Exception {
                String jsonFuncionarios = apiService.get("/api/utilizadores/tipo/Funcionario");
                String jsonLocais = apiService.get("/api/locais");
                List<UtilizadorDTO> funcionarios = JsonUtil.MAPPER.readValue(
                        jsonFuncionarios, new TypeReference<List<UtilizadorDTO>>() {});
                List<LocalResumoDTO> locais = JsonUtil.MAPPER.readValue(
                        jsonLocais, new TypeReference<List<LocalResumoDTO>>() {});
                return new Dados(funcionarios, locais);
            }
        };
        task.setOnSucceeded(event -> {
            tabelaFuncionarios.getItems().setAll(task.getValue().funcionarios());
            novoLocal.getItems().setAll(task.getValue().locais());
            mensagem.setText("Funcionários: " + task.getValue().funcionarios().size()
                    + " | Edifícios: " + task.getValue().locais().size());
            if (!tabelaFuncionarios.getItems().isEmpty()) {
                tabelaFuncionarios.getSelectionModel().selectFirst();
            }
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível carregar os dados", task.getException()));
        Thread worker = new Thread(task, "carregar-funcionarios-locais");
        worker.setDaemon(true);
        worker.start();
    }

    /**
      apresenta os dados do funcionário selecionado
     */
    private void selecionarFuncionario(UtilizadorDTO funcionario) {
        funcionarioSelecionado = funcionario;
        if (funcionario == null) {
            informacao.setText("Selecione um funcionário.");
            novoLocal.setValue(null);
            return;
        }
        String localAtual = funcionario.nomeLocalTrabalho() == null ? "Sem local atribuído" : funcionario.nomeLocalTrabalho();
        informacao.setText("Local atual: " + localAtual + ". A atribuição é ao edifício (Local), não ao armazém ou à prateleira.");
        novoLocal.setValue(novoLocal.getItems().stream()
                .filter(local -> local.id().equals(funcionario.localTrabalhoId()))
                .findFirst().orElse(null));
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onGuardarAtribuicao() {
        if (funcionarioSelecionado == null) {
            mensagem.setText("Selecione um funcionário.");
            return;
        }
        LocalResumoDTO local = novoLocal.getValue();
        if (local == null) {
            mensagem.setText("Selecione um edifício. Para remover a atribuição use o botão Remover local.");
            return;
        }
        enviarPATCH("/api/utilizadores/" + funcionarioSelecionado.id()
                + "/local-trabalho?localTrabalhoId=" + local.id(), "Atribuição atualizada.");
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onRemoverLocal() {
        if (funcionarioSelecionado == null) {
            mensagem.setText("Selecione um funcionário.");
            return;
        }
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setHeaderText("Remover local de trabalho?");
        confirmacao.setContentText(funcionarioSelecionado.nomeUtilizador());
        if (confirmacao.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL)
                != javafx.scene.control.ButtonType.OK) return;
        enviarPATCH("/api/utilizadores/" + funcionarioSelecionado.id() + "/local-trabalho",
                "Local de trabalho removido.");
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onCancelar() {
        ((Stage) tabelaFuncionarios.getScene().getWindow()).close();
    }

    /**
      envia a alteração de atribuição de edifício para a api
     */
    private void enviarPATCH(String caminho, String sucesso) {
        mensagem.setText("A atualizar local de trabalho...");
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                apiService.patch(caminho, null);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            mensagem.setText(sucesso);
            carregarDados();
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível atualizar o local de trabalho", task.getException()));
        Thread worker = new Thread(task, "atribuir-funcionario-local");
        worker.setDaemon(true);
        worker.start();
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

package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Perfis;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * controla a atribuicao de funcionarios a edificios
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
    @FXML private Button botaoGuardar;
    @FXML private Button botaoRemover;

    private final ApiService apiService = new ApiService();

    /** indica se existe um pedido a api em curso */
    private boolean ocupado;
    private UtilizadorDTO funcionarioSelecionado;

    /**
     * dados lidos da api numa unica task
     */
    private record Dados(List<UtilizadorDTO> funcionarios, List<LocalResumoDTO> locais) { }

    /**
     * inicializa os componentes e os dados da pagina
     */
    @FXML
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
     * obtem os dados necessarios atraves da api
     */
    private void carregarDados() {
        mensagem.setText("A consultar funcionários e edifícios...");
        definirOcupado(true);
        Task<Dados> task = new Task<>() {
            @Override protected Dados call() throws Exception {
                String jsonFuncionarios = apiService.get("/api/utilizadores/tipo/" + Perfis.FUNCIONARIO);
                String jsonLocais = apiService.get("/api/locais");
                List<UtilizadorDTO> funcionarios = JsonUtil.MAPPER.readValue(
                        jsonFuncionarios, new TypeReference<List<UtilizadorDTO>>() {});
                List<LocalResumoDTO> locais = JsonUtil.MAPPER.readValue(
                        jsonLocais, new TypeReference<List<LocalResumoDTO>>() {});
                return new Dados(funcionarios, locais);
            }
        };
        task.setOnSucceeded(event -> {
            definirOcupado(false);
            tabelaFuncionarios.getItems().setAll(task.getValue().funcionarios());
            novoLocal.getItems().setAll(task.getValue().locais());
            mensagem.setText("Funcionários: " + task.getValue().funcionarios().size()
                    + " | Edifícios: " + task.getValue().locais().size());
            if (!tabelaFuncionarios.getItems().isEmpty()) {
                tabelaFuncionarios.getSelectionModel().selectFirst();
            }
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("Não foi possível carregar os dados", task.getException());
        });
        Thread worker = new Thread(task, "carregar-funcionarios-locais");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * apresenta os dados do funcionario selecionado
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

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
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

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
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

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onCancelar() {
        ((Stage) tabelaFuncionarios.getScene().getWindow()).close();
    }

    /**
     * envia a alteracao de atribuicao de edificio para a api
     */
    private void enviarPATCH(String caminho, String sucesso) {
        // nao inicia um segundo pedido enquanto outro decorre
        if (ocupado) return;
        mensagem.setText("A atualizar local de trabalho...");
        definirOcupado(true);
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                apiService.patch(caminho, null);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            // a tabela e atualizada com um novo pedido
            carregarDados();
            mensagem.setText(sucesso);
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("Não foi possível atualizar o local de trabalho", task.getException());
        });
        Thread worker = new Thread(task, "atribuir-funcionario-local");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * ativa ou desativa os botoes que fazem pedidos a api
     *
     * @param valor verdadeiro no inicio do pedido e falso no fim
     */
    private void definirOcupado(boolean valor) {
        ocupado = valor;
        botaoGuardar.setDisable(valor);
        botaoRemover.setDisable(valor);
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

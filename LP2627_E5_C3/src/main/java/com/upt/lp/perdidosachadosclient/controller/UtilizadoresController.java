package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Window;

/**
  controla a consulta a filtragem e a gestão de utilizadores
 */
public class UtilizadoresController {

    @FXML private TableView<UtilizadorDTO> tabelaUtilizadores;
    @FXML private TableColumn<UtilizadorDTO, Long> colunaId;
    @FXML private TableColumn<UtilizadorDTO, String> colunaNome;
    @FXML private TableColumn<UtilizadorDTO, String> colunaEmail;
    @FXML private TableColumn<UtilizadorDTO, String> colunaTipo;
    @FXML private TableColumn<UtilizadorDTO, Integer> colunaContacto;
    @FXML private TableColumn<UtilizadorDTO, String> colunaLocal;
    @FXML private ComboBox<String> filtroPerfil;
    @FXML private Label mensagem;

    private final ApiService apiService = new ApiService();
    private List<UtilizadorDTO> utilizadores = new ArrayList<>();

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
    private void initialize() {
        colunaId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colunaNome.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().nomeUtilizador()));
        colunaEmail.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().email()));
        colunaTipo.setCellValueFactory(c -> new SimpleObjectProperty<>(Sessao.normalizarPerfil(c.getValue().tipoUtilizador())));
        colunaContacto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().contacto()));
        colunaLocal.setCellValueFactory(c -> new SimpleObjectProperty<>(
                c.getValue().nomeLocalTrabalho() == null ? "—" : c.getValue().nomeLocalTrabalho()));
        filtroPerfil.getItems().setAll("Todos", "Administrador", "Funcionário", "Cliente");
        filtroPerfil.setValue("Todos");
        filtroPerfil.setOnAction(event -> aplicarFiltro());
        carregarUtilizadores();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onAtualizar() {
        carregarUtilizadores();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onCriarUtilizador() {
        abrirJanela("/views/admin/criar-utilizador.fxml", "Criar utilizador");
        carregarUtilizadores();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onAtribuirLocal() {
        abrirJanela("/views/admin/atribuir-funcionario.fxml", "Atribuir funcionário a um edifício");
        carregarUtilizadores();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onEliminarUtilizador() {
        UtilizadorDTO selecionado = tabelaUtilizadores.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mensagem.setText("Selecione um utilizador na tabela.");
            return;
        }
        if ("Administrador".equals(Sessao.normalizarPerfil(selecionado.tipoUtilizador()))) {
            mensagem.setText("A API não permite eliminar contas de administrador.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Eliminar utilizador");
        confirmacao.setHeaderText("Confirmar eliminação da conta");
        confirmacao.setContentText("Esta operação elimina a conta e os registos associados, de acordo com as regras da API.\n\n"
                + selecionado.id() + " — " + selecionado.nomeUtilizador()
                + "\nSe existir um objeto num cacifo ocupado, a API pode impedir a eliminação.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        executarEliminacao(selecionado);
    }

    /**
      executa a operação indicada pelo método
     */
    private void executarEliminacao(UtilizadorDTO selecionado) {
        mensagem.setText("A eliminar utilizador...");
        Task<Void> task = new Task<>() {
            @Override
    /**
      executa a operação de comunicação com a api
     */
            protected Void call() throws Exception {
                apiService.delete("/api/utilizadores/" + selecionado.id());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            mensagem.setText("Utilizador eliminado com sucesso.");
            carregarUtilizadores();
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível eliminar o utilizador", task.getException()));
        Thread worker = new Thread(task, "eliminar-utilizador");
        worker.setDaemon(true);
        worker.start();
    }

    /**
      obtém a lista de utilizadores através da api
     */
    private void carregarUtilizadores() {
        mensagem.setText("A consultar utilizadores...");
        Task<List<UtilizadorDTO>> task = new Task<>() {
            @Override
    /**
      executa a operação de comunicação com a api
     */
            protected List<UtilizadorDTO> call() throws Exception {
                String json = apiService.get("/api/utilizadores");
                return JsonUtil.MAPPER.readValue(json, new TypeReference<List<UtilizadorDTO>>() {});
            }
        };
        task.setOnSucceeded(event -> {
            utilizadores = task.getValue();
            aplicarFiltro();
            mensagem.setText(utilizadores.isEmpty() ? "Não existem utilizadores registados." : "Total: " + utilizadores.size());
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível consultar os utilizadores", task.getException()));
        Thread worker = new Thread(task, "listar-utilizadores");
        worker.setDaemon(true);
        worker.start();
    }

    /**
      aplica o filtro selecionado à lista apresentada
     */
    private void aplicarFiltro() {
        if (filtroPerfil == null || tabelaUtilizadores == null) return;
        String filtro = filtroPerfil.getValue();
        if (filtro == null || filtro.equals("Todos")) {
            tabelaUtilizadores.getItems().setAll(utilizadores);
        } else {
            tabelaUtilizadores.getItems().setAll(utilizadores.stream()
                    .filter(u -> filtro.equals(Sessao.normalizarPerfil(u.tipoUtilizador())))
                    .toList());
        }
    }

    /**
      abre a janela indicada
     */
    private void abrirJanela(String caminho, String titulo) {
        try {
            Window owner = tabelaUtilizadores.getScene().getWindow();
            Navegacao.abrirDialogo(owner, caminho, titulo);
        } catch (IOException e) {
            mostrarErro("Não foi possível abrir a janela", e);
        }
    }

    /**
      apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String cabecalho, Throwable erro) {
        mensagem.setText(cabecalho + ".");
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(cabecalho);
        alert.setContentText(erro == null ? "Erro inesperado." : erro.getMessage());
        alert.showAndWait();
    }
}

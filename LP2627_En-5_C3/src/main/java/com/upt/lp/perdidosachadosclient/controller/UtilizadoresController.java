package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Window;

/**
 * controla a consulta a filtragem e a gestao de utilizadores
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
    @FXML private Button botaoAtualizar;
    @FXML private Button botaoCriarUtilizador;
    @FXML private Button botaoAtribuirLocal;
    @FXML private Button botaoEliminar;

    private final ApiService apiService = new ApiService();

    /** indica se existe um pedido a api em curso */
    private boolean ocupado;
    private List<UtilizadorDTO> utilizadores = new ArrayList<>();

    /**
     * inicializa os componentes e os dados da pagina
     */
    @FXML
    private void initialize() {
        colunaId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colunaNome.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().nomeUtilizador()));
        colunaEmail.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().email()));
        colunaTipo.setCellValueFactory(c -> new SimpleObjectProperty<>(Sessao.normalizarPerfil(c.getValue().tipoUtilizador())));
        colunaContacto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().contacto()));
        colunaLocal.setCellValueFactory(c -> new SimpleObjectProperty<>(
                c.getValue().nomeLocalTrabalho() == null ? "—" : c.getValue().nomeLocalTrabalho()));
        filtroPerfil.getItems().setAll("Todos",
                Perfis.nomeApresentado(Perfis.ADMIN),
                Perfis.nomeApresentado(Perfis.FUNCIONARIO),
                Perfis.nomeApresentado(Perfis.CLIENTE));
        filtroPerfil.setValue("Todos");
        filtroPerfil.setOnAction(event -> aplicarFiltro());
        carregarUtilizadores();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onAtualizar() {
        carregarUtilizadores();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onCriarUtilizador() {
        abrirJanela("/views/admin/criar-utilizador.fxml", "Criar utilizador");
        carregarUtilizadores();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onAtribuirLocal() {
        abrirJanela("/views/admin/atribuir-funcionario.fxml", "Atribuir funcionário a um edifício");
        carregarUtilizadores();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onEliminarUtilizador() {
        UtilizadorDTO selecionado = tabelaUtilizadores.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mensagem.setText("Selecione um utilizador na tabela.");
            return;
        }
        if (Perfis.ADMIN.equals(Perfis.normalizar(selecionado.tipoUtilizador()))) {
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
     * pede a api para eliminar o utilizador escolhido
     */
    private void executarEliminacao(UtilizadorDTO selecionado) {
        // nao inicia um segundo pedido enquanto outro decorre
        if (ocupado) return;
        mensagem.setText("A eliminar utilizador...");
        definirOcupado(true);
        Task<Void> task = new Task<>() {
            /**
             * executa a operacao de comunicacao com a api
             */
            @Override
            protected Void call() throws Exception {
                apiService.delete("/api/utilizadores/" + selecionado.id());
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            // a tabela e atualizada com um novo pedido
            definirOcupado(false);
            carregarUtilizadores();
            mensagem.setText("Utilizador eliminado com sucesso.");
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("Não foi possível eliminar o utilizador", task.getException());
        });
        Thread worker = new Thread(task, "eliminar-utilizador");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * obtem a lista de utilizadores atraves da api
     */
    private void carregarUtilizadores() {
        // nao inicia um segundo pedido enquanto outro decorre
        if (ocupado) return;
        mensagem.setText("A consultar utilizadores...");
        definirOcupado(true);
        Task<List<UtilizadorDTO>> task = new Task<>() {
            /**
             * executa a operacao de comunicacao com a api
             */
            @Override
            protected List<UtilizadorDTO> call() throws Exception {
                String json = apiService.get("/api/utilizadores");
                return JsonUtil.MAPPER.readValue(json, new TypeReference<List<UtilizadorDTO>>() {});
            }
        };
        task.setOnSucceeded(event -> {
            definirOcupado(false);
            utilizadores = task.getValue();
            aplicarFiltro();
            mensagem.setText(utilizadores.isEmpty() ? "Não existem utilizadores registados." : "Total: " + utilizadores.size());
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("Não foi possível consultar os utilizadores", task.getException());
        });
        Thread worker = new Thread(task, "listar-utilizadores");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * ativa ou desativa os botoes durante um pedido a api
     *
     * @param valor verdadeiro no inicio do pedido e falso no fim
     */
    private void definirOcupado(boolean valor) {
        ocupado = valor;
        botaoAtualizar.setDisable(valor);
        botaoCriarUtilizador.setDisable(valor);
        botaoAtribuirLocal.setDisable(valor);
        botaoEliminar.setDisable(valor);
    }

    /**
     * aplica o filtro selecionado a lista apresentada
     */
    private void aplicarFiltro() {
        if (filtroPerfil == null || tabelaUtilizadores == null) return;
        String filtro = filtroPerfil.getValue();
        if (filtro == null || filtro.equals("Todos")) {
            tabelaUtilizadores.getItems().setAll(utilizadores);
        } else {
            String tipo = Perfis.doNomeApresentado(filtro);
            tabelaUtilizadores.getItems().setAll(utilizadores.stream()
                    .filter(u -> tipo != null && tipo.equals(Perfis.normalizar(u.tipoUtilizador())))
                    .toList());
        }
    }

    /**
     * abre a janela indicada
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
     * apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String cabecalho, Throwable erro) {
        mensagem.setText(cabecalho + ".");
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(cabecalho);
        alert.setContentText(erro == null ? "Erro inesperado." : Alertas.mensagem(erro));
        alert.showAndWait();
    }
}

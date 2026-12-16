package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.service.ReclamacaoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.CelulaEstado;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * controller da area do cliente
 * mostra os objetos do cliente e os acessos rapidos
 * mostra tambem o numero de reclamacoes do cliente
 */
public class DashboardClienteController {

    /** caminho desta pagina usado para voltar depois do formulario */
    private static final String PAGINA = "/views/common/dashboard-cliente.fxml";

    /** numero de objetos do cliente */
    @FXML private Label valorObjetos;

    /** numero de reclamacoes do cliente */
    @FXML private Label valorReclamacoes;

    /** tabela dos objetos do cliente */
    @FXML private TableView<ObjetoDTO> tabela;

    /** coluna do id */
    @FXML private TableColumn<ObjetoDTO, Long> colunaId;

    /** coluna da marca */
    @FXML private TableColumn<ObjetoDTO, String> colunaMarca;

    /** coluna do tipo */
    @FXML private TableColumn<ObjetoDTO, String> colunaTipo;

    /** coluna da cor */
    @FXML private TableColumn<ObjetoDTO, String> colunaCor;

    /** coluna do estado */
    @FXML private TableColumn<ObjetoDTO, String> colunaEstado;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /**
     * chamado pelo javafx depois de carregar o fxml
     * configura a tabela e pede os objetos do cliente numa task
     */
    @FXML
    private void initialize() {

        // cada coluna mostra um campo do objeto
        colunaId.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        colunaMarca.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().marca()));
        colunaTipo.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().tipo()));
        colunaCor.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().cor()));
        colunaEstado.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().estado()));

        // o estado aparece numa etiqueta colorida
        colunaEstado.setCellFactory(coluna -> new CelulaEstado());

        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("A carregar objetos..."));

        Long clienteId = Sessao.getUtilizadorId();

        TarefaApi.executar("dashboard-reclamacoes",
                () -> new ReclamacaoService().listarDoCliente(clienteId),
                reclamacoes -> valorReclamacoes.setText(String.valueOf(reclamacoes.size())),
                erro -> valorReclamacoes.setText("--"));

        // relacao um para muitos entre utilizador e objetos
        TarefaApi.executar("dashboard-cliente",
                () -> objetoService.listarDoUtilizador(clienteId),
                objetos -> {
                    valorObjetos.setText(String.valueOf(objetos.size()));
                    tabela.getItems().setAll(objetos);
                    tabela.setPlaceholder(new Label("Ainda não registou objetos."));
                },
                erro -> {
                    valorObjetos.setText("--");
                    tabela.setPlaceholder(new Label("Não foi possível consultar os seus objetos."));
                    Alertas.erro("Não foi possível consultar os seus objetos", erro);
                });
    }

    /**
     * abre o formulario para registar um objeto perdido
     */
    @FXML
    private void onRegistar() {
        try {
            ObjetoFormController form = Navegacao.carregarConteudo(
                    "/views/objetos/objeto-form.fxml");
            form.prepararRegistoPerdido(PAGINA);
        } catch (Exception e) {
            Alertas.erro("Não foi possível abrir o formulário", e);
        }
    }

    /**
     * abre a pagina do menu indicada no botao
     *
     * @param event evento do botao carregado
     */
    @FXML
    private void onAbrir(ActionEvent event) {

        // o nome da pagina esta guardado no userdata do botao
        String pagina = (String) ((Node) event.getSource()).getUserData();
        Navegacao.abrirPaginaMenu(pagina);
    }
}

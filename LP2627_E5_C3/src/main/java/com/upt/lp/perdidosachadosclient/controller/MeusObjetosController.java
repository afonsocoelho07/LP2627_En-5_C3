package com.upt.lp.perdidosachadosclient.controller;

import java.util.Objects;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.CelulaEstado;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * controller da pagina os meus objetos do cliente
 * mostra os objetos do cliente autenticado
 * relacao um para muitos entre utilizador e objetos
 */
public class MeusObjetosController {

    /** caminho desta pagina usado para voltar depois do formulario */
    private static final String PAGINA = "/views/objetos/meus-objetos.fxml";

    /** botao editar objeto perdido */
    @FXML private Button botaoEditar;

    /** texto com o resultado da consulta */
    @FXML private Label mensagem;

    /** tabela de objetos */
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
     * configura a tabela e carrega os objetos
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

        // o estado aparece numa etiqueta colorida como nas imagens
        colunaEstado.setCellFactory(coluna -> new CelulaEstado());

        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("A carregar objetos..."));

        // editar so fica ativo com uma linha selecionada
        botaoEditar.disableProperty().bind(
                tabela.getSelectionModel().selectedItemProperty().isNull());

        onAtualizar();
    }

    /**
     * pede a api os objetos do cliente numa task
     * e chamado ao abrir a pagina e ao voltar do formulario
     */
    private void onAtualizar() {

        // id do cliente autenticado
        Long utilizadorId = Sessao.getUtilizadorId();

        mensagem.setText("A consultar a API...");

        TarefaApi.executar("os-meus-objetos",
                () -> objetoService.listarDoUtilizador(utilizadorId),
                objetos -> {
                    tabela.getItems().setAll(objetos);
                    tabela.setPlaceholder(new Label("Ainda não registou objetos."));
                    mensagem.setText("Os meus objetos: " + objetos.size());
                },
                erro -> {
                    mensagem.setText("Erro ao consultar os seus objetos.");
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
     * abre o formulario para editar o objeto selecionado
     */
    @FXML
    private void onEditar() {

        ObjetoDTO selecionado = tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            return;
        }

        // o cliente so edita objetos registados por ele
        // a lista ja vem filtrada pela api e esta verificacao confirma
        if (!Objects.equals(selecionado.utilizadorId(),
                Sessao.getUtilizadorId())) {
            Alertas.erro("Operação não permitida",
                    "Só pode editar objetos registados por si.");
            return;
        }

        try {
            ObjetoFormController form = Navegacao.carregarConteudo(
                    "/views/objetos/objeto-form.fxml");
            form.prepararEdicao(selecionado, "Editar objeto perdido",
                    "Altere os dados do objeto perdido selecionado.", PAGINA);
        } catch (Exception e) {
            Alertas.erro("Não foi possível abrir o formulário", e);
        }
    }
}

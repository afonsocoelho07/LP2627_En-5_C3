package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;
import java.util.concurrent.Callable;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.CelulaEstado;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * controller da pagina gestao de objetos do funcionario
 * consulta pesquisa e abre as outras operacoes sobre objetos
 */
public class GestaoObjetosController {

    /** lista com o criterio de pesquisa */
    @FXML private ComboBox<String> criterio;

    /** campo com o valor a pesquisar */
    @FXML private TextField valor;

    /** botao pesquisar */
    @FXML private Button botaoPesquisar;

    /** botao mostrar todos */
    @FXML private Button botaoMostrarTodos;

    /** botao verificar expiracoes */
    @FXML private Button botaoExpiracoes;

    /** botao editar */
    @FXML private Button botaoEditar;

    /** botao doar ou eliminar */
    @FXML private Button botaoDestino;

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

    /** coluna do utilizador */
    @FXML private TableColumn<ObjetoDTO, Long> colunaUtilizador;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /**
     * chamado pelo javafx depois de carregar o fxml
     * configura a tabela a pesquisa e os botoes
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
        colunaUtilizador.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(c.getValue().utilizadorId()));

        // as colunas ocupam a largura da tabela
        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("A carregar objetos..."));

        // criterios que correspondem aos pedidos de pesquisa da api
        criterio.getItems().addAll(
                "Marca", "Tipo", "Cor", "Estado", "Palavra-chave");
        criterio.setValue("Marca");
        valor.setPromptText("Introduzir marca");

        // muda a sugestao do campo quando muda o criterio
        criterio.valueProperty().addListener((obs, antigo, novo) ->
                valor.setPromptText("Introduzir " + novo.toLowerCase()));

        // editar so fica ativo com uma linha selecionada
        var semSelecao = tabela.getSelectionModel()
                .selectedItemProperty().isNull();
        botaoEditar.disableProperty().bind(semSelecao);

        // doar ou eliminar so fica ativo nos estados aceites pela api
        botaoDestino.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !OperacoesObjetosController.permiteDestinoFinal(
                        tabela.getSelectionModel().getSelectedItem()),
                tabela.getSelectionModel().selectedItemProperty()));

        // carrega todos os objetos ao abrir
        onMostrarTodos();
    }

    /**
     * chamado ao carregar em mostrar todos
     */
    @FXML
    private void onMostrarTodos() {
        valor.clear();
        carregar(objetoService::listarTodos);
    }

    /**
     * chamado ao carregar em pesquisar
     * valida o valor e pesquisa pelo criterio escolhido
     */
    @FXML
    private void onPesquisar() {

        String texto = valor.getText().strip();

        // sem valor nao faz pedido
        if (texto.isEmpty()) {
            mensagem.setText("Introduza um valor para pesquisar.");
            valor.requestFocus();
            return;
        }

        String escolhido = criterio.getValue();

        carregar(() -> objetoService.pesquisar(escolhido, texto));
    }

    /**
     * executa o pedido numa task e mostra o resultado na tabela
     *
     * @param pedido pedido que devolve a lista de objetos
     */
    private void carregar(Callable<List<ObjetoDTO>> pedido) {

        // desativa os botoes enquanto espera
        botaoPesquisar.setDisable(true);
        botaoMostrarTodos.setDisable(true);
        mensagem.setText("A consultar a API...");

        TarefaApi.executar("consultar-objetos", pedido,
                objetos -> {
                    // mostra os objetos recebidos
                    tabela.getItems().setAll(objetos);
                    tabela.setPlaceholder(new Label("Sem objetos para mostrar."));
                    mensagem.setText("Objetos encontrados: " + objetos.size());
                    botaoPesquisar.setDisable(false);
                    botaoMostrarTodos.setDisable(false);
                },
                erro -> {
                    mensagem.setText("Erro ao consultar objetos.");
                    botaoPesquisar.setDisable(false);
                    botaoMostrarTodos.setDisable(false);
                    Alertas.erro("Não foi possível consultar os objetos", erro);
                });
    }

    /**
     * abre o formulario para registar um objeto encontrado
     */
    @FXML
    private void onRegistarEncontrado() {
        try {
            ObjetoFormController form = Navegacao.carregarConteudo(
                    "/views/objetos/objeto-form.fxml");
            form.prepararRegistoEncontrado(
                    "/views/objetos/gestao-objetos.fxml");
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

        try {
            ObjetoFormController form = Navegacao.carregarConteudo(
                    "/views/objetos/objeto-form.fxml");
            form.prepararEdicao(selecionado, "Editar objeto",
                    "Atualize os dados descritivos do objeto selecionado.",
                    "/views/objetos/gestao-objetos.fxml");
        } catch (Exception e) {
            Alertas.erro("Não foi possível abrir o formulário", e);
        }
    }

    /**
     * abre a pagina associar objetos
     */
    @FXML
    private void onAssociar() {
        try {
            AssociarObjetosController pagina = Navegacao.carregarConteudo(
                    "/views/objetos/associar-objetos.fxml");

            // passa o objeto selecionado se existir
            pagina.preSelecionar(
                    tabela.getSelectionModel().getSelectedItem());
        } catch (Exception e) {
            Alertas.erro("Não foi possível abrir a associação", e);
        }
    }

    /**
     * abre a pagina de operacoes
     * usada pelos botoes desassociar arquivar e doar eliminar
     */
    @FXML
    private void onOperacoes() {
        try {
            OperacoesObjetosController pagina = Navegacao.carregarConteudo(
                    "/views/objetos/operacoes-objetos.fxml");

            // passa o objeto selecionado se existir
            pagina.definirObjetoSelecionado(
                    tabela.getSelectionModel().getSelectedItem());
        } catch (Exception e) {
            Alertas.erro("Não foi possível abrir as operações", e);
        }
    }

    /**
     * chamado ao carregar em verificar expiracoes
     * pede confirmacao porque a operacao e global
     */
    @FXML
    private void onVerificarExpiracoes() {

        boolean confirmado = Alertas.confirmar(
                "Verificar expirações?",
                "Operação global: os objetos Em Armazém há mais de 30 dias "
                + "passam a Expirado (No Armazém) e libertam a prateleira.");

        if (!confirmado) {
            return;
        }

        // evita pedidos repetidos enquanto espera
        botaoExpiracoes.setDisable(true);

        TarefaApi.executar("verificar-expiracoes",
                objetoService::verificarExpiracoes,
                total -> {
                    botaoExpiracoes.setDisable(false);

                    // mostra o numero devolvido pela api e atualiza a tabela
                    Alertas.info("Verificação concluída",
                            "Objetos expirados: " + total);
                    onMostrarTodos();
                },
                erro -> {
                    botaoExpiracoes.setDisable(false);
                    Alertas.erro(
                            "Não foi possível verificar as expirações", erro);
                });
    }
}

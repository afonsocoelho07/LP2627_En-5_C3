package com.upt.lp.perdidosachadosclient.controller;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.CelulaEstado;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.RecebeObjetoReclamado;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * controller da pagina objetos disponiveis do cliente
 * mostra os objetos em armazem ou a aguardar armazem
 * mostra tambem o nome do local de recolha
 */
public class ObjetosDisponiveisController {

    /** lista com o criterio de pesquisa */
    @FXML private ComboBox<String> criterio;

    /** campo com o valor a pesquisar */
    @FXML private TextField valor;

    /** botao pesquisar */
    @FXML private Button botaoPesquisar;

    /** botao mostrar todos */
    @FXML private Button botaoMostrarTodos;

    /** botao reclamar objeto */
    @FXML private Button botaoReclamar;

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

    /** coluna do local de recolha */
    @FXML private TableColumn<ObjetoDTO, String> colunaLocal;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /**
     * pagina de nova reclamacao do diogo cardoso
     * se o diogo usar outro nome basta alterar este caminho
     */
    private static final String PAGINA_RECLAMACAO =
            "/views/reclamacoes/nova-reclamacao.fxml";

    /** id do local e nome do edificio relacao um para muitos */
    private Map<Long, String> nomesLocais = new HashMap<>();

    /**
     * resultado lido da api numa unica task
     *
     * @param locais mapa com o id e o nome de cada edificio
     * @param objetos objetos a mostrar
     */
    private record Resultado(Map<Long, String> locais, List<ObjetoDTO> objetos) {
    }

    /**
     * chamado pelo javafx depois de carregar o fxml
     * configura a tabela a pesquisa e carrega os objetos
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

        // a coluna local mostra o nome do edificio
        colunaLocal.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(nomeLocal(c.getValue())));

        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("A carregar objetos..."));

        // o estado nao e criterio porque a lista so tem objetos disponiveis
        criterio.getItems().addAll("Marca", "Tipo", "Cor", "Palavra-chave");
        criterio.setValue("Marca");
        valor.setPromptText("Introduzir marca");
        criterio.valueProperty().addListener((obs, antigo, novo) ->
                valor.setPromptText("Introduzir " + novo.toLowerCase()));

        // reclamar so fica ativo com uma linha selecionada
        botaoReclamar.disableProperty().bind(
                tabela.getSelectionModel().selectedItemProperty().isNull());

        onMostrarTodos();
    }

    /**
     * mostra todos os objetos disponiveis
     */
    @FXML
    private void onMostrarTodos() {

        valor.clear();
        iniciarPedido();

        TarefaApi.executar("objetos-disponiveis",
                () -> new Resultado(lerLocais(),
                        objetoService.listarDisponiveis()),
                this::mostrar,
                this::mostrarErro);
    }

    /**
     * pesquisa apenas dentro dos objetos disponiveis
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
        iniciarPedido();

        TarefaApi.executar("pesquisar-disponiveis",
                () -> {
                    // a pesquisa da api devolve objetos em qualquer estado
                    // por isso guarda os ids dos objetos disponiveis
                    Set<Long> disponiveis = objetoService.listarDisponiveis()
                            .stream().map(ObjetoDTO::id)
                            .collect(Collectors.toSet());

                    // mantem so os resultados que estao disponiveis
                    List<ObjetoDTO> encontrados = objetoService
                            .pesquisar(escolhido, texto).stream()
                            .filter(o -> disponiveis.contains(o.id()))
                            .toList();

                    return new Resultado(lerLocais(), encontrados);
                },
                this::mostrar,
                this::mostrarErro);
    }

    /**
     * chamado ao carregar em reclamar objeto
     * prepara apenas a integracao com as reclamacoes do diogo cardoso
     * abre a pagina de nova reclamacao e entrega o objeto selecionado
     */
    @FXML
    private void onReclamar() {

        ObjetoDTO selecionado = tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            return;
        }

        URL ficheiro = getClass().getResource(PAGINA_RECLAMACAO);

        // enquanto a pagina das reclamacoes nao existir mostra um aviso
        if (ficheiro == null) {
            Alertas.info("Reclamações ainda não disponíveis",
                    "A criação de reclamações é feita na funcionalidade de "
                    + "reclamações, ainda não integrada. Objeto selecionado: "
                    + selecionado.descricao());
            return;
        }

        try {
            // carrega a pagina sem a mostrar para verificar o controller
            FXMLLoader loader = new FXMLLoader(ficheiro);
            Parent pagina = loader.load();
            Object controller = loader.getController();

            // o controller tem de implementar a interface para receber o objeto
            if (!(controller instanceof RecebeObjetoReclamado receptor)) {
                Alertas.info("Reclamações ainda não disponíveis",
                        "A página de reclamações ainda não está preparada para "
                        + "receber o objeto selecionado. O controlador deve "
                        + "implementar RecebeObjetoReclamado. Objeto selecionado: "
                        + selecionado.descricao());
                return;
            }

            // entrega o objeto e mostra a pagina na area central
            receptor.definirObjetoReclamado(selecionado);
            Navegacao.mostrarConteudo(pagina);

        } catch (Exception e) {
            Alertas.erro("Não foi possível abrir a página de reclamações", e);
        }
    }

    /**
     * le os nomes dos edificios
     * se falhar a tabela mostra apenas o id do local
     *
     * @return mapa com o id e o nome de cada edificio
     */
    private Map<Long, String> lerLocais() {
        try {
            return objetoService.obterNomesLocais();
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    /**
     * devolve o nome do local de recolha de um objeto
     *
     * @param objeto objeto da tabela
     * @return nome do edificio ou id do local
     */
    private String nomeLocal(ObjetoDTO objeto) {

        if (objeto.localRecolhaId() == null) {
            return "—";
        }

        return nomesLocais.getOrDefault(objeto.localRecolhaId(),
                "Local " + objeto.localRecolhaId());
    }

    /**
     * prepara a pagina antes de um pedido
     */
    private void iniciarPedido() {
        botaoPesquisar.setDisable(true);
        botaoMostrarTodos.setDisable(true);
        mensagem.setText("A consultar a API...");
    }

    /**
     * mostra o resultado na tabela
     *
     * @param resultado locais e objetos recebidos
     */
    private void mostrar(Resultado resultado) {
        nomesLocais = resultado.locais();
        tabela.getItems().setAll(resultado.objetos());
        tabela.setPlaceholder(new Label("Sem objetos disponíveis."));
        mensagem.setText("Objetos disponíveis: " + resultado.objetos().size());
        botaoPesquisar.setDisable(false);
        botaoMostrarTodos.setDisable(false);
    }

    /**
     * mostra o erro do pedido
     *
     * @param erro excecao recebida
     */
    private void mostrarErro(Throwable erro) {
        mensagem.setText("Erro ao consultar objetos.");
        botaoPesquisar.setDisable(false);
        botaoMostrarTodos.setDisable(false);
        Alertas.erro("Não foi possível consultar os objetos", erro);
    }
}

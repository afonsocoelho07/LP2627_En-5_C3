package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.upt.lp.perdidosachadosclient.dto.ArmazemDTO;
import com.upt.lp.perdidosachadosclient.dto.LinhaLocal;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.dto.PrateleiraDTO;
import com.upt.lp.perdidosachadosclient.service.LocalArmazemService;
import com.upt.lp.perdidosachadosclient.service.LocalArmazemService.EstruturaLocais;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;

/**
 * Controlador da pagina unificada Gestao de locais (apenas Administrador).
 * Apresenta a hierarquia Edificio -> Armazem -> Prateleira numa unica TreeTableView.
 */
public class LocaisController {

    /** Caminho desta pagina para regresso dos formularios. */
    public static final String PAGINA_LOCAIS = "/views/locais/locais.fxml";

    /** Caminho da pagina Criar edificio (Filipe Neves). */
    private static final String PAGINA_CRIAR_EDIFICIO = "/views/locais/criar-edificio.fxml";

    @FXML private Label subtitulo;
    @FXML private Button botaoCriarEdificio;
    @FXML private Button botaoCriarArmazem;
    @FXML private Button botaoCriarPrateleira;
    @FXML private Button botaoAtualizar;
    @FXML private Button botaoEditarArmazem;
    @FXML private Button botaoEliminarArmazem;

    @FXML private TreeTableView<LinhaLocal> arvoreLocais;
    @FXML private TreeTableColumn<LinhaLocal, String> colunaNome;
    @FXML private TreeTableColumn<LinhaLocal, String> colunaId;
    @FXML private TreeTableColumn<LinhaLocal, String> colunaTipo;
    @FXML private TreeTableColumn<LinhaLocal, String> colunaAssociado;
    @FXML private TreeTableColumn<LinhaLocal, String> colunaNumArmazens;
    @FXML private TreeTableColumn<LinhaLocal, String> colunaNumPrateleiras;
    @FXML private TreeTableColumn<LinhaLocal, String> colunaLotacao;

    private final LocalArmazemService servico = new LocalArmazemService();

    /**
     * Inicializa a TreeTableView, as colunas, os estados dos botoes e carrega os dados da API.
     */
    @FXML
    private void initialize() {

        // Verificacao defensiva: apenas o administrador pode aceder a esta estrutura
        if (!Perfis.ADMIN.equals(Sessao.getPerfil())) {
            Alertas.erro("Acesso negado",
                    "Apenas o administrador pode consultar e gerir locais, armazéns e prateleiras.");
            Navegacao.abrirPaginaMenu("Início");
            return;
        }

        configurarTabela();
        configurarSelecao();
        carregarEstrutura();
    }

    /**
     * Configura as colunas da TreeTableView e o estilo da coluna Tipo.
     */
    private void configurarTabela() {
        arvoreLocais.setShowRoot(false);
        arvoreLocais.setColumnResizePolicy(
                TreeTableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        arvoreLocais.setPlaceholder(new Label("A carregar estrutura de locais..."));

        colunaNome.setCellValueFactory(cell -> lerTexto(cell, LinhaLocal::nomeOuCodigo));
        colunaId.setCellValueFactory(cell -> lerTexto(cell, LinhaLocal::id));
        colunaTipo.setCellValueFactory(cell -> lerTexto(cell, LinhaLocal::tipo));
        colunaAssociado.setCellValueFactory(cell -> lerTexto(cell, LinhaLocal::associadoA));
        colunaNumArmazens.setCellValueFactory(cell -> lerTexto(cell, LinhaLocal::numArmazens));
        colunaNumPrateleiras.setCellValueFactory(cell -> lerTexto(cell, LinhaLocal::numPrateleiras));
        colunaLotacao.setCellValueFactory(cell -> lerTexto(cell, LinhaLocal::lotacao));

        // Apresenta o tipo como etiqueta destacada (badge) tal como no prototipo
        colunaTipo.setCellFactory(col -> new TreeTableCell<>() {
            @Override
            protected void updateItem(String valor, boolean empty) {
                super.updateItem(valor, empty);
                if (empty || valor == null || valor.isBlank()) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(valor);
                    badge.getStyleClass().addAll("estado", "estado-neutro");
                    setGraphic(badge);
                    setText(null);
                }
            }
        });
    }

    /**
     * Ativa os botoes Editar armazem e Eliminar armazem apenas quando um armazem esta selecionado.
     */
    private void configurarSelecao() {
        botaoEditarArmazem.setDisable(true);
        botaoEliminarArmazem.setDisable(true);

        arvoreLocais.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, atual) -> {
                    boolean armazemSelecionado = atual != null
                            && atual.getValue() != null
                            && atual.getValue().isArmazem();
                    botaoEditarArmazem.setDisable(!armazemSelecionado);
                    botaoEliminarArmazem.setDisable(!armazemSelecionado);
                });
    }

    /**
     * Consulta a API numa Task em segundo plano e constroi a arvore hierarquica.
     */
    @FXML
    private void onAtualizar() {
        carregarEstrutura();
    }

    private void carregarEstrutura() {
        definirAcoesAtivas(false);
        arvoreLocais.setPlaceholder(new Label("A carregar estrutura de locais..."));

        TarefaApi.executar("carregar-locais",
                servico::carregarEstrutura,
                estrutura -> {
                    preencherArvore(estrutura);
                    definirAcoesAtivas(true);
                },
                erro -> {
                    definirAcoesAtivas(true);
                    arvoreLocais.setPlaceholder(
                            new Label("Não foi possível carregar os locais da API."));
                    Alertas.erro("Erro ao carregar locais", erro);
                });
    }

    /**
     * Monta os nos Edificio -> Armazem -> Prateleira com dados reais da API.
     */
    private void preencherArvore(EstruturaLocais estrutura) {
        List<LocalResumoDTO> edificios = estrutura.edificios();
        List<ArmazemDTO> armazens = estrutura.armazens();
        List<PrateleiraDTO> prateleiras = estrutura.prateleiras();

        // Agrupa armazens por edificio (relacao 1:N)
        Map<Long, List<ArmazemDTO>> armazensPorEdificio = new HashMap<>();
        for (ArmazemDTO armazem : armazens) {
            if (armazem.localId() != null) {
                armazensPorEdificio
                        .computeIfAbsent(armazem.localId(), k -> new ArrayList<>())
                        .add(armazem);
            }
        }

        // Agrupa prateleiras por armazem (relacao 1:N)
        Map<Long, List<PrateleiraDTO>> prateleirasPorArmazem = new HashMap<>();
        for (PrateleiraDTO prateleira : prateleiras) {
            if (prateleira.armazemId() != null) {
                prateleirasPorArmazem
                        .computeIfAbsent(prateleira.armazemId(), k -> new ArrayList<>())
                        .add(prateleira);
            }
        }

        TreeItem<LinhaLocal> raiz = new TreeItem<>();

        for (LocalResumoDTO edificio : edificios) {
            List<ArmazemDTO> listaArmazens = armazensPorEdificio.getOrDefault(
                    edificio.id(), List.of());

            TreeItem<LinhaLocal> noEdificio = new TreeItem<>(
                    LinhaLocal.deEdificio(edificio, listaArmazens.size()));
            noEdificio.setExpanded(true);

            for (ArmazemDTO armazem : listaArmazens) {
                List<PrateleiraDTO> listaPrateleiras = prateleirasPorArmazem.getOrDefault(
                        armazem.id(), List.of());

                TreeItem<LinhaLocal> noArmazem = new TreeItem<>(
                        LinhaLocal.deArmazem(
                                armazem,
                                edificio.nomeEdificio(),
                                listaPrateleiras.size()));
                noArmazem.setExpanded(true);

                for (PrateleiraDTO prateleira : listaPrateleiras) {
                    TreeItem<LinhaLocal> noPrateleira = new TreeItem<>(
                            LinhaLocal.dePrateleira(prateleira, armazem.nomeArmazem()));
                    noArmazem.getChildren().add(noPrateleira);
                }

                noEdificio.getChildren().add(noArmazem);
            }

            raiz.getChildren().add(noEdificio);
        }

        arvoreLocais.setRoot(raiz);
        arvoreLocais.getSelectionModel().clearSelection();

        if (edificios.isEmpty()) {
            arvoreLocais.setPlaceholder(new Label("Não existem locais registados."));
        }

        atualizarSubtitulo(edificios.size(), armazens.size(), prateleiras.size());
    }

    private void atualizarSubtitulo(int nEdificios, int nArmazens, int nPrateleiras) {
        String txtEdificios = nEdificios == 1 ? "1 edifício" : nEdificios + " edifícios";
        String txtArmazens = nArmazens == 1 ? "1 armazém" : nArmazens + " armazéns";
        String txtPrateleiras = nPrateleiras == 1 ? "1 prateleira" : nPrateleiras + " prateleiras";
        subtitulo.setText(txtEdificios + " · " + txtArmazens + " · "
                + txtPrateleiras + " — todos na mesma página.");
    }

    /**
     * Abre o formulario Criar edificio (funcionalidade integrada com o Filipe Neves).
     */
    @FXML
    private void onCriarEdificio() {
        URL recurso = getClass().getResource(PAGINA_CRIAR_EDIFICIO);
        if (recurso == null) {
            Alertas.info("Integração pendente",
                    "O formulário de criação de edifício (/views/locais/criar-edificio.fxml) "
                            + "é implementado pelo Filipe Neves e ficará disponível após a integração das branches.");
            return;
        }
        try {
            Navegacao.carregarConteudo(PAGINA_CRIAR_EDIFICIO);
        } catch (IOException e) {
            Alertas.erro("Não foi possível abrir o formulário de edifício", e);
        }
    }

    /**
     * Abre o formulario para criar um novo armazem.
     */
    @FXML
    private void onCriarArmazem() {
        try {
            ArmazemFormController controller = Navegacao.carregarConteudo(
                    "/views/locais/armazem-form.fxml");
            controller.prepararCriacao();
        } catch (IOException e) {
            Alertas.erro("Não foi possível abrir o formulário de armazém", e);
        }
    }

    /**
     * Abre o formulario para criar uma nova prateleira.
     */
    @FXML
    private void onCriarPrateleira() {
        try {
            Navegacao.carregarConteudo("/views/locais/prateleira-form.fxml");
        } catch (IOException e) {
            Alertas.erro("Não foi possível abrir o formulário de prateleira", e);
        }
    }

    /**
     * Abre o formulario de edicao para o armazem selecionado na arvore.
     */
    @FXML
    private void onEditarArmazem() {
        ArmazemDTO selecionado = obterArmazemSelecionado();
        if (selecionado == null) {
            Alertas.erro("Seleção necessária",
                    "Selecione um armazém na estrutura para o editar.");
            return;
        }

        try {
            ArmazemFormController controller = Navegacao.carregarConteudo(
                    "/views/locais/armazem-form.fxml");
            controller.prepararEdicao(selecionado);
        } catch (IOException e) {
            Alertas.erro("Não foi possível abrir a edição de armazém", e);
        }
    }

    /**
     * Abre a pagina de confirmacao de eliminacao para o armazem selecionado.
     */
    @FXML
    private void onEliminarArmazem() {
        ArmazemDTO selecionado = obterArmazemSelecionado();
        if (selecionado == null) {
            Alertas.erro("Seleção necessária",
                    "Selecione um armazém na estrutura para o eliminar.");
            return;
        }

        try {
            EliminarArmazemController controller = Navegacao.carregarConteudo(
                    "/views/locais/eliminar-armazem.fxml");
            controller.prepararEliminacao(selecionado);
        } catch (IOException e) {
            Alertas.erro("Não foi possível abrir a eliminação de armazém", e);
        }
    }

    private ArmazemDTO obterArmazemSelecionado() {
        TreeItem<LinhaLocal> item = arvoreLocais.getSelectionModel().getSelectedItem();
        if (item == null || item.getValue() == null || !item.getValue().isArmazem()) {
            return null;
        }
        return item.getValue().armazem();
    }

    private void definirAcoesAtivas(boolean ativas) {
        botaoCriarEdificio.setDisable(!ativas);
        botaoCriarArmazem.setDisable(!ativas);
        botaoCriarPrateleira.setDisable(!ativas);
        botaoAtualizar.setDisable(!ativas);
        if (!ativas) {
            botaoEditarArmazem.setDisable(true);
            botaoEliminarArmazem.setDisable(true);
        }
    }

    private ReadOnlyStringWrapper lerTexto(
            TreeTableColumn.CellDataFeatures<LinhaLocal, String> cell,
            java.util.function.Function<LinhaLocal, String> extrator) {
        if (cell.getValue() == null || cell.getValue().getValue() == null) {
            return new ReadOnlyStringWrapper("");
        }
        String valor = extrator.apply(cell.getValue().getValue());
        return new ReadOnlyStringWrapper(valor == null ? "" : valor);
    }
}

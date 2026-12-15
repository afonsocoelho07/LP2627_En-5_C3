package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.dto.CorrespondenciaRequest;
import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.CelulaEstado;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * controller da pagina correspondencias do funcionario
 * pesquisa objetos em armazem com a mesma marca tipo e cor
 * o local usado e o local de trabalho do funcionario
 */
public class CorrespondenciasController {

    /** campo da marca */
    @FXML private TextField campoMarca;

    /** campo do tipo */
    @FXML private TextField campoTipo;

    /** campo da cor */
    @FXML private TextField campoCor;

    /** caixa de informacao com o local de trabalho */
    @FXML private Label info;

    /** botao pesquisar correspondencias */
    @FXML private Button botaoPesquisar;

    /** texto com o resultado da pesquisa */
    @FXML private Label mensagem;

    /** tabela de resultados */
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

    /** local de trabalho do funcionario autenticado */
    private Long localTrabalhoId;

    /**
     * chamado pelo javafx depois de carregar o fxml
     * configura a tabela e le o local de trabalho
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

        tabela.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Indique os critérios e pesquise."));

        Long funcionarioId = Sessao.getUtilizadorId();

        // le o local de trabalho do funcionario
        TarefaApi.executar("obter-local-trabalho",
                () -> objetoService.obterLocalTrabalho(funcionarioId),
                local -> {
                    localTrabalhoId = local.localTrabalhoId();

                    // sem local o botao continua desativado
                    if (localTrabalhoId == null) {
                        info.setText("O funcionário não tem local de trabalho "
                                + "atribuído. Contacte o administrador.");
                        return;
                    }

                    info.setText("A pesquisa utiliza automaticamente o local "
                            + "de trabalho atribuído ao funcionário.");
                    botaoPesquisar.setDisable(false);
                },
                erro -> {
                    info.setText("Não foi possível obter o local de trabalho.");
                    Alertas.erro("Não foi possível obter o local de trabalho", erro);
                });
    }

    /**
     * chamado ao carregar em pesquisar correspondencias
     * valida os campos e envia o pedido a api
     */
    @FXML
    private void onPesquisar() {

        String marca = campoMarca.getText().strip();
        String tipo = campoTipo.getText().strip();
        String cor = campoCor.getText().strip();

        // os tres campos sao obrigatorios
        if (marca.isEmpty() || tipo.isEmpty() || cor.isEmpty()) {
            Alertas.erro("Dados em falta",
                    "Preencha a marca, o tipo e a cor.");
            return;
        }

        // o local vem da sessao e nao e escolhido pelo funcionario
        CorrespondenciaRequest pedido =
                new CorrespondenciaRequest(marca, cor, tipo, localTrabalhoId);

        botaoPesquisar.setDisable(true);
        mensagem.setText("A pesquisar...");

        TarefaApi.executar("pesquisar-correspondencias",
                () -> objetoService.pesquisarCorrespondencias(pedido),
                objetos -> {
                    // mostra os objetos devolvidos pela api
                    tabela.getItems().setAll(objetos);
                    tabela.setPlaceholder(new Label(
                            "Sem objetos correspondentes em armazém neste local."));
                    mensagem.setText("Correspondências encontradas: "
                            + objetos.size());
                    botaoPesquisar.setDisable(false);
                },
                erro -> {
                    mensagem.setText("Erro na pesquisa.");
                    botaoPesquisar.setDisable(false);
                    Alertas.erro("Não foi possível pesquisar correspondências", erro);
                });
    }
}

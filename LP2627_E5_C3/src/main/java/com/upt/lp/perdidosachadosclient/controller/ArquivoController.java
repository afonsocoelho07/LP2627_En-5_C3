package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Datas;
import com.upt.lp.perdidosachadosclient.util.CelulaEstado;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * controller da pagina arquivo do administrador
 * mostra os objetos arquivados
 * a autorizacao e verificada pela api no arquivoservice
 */
public class ArquivoController {

    /** texto com o resultado da consulta */
    @FXML private Label mensagem;

    /** tabela de objetos arquivados */
    @FXML private TableView<ObjetoDTO> tabela;

    /** coluna do id */
    @FXML private TableColumn<ObjetoDTO, Long> colunaId;

    /** coluna da data */
    @FXML private TableColumn<ObjetoDTO, String> colunaData;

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
     * configura a tabela e carrega o arquivo
     */
    @FXML
    private void initialize() {

        // cada coluna mostra um campo do objeto
        colunaId.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        colunaData.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(
                        Datas.paraInterface(c.getValue().dataHoraPerda())));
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
        tabela.setPlaceholder(new Label("A carregar o arquivo..."));

        onAtualizar();
    }

    /**
     * pede o arquivo a api numa task
     * envia o id do administrador da sessao
     */
    private void onAtualizar() {

        Long administradorId = Sessao.getUtilizadorId();

        mensagem.setText("A consultar o arquivo...");

        TarefaApi.executar("consultar-arquivo",
                () -> objetoService.consultarArquivo(administradorId),
                objetos -> {
                    tabela.getItems().setAll(objetos);
                    tabela.setPlaceholder(
                            new Label("Sem objetos com o estado Arquivado."));
                    mensagem.setText("Objetos arquivados: " + objetos.size());
                },
                erro -> {
                    // por exemplo erro 403 quando a api recusa o acesso
                    tabela.getItems().clear();
                    tabela.setPlaceholder(
                            new Label("Não foi possível consultar o arquivo."));
                    mensagem.setText(Alertas.mensagem(erro));

                    // o arquivoservice da api so autoriza o tipo admin
                    // o erro 403 indica que o utilizador nao e administrador
                    String texto = Alertas.mensagem(erro);
                    if (texto.startsWith("Erro HTTP 403")) {
                        texto = texto + "\n\nSó o administrador pode consultar "
                                + "o arquivo. Na API, o utilizador tem de ter o "
                                + "tipo \"Admin\".";
                    }

                    Alertas.erro("Não foi possível consultar o arquivo", texto);
                });
    }
}

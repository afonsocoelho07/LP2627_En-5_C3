package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.dto.EstatisticaEntregas;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.shape.Arc;

/**
 * controller do dashboard do administrador
 * mostra objetos registados contabilizados e percentagem de entregas
 * os acessos rapidos abrem as paginas do menu
 */
public class DashboardAdminController {

    /** numero total de objetos */
    @FXML private Label valorTotal;

    /** numero de objetos contabilizados */
    @FXML private Label valorContabilizados;

    /** percentagem de entregas */
    @FXML private Label valorTaxa;

    /** arco do grafico circular */
    @FXML private Arc anel;

    /** percentagem no centro do grafico */
    @FXML private Label anelTaxa;

    /** texto com os contabilizados e o total */
    @FXML private Label detalhe;

    /** texto com os contabilizados */
    @FXML private Label contabilizados;

    /** texto com os restantes */
    @FXML private Label restantes;

    /** texto com a conta feita */
    @FXML private Label formula;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /**
     * chamado pelo javafx depois de carregar o fxml
     * pede a estatistica a api numa task
     */
    @FXML
    private void initialize() {

        TarefaApi.executar("dashboard-admin",
                objetoService::obterEstatisticaEntregas,
                this::mostrar,
                erro -> {
                    // sem resposta da api os valores ficam com dois tracos
                    detalhe.setText("Não foi possível obter a estatística da API.");
                });
    }

    /**
     * mostra os valores recebidos da api
     *
     * @param estatistica total e percentagem de entregas
     */
    private void mostrar(EstatisticaEntregas estatistica) {

        // cartoes do topo
        valorTotal.setText(String.valueOf(estatistica.total()));
        valorContabilizados.setText(String.valueOf(estatistica.contabilizados()));
        valorTaxa.setText(estatistica.taxaFormatada());

        // grafico circular com a percentagem
        // o arco anda no sentido dos ponteiros do relogio por isso e negativo
        anel.setLength(-3.6 * estatistica.taxa());
        anelTaxa.setText(estatistica.taxaFormatada());

        // detalhe ao lado do grafico
        detalhe.setText(estatistica.contabilizados() + " de "
                + estatistica.total() + " objetos");
        contabilizados.setText("Contabilizados: " + estatistica.contabilizados());
        restantes.setText("Restantes: " + estatistica.restantes());
        formula.setText(estatistica.contabilizados() + " ÷ "
                + estatistica.total() + " × 100");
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

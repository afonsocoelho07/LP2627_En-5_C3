package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.dto.EstatisticaEntregas;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

/**
 * controller do dashboard do funcionario
 * mostra a estatistica de entregas e os acessos rapidos
 * os acessos das paginas dos colegas ficam preparados para integracao
 */
public class DashboardFuncionarioController {

    /** percentagem de entregas */
    @FXML private Label taxaEntregas;

    /** texto com os contabilizados e o total */
    @FXML private Label detalheEntregas;

    /** barra que mostra a percentagem */
    @FXML private ProgressBar barraEntregas;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /**
     * chamado pelo javafx depois de carregar o fxml
     * pede a estatistica a api numa task
     */
    @FXML
    private void initialize() {

        TarefaApi.executar("dashboard-funcionario",
                objetoService::obterEstatisticaEntregas,
                this::mostrar,
                erro -> detalheEntregas.setText(
                        "Não foi possível obter a estatística da API."));
    }

    /**
     * mostra os valores recebidos da api
     *
     * @param estatistica total e percentagem de entregas
     */
    private void mostrar(EstatisticaEntregas estatistica) {

        taxaEntregas.setText(estatistica.taxaFormatada());
        detalheEntregas.setText(estatistica.contabilizados() + " de "
                + estatistica.total() + " objetos contabilizados");

        // a barra recebe um valor entre zero e um
        barraEntregas.setProgress(estatistica.taxa() / 100.0);
    }

    /**
     * abre a pagina do menu indicada na ligacao abrir
     *
     * @param event evento da ligacao carregada
     */
    @FXML
    private void onAbrir(ActionEvent event) {

        // o nome da pagina esta guardado no userdata da ligacao
        String pagina = (String) ((Node) event.getSource()).getUserData();
        Navegacao.abrirPaginaMenu(pagina);
    }
}

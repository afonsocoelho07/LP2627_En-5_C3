package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.dto.ArmazemDTO;
import com.upt.lp.perdidosachadosclient.service.LocalArmazemService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controlador da vista de confirmacao Eliminar armazem (DELETE /api/armazens/{id}).
 * Verifica previamente se existem objetos nas prateleiras atraves de GET /api/locais/detalhes.
 */
public class EliminarArmazemController {

    @FXML private TextField campoArmazem;
    @FXML private Label aviso;
    @FXML private Button botaoVoltar;
    @FXML private Button botaoEliminar;

    private final LocalArmazemService servico = new LocalArmazemService();

    private ArmazemDTO armazemSelecionado;

    /**
     * Recebe o armazem selecionado e verifica as condicoes de eliminacao na API.
     *
     * @param armazem armazem a eliminar
     */
    public void prepararEliminacao(ArmazemDTO armazem) {
        this.armazemSelecionado = armazem;
        campoArmazem.setText(armazem.id() + " — " + armazem.nomeArmazem());
        aviso.setText("A verificar se o armazém contém objetos armazenados...");
        botaoEliminar.setDisable(true);

        Long id = armazem.id();

        TarefaApi.executar("verificar-ocupacao-armazem",
                () -> servico.armazemContemObjetos(id),
                temObjetos -> {
                    if (temObjetos) {
                        aviso.setText(
                                "Este armazém contém objetos armazenados. "
                                        + "A API impede a eliminação enquanto existirem "
                                        + "objetos nas suas prateleiras.");
                        botaoEliminar.setDisable(true);
                    } else {
                        aviso.setText(
                                "Este armazém não contém objetos armazenados. "
                                        + "Ao confirmar, o armazém e as respetivas prateleiras "
                                        + "vazias serão eliminados permanentemente.");
                        botaoEliminar.setDisable(false);
                    }
                },
                erro -> {
                    // Em caso de falha na pre-verificacao, a API continuara a validar no DELETE
                    aviso.setText("Não foi possível verificar a ocupação previamente. "
                            + "A API validará se existem objetos ao tentar eliminar.");
                    botaoEliminar.setDisable(false);
                });
    }

    /**
     * Pede confirmacao explicita e envia DELETE /api/armazens/{id} numa Task.
     */
    @FXML
    private void onEliminar() {
        if (armazemSelecionado == null) {
            return;
        }

        boolean confirmado = Alertas.confirmar(
                "Eliminar " + armazemSelecionado.nomeArmazem() + "?",
                "O armazém (ID " + armazemSelecionado.id()
                        + ") e todas as suas prateleiras vazias serão removidos.");

        if (!confirmado) {
            return;
        }

        Long id = armazemSelecionado.id();
        botaoEliminar.setDisable(true);
        botaoVoltar.setDisable(true);

        TarefaApi.executar("eliminar-armazem",
                () -> {
                    servico.eliminarArmazem(id);
                    return null;
                },
                ok -> {
                    Alertas.info("Armazém eliminado",
                            "O armazém " + armazemSelecionado.nomeArmazem()
                                    + " foi eliminado com sucesso.");
                    voltar();
                },
                erro -> {
                    botaoVoltar.setDisable(false);
                    botaoEliminar.setDisable(false);
                    Alertas.erro("Não foi possível eliminar o armazém", erro);
                });
    }

    @FXML
    private void onVoltar() {
        voltar();
    }

    private void voltar() {
        try {
            Navegacao.carregarConteudo(LocaisController.PAGINA_LOCAIS);
        } catch (IOException e) {
            Alertas.erro("Não foi possível voltar à gestão de locais", e);
        }
    }
}

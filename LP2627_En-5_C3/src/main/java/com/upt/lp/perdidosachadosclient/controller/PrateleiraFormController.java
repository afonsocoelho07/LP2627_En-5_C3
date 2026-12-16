package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.util.List;

import com.upt.lp.perdidosachadosclient.dto.ArmazemDTO;
import com.upt.lp.perdidosachadosclient.service.LocalArmazemService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

/**
 * Controlador do formulario Criar prateleira (POST /api/prateleiras).
 * Permite selecionar o armazem existente e valida o codigo e a lotacao (> 0).
 */
public class PrateleiraFormController {

    @FXML private ComboBox<ArmazemDTO> comboArmazem;
    @FXML private TextField campoCodigo;
    @FXML private TextField campoLotacao;
    @FXML private Button botaoCriar;
    @FXML private Button botaoCancelar;

    private final LocalArmazemService servico = new LocalArmazemService();

    @FXML
    private void initialize() {
        carregarArmazens();
    }

    /**
     * Carrega os armazens existentes da API (GET /api/armazens) numa Task.
     */
    private void carregarArmazens() {
        botaoCriar.setDisable(true);
        comboArmazem.setPromptText("A carregar armazéns...");

        TarefaApi.executar("carregar-armazens-prateleira",
                servico::listarArmazens,
                this::preencherComboArmazens,
                erro -> {
                    comboArmazem.setPromptText("Erro ao carregar armazéns");
                    Alertas.erro("Não foi possível carregar os armazéns", erro);
                });
    }

    private void preencherComboArmazens(List<ArmazemDTO> armazens) {
        comboArmazem.getItems().setAll(armazens);

        if (armazens.isEmpty()) {
            comboArmazem.setPromptText("Sem armazéns registados");
            Alertas.erro("Sem armazéns",
                    "É necessário existir pelo menos um armazém para criar uma prateleira.");
            return;
        }

        comboArmazem.setPromptText("Selecionar armazém");
        comboArmazem.getSelectionModel().selectFirst();
        botaoCriar.setDisable(false);
    }

    /**
     * Valida os dados introduzidos e envia POST /api/prateleiras numa Task.
     */
    @FXML
    private void onCriar() {
        ArmazemDTO armazem = comboArmazem.getValue();
        String codigo = campoCodigo.getText() == null ? "" : campoCodigo.getText().strip();
        String lotacaoTexto = campoLotacao.getText() == null ? "" : campoLotacao.getText().strip();

        if (armazem == null || armazem.id() == null) {
            Alertas.erro("Dados inválidos", "Selecione o armazém associado.");
            comboArmazem.requestFocus();
            return;
        }

        if (codigo.isEmpty()) {
            Alertas.erro("Dados inválidos", "Introduza o código da prateleira.");
            campoCodigo.requestFocus();
            return;
        }

        int lotacao;
        try {
            lotacao = Integer.parseInt(lotacaoTexto);
        } catch (NumberFormatException e) {
            Alertas.erro("Lotação inválida", "A lotação tem de ser um número inteiro.");
            campoLotacao.requestFocus();
            return;
        }

        if (lotacao <= 0) {
            Alertas.erro("Lotação inválida", "A lotação tem de ser superior a zero.");
            campoLotacao.requestFocus();
            return;
        }

        Long armazemId = armazem.id();
        botaoCriar.setDisable(true);
        botaoCancelar.setDisable(true);

        TarefaApi.executar("criar-prateleira",
                () -> servico.criarPrateleira(codigo, lotacao, armazemId),
                criada -> {
                    Alertas.info("Prateleira criada",
                            "Prateleira " + criada.codigoPrateleira()
                                    + " (ID " + criada.id() + ") criada com sucesso.");
                    voltar();
                },
                erro -> {
                    botaoCriar.setDisable(false);
                    botaoCancelar.setDisable(false);
                    Alertas.erro("Não foi possível criar a prateleira", erro);
                });
    }

    @FXML
    private void onCancelar() {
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

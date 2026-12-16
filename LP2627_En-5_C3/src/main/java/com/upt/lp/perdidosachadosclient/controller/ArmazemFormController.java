package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.util.List;

import com.upt.lp.perdidosachadosclient.dto.ArmazemDTO;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.service.LocalArmazemService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Controlador reutilizavel para criar (POST) e editar (PUT) um armazem.
 * Permite selecionar o edificio existente atraves de uma ComboBox carregada da API.
 */
public class ArmazemFormController {

    @FXML private Label titulo;
    @FXML private Label subtitulo;
    @FXML private Label tituloCartao;
    @FXML private TextField campoNome;
    @FXML private ComboBox<LocalResumoDTO> comboEdificio;
    @FXML private Button botaoGuardar;
    @FXML private Button botaoCancelar;

    private final LocalArmazemService servico = new LocalArmazemService();

    /** Nulo no modo criacao; preenchido no modo edicao. */
    private Long armazemIdEmEdicao;

    /** Edificio a pre-selecionar no modo edicao. */
    private Long localIdInicial;

    /**
     * Configura o formulario para criacao de um novo armazem.
     */
    public void prepararCriacao() {
        armazemIdEmEdicao = null;
        localIdInicial = null;

        titulo.setText("Criar armazém");
        subtitulo.setText("Associe o armazém a um edifício existente.");
        tituloCartao.setText("Dados do armazém");
        botaoGuardar.setText("Criar armazém");

        carregarEdificios();
    }

    /**
     * Configura o formulario para edicao de um armazem existente.
     *
     * @param armazem armazem selecionado na TreeTableView
     */
    public void prepararEdicao(ArmazemDTO armazem) {
        armazemIdEmEdicao = armazem.id();
        localIdInicial = armazem.localId();

        titulo.setText("Editar armazém");
        subtitulo.setText("Altere os dados do armazém selecionado.");
        tituloCartao.setText("Armazém " + armazem.id());
        campoNome.setText(armazem.nomeArmazem());
        botaoGuardar.setText("Guardar alterações");

        carregarEdificios();
    }

    /**
     * Carrega os edificios reais da API (GET /api/locais) numa Task.
     */
    private void carregarEdificios() {
        botaoGuardar.setDisable(true);
        comboEdificio.setPromptText("A carregar edifícios...");

        TarefaApi.executar("carregar-edificios-armazem",
                servico::listarEdificios,
                this::preencherComboEdificios,
                erro -> {
                    comboEdificio.setPromptText("Erro ao carregar edifícios");
                    Alertas.erro("Não foi possível carregar os edifícios", erro);
                });
    }

    private void preencherComboEdificios(List<LocalResumoDTO> edificios) {
        comboEdificio.getItems().setAll(edificios);

        if (edificios.isEmpty()) {
            comboEdificio.setPromptText("Sem edifícios registados");
            Alertas.erro("Sem edifícios",
                    "É necessário existir pelo menos um edifício para associar um armazém.");
            return;
        }

        comboEdificio.setPromptText("Selecionar edifício");

        if (localIdInicial != null) {
            edificios.stream()
                    .filter(e -> localIdInicial.equals(e.id()))
                    .findFirst()
                    .ifPresent(comboEdificio::setValue);
        } else {
            comboEdificio.getSelectionModel().selectFirst();
        }

        botaoGuardar.setDisable(false);
    }

    /**
     * Valida os campos e envia POST /api/armazens ou PUT /api/armazens/{id}.
     */
    @FXML
    private void onGuardar() {
        String nome = campoNome.getText() == null ? "" : campoNome.getText().strip();
        LocalResumoDTO edificio = comboEdificio.getValue();

        if (nome.isEmpty()) {
            Alertas.erro("Dados inválidos", "Introduza o nome do armazém.");
            campoNome.requestFocus();
            return;
        }

        if (edificio == null || edificio.id() == null) {
            Alertas.erro("Dados inválidos", "Selecione o edifício associado.");
            comboEdificio.requestFocus();
            return;
        }

        Long idAtual = armazemIdEmEdicao;
        Long localId = edificio.id();

        botaoGuardar.setDisable(true);
        botaoCancelar.setDisable(true);

        TarefaApi.executar("guardar-armazem",
                () -> (idAtual == null)
                        ? servico.criarArmazem(nome, localId)
                        : servico.atualizarArmazem(idAtual, nome, localId),
                guardado -> {
                    String acao = (idAtual == null) ? "criado" : "atualizado";
                    Alertas.info("Operação concluída",
                            "Armazém " + guardado.id() + " (" + guardado.nomeArmazem()
                                    + ") " + acao + " com sucesso.");
                    voltar();
                },
                erro -> {
                    botaoGuardar.setDisable(false);
                    botaoCancelar.setDisable(false);
                    Alertas.erro("Não foi possível guardar o armazém", erro);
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

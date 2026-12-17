package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.CacifoDetalhe;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Datas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Controlador da vista "Preparar cacifos" do funcionário.
 * Lista os cacifos por preparar e permite confirmar o depósito do objeto no cacifo.
 */
public class PrepararCacifosController {

    @FXML private Button btnAtualizar;

    @FXML private Label labelResumo;
    @FXML private Label labelContextoLocal;
    @FXML private Label labelSelecionado;
    @FXML private Label mensagemEstado;

    @FXML private TableView<CacifoDetalhe> tabelaCacifos;
    @FXML private TableColumn<CacifoDetalhe, Long> colId;
    @FXML private TableColumn<CacifoDetalhe, String> colCodigo;
    @FXML private TableColumn<CacifoDetalhe, String> colPonto;
    @FXML private TableColumn<CacifoDetalhe, String> colEstado;
    @FXML private TableColumn<CacifoDetalhe, String> colPorta;
    @FXML private TableColumn<CacifoDetalhe, String> colReclamacao;
    @FXML private TableColumn<CacifoDetalhe, String> colObjeto;
    @FXML private TableColumn<CacifoDetalhe, String> colPrazo;

    @FXML private Button btnRegistarDeposito;

    private final ApiService apiService = new ApiService();
    private boolean ocupado;

    @FXML
    private void initialize() {
        atualizarContextoSessao();
        configurarTabela();

        tabelaCacifos.getSelectionModel().selectedItemProperty().addListener(
                (obs, antigo, atual) -> atualizarResumoSelecao(atual));

        Long funcId = Sessao.getUtilizadorId();
        if (funcId != null) {
            carregarCacifosPorPreparar(funcId);
        } else {
            labelResumo.setText("Sessão indisponível");
            mensagemEstado.setText("Inicie sessão como funcionário para consultar os cacifos por preparar.");
            atualizarResumoSelecao(null);
            definirOcupado(false);
        }
    }

    private void atualizarContextoSessao() {
        Long id = Sessao.getUtilizadorId();
        String nome = Sessao.getNome();
        String localNome = Sessao.getNomeLocalTrabalho();
        Long localId = Sessao.getLocalTrabalhoId();

        String infoFuncionario = id == null
                ? "Não autenticado"
                : valorOuTraco(nome) + " (ID #" + id + ")";

        String infoLocal;
        if (localNome != null && !localNome.isBlank()) {
            infoLocal = localId == null ? localNome : localNome + " (ID #" + localId + ")";
        } else if (localId != null) {
            infoLocal = "Edifício #" + localId;
        } else {
            infoLocal = "Sem local de trabalho atribuído";
        }

        labelContextoLocal.setText("Funcionário autenticado: " + infoFuncionario
                + "  |  Local de trabalho: " + infoLocal);
    }

    private void configurarTabela() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(valorOuTraco(c.getValue().codigoCacifo())));
        colPonto.setCellValueFactory(c -> {
            CacifoDetalhe cacifo = c.getValue();
            if (cacifo.pontoLockyNome() != null && !cacifo.pontoLockyNome().isBlank()) {
                return new SimpleStringProperty(cacifo.pontoLockyNome());
            }
            if (cacifo.pontoLockyId() != null) {
                return new SimpleStringProperty("Ponto #" + cacifo.pontoLockyId());
            }
            return new SimpleStringProperty("—");
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(valorOuTraco(c.getValue().estado())));
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                if (empty || estado == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(estado);
                badge.getStyleClass().addAll("estado", classeEstadoCacifo(estado));
                setText(null);
                setGraphic(badge);
            }
        });
        colPorta.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().portaAberta() ? "Aberta" : "Fechada"));
        colReclamacao.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().reclamacaoId() == null ? "—" : "#" + c.getValue().reclamacaoId()));
        colObjeto.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().objetoId() == null ? "—" : "#" + c.getValue().objetoId()));
        colPrazo.setCellValueFactory(c -> new SimpleStringProperty(
                formatarPrazo(c.getValue().prazoLevantamento())));
    }

    @FXML
    private void onAtualizar() {
        Long funcId = obterFuncionarioIdSessao();
        if (funcId == null) {
            return;
        }
        atualizarContextoSessao();
        carregarCacifosPorPreparar(funcId);
    }

    @FXML
    private void onRegistarDeposito() {
        Long funcId = obterFuncionarioIdSessao();
        if (funcId == null) {
            return;
        }

        CacifoDetalhe cacifo = tabelaCacifos.getSelectionModel().getSelectedItem();
        if (cacifo == null || cacifo.id() == null) {
            Alertas.erro("Seleção necessária", "Selecione um cacifo na tabela para registar o depósito.");
            return;
        }

        boolean confirmado = Alertas.confirmar(
                "Confirmar depósito no cacifo " + valorOuTraco(cacifo.codigoCacifo()),
                "Confirma que o objeto "
                        + (cacifo.objetoId() == null ? "associado" : "#" + cacifo.objetoId())
                        + " foi colocado no cacifo #" + cacifo.id()
                        + " (" + valorOuTraco(cacifo.codigoCacifo()) + ")?");
        if (!confirmado) {
            return;
        }

        definirOcupado(true);
        mensagemEstado.setText("A registar depósito no cacifo #" + cacifo.id() + "...");

        Task<CacifoDetalhe> task = new Task<>() {
            @Override
            protected CacifoDetalhe call() throws Exception {
                String resposta = apiService.post(
                        "/api/locais/cacifos/" + cacifo.id()
                                + "/deposito?funcionarioId=" + funcId,
                        null);
                if (resposta == null || resposta.isBlank()) {
                    return null;
                }
                return JsonUtil.MAPPER.readValue(resposta, CacifoDetalhe.class);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            CacifoDetalhe atualizado = task.getValue();
            String msg = "Depósito registado com sucesso no cacifo "
                    + valorOuTraco(cacifo.codigoCacifo()) + ".";
            if (atualizado != null && atualizado.prazoLevantamento() != null
                    && !atualizado.prazoLevantamento().isBlank()) {
                msg += "\nPrazo de levantamento: " + formatarPrazo(atualizado.prazoLevantamento());
            }
            mensagemEstado.setText("Depósito registado com sucesso.");
            Alertas.info("Depósito registado", msg);
            carregarCacifosPorPreparar(funcId);
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            mensagemEstado.setText("Não foi possível registar o depósito.");
            Alertas.erro("Não foi possível registar o depósito", task.getException());
        });

        Thread thread = new Thread(task, "registar-deposito-cacifo");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Consulta GET /api/locais/cacifos/por-preparar?funcionarioId={funcId} numa Task em Thread daemon.
     */
    private void carregarCacifosPorPreparar(Long funcId) {
        definirOcupado(true);
        labelResumo.setText("A carregar...");
        mensagemEstado.setText("A consultar cacifos por preparar para o funcionário #" + funcId + "...");

        Task<List<CacifoDetalhe>> task = new Task<>() {
            @Override
            protected List<CacifoDetalhe> call() throws Exception {
                String json = apiService.get(
                        "/api/locais/cacifos/por-preparar?funcionarioId=" + funcId);
                return JsonUtil.MAPPER.readValue(json, new TypeReference<List<CacifoDetalhe>>() {});
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            List<CacifoDetalhe> cacifos = task.getValue() == null ? List.of() : task.getValue();
            tabelaCacifos.getItems().setAll(cacifos);
            labelResumo.setText(cacifos.size() == 1 ? "1 cacifo" : cacifos.size() + " cacifos");
            mensagemEstado.setText(cacifos.isEmpty()
                    ? "Não existem cacifos por preparar para este funcionário."
                    : "Cacifos por preparar carregados com sucesso.");
            if (!cacifos.isEmpty()) {
                tabelaCacifos.getSelectionModel().selectFirst();
            } else {
                atualizarResumoSelecao(null);
            }
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            tabelaCacifos.getItems().clear();
            atualizarResumoSelecao(null);
            labelResumo.setText("Erro ao carregar");
            mensagemEstado.setText("Não foi possível consultar os cacifos por preparar.");
            Alertas.erro("Não foi possível consultar os cacifos por preparar", task.getException());
        });

        Thread thread = new Thread(task, "carregar-cacifos-por-preparar");
        thread.setDaemon(true);
        thread.start();
    }

    private void atualizarResumoSelecao(CacifoDetalhe cacifo) {
        if (cacifo == null) {
            labelSelecionado.setText("Selecione um cacifo na tabela para registar o depósito.");
        } else {
            labelSelecionado.setText("Selecionado: Cacifo #" + valorOuTraco(cacifo.id())
                    + " (" + valorOuTraco(cacifo.codigoCacifo()) + ")"
                    + " | Estado: " + valorOuTraco(cacifo.estado())
                    + " | Reclamação: " + (cacifo.reclamacaoId() == null ? "—" : "#" + cacifo.reclamacaoId())
                    + " | Objeto: " + (cacifo.objetoId() == null ? "—" : "#" + cacifo.objetoId()));
        }
        atualizarEstadoBotaoDeposito();
    }

    private Long obterFuncionarioIdSessao() {
        Long id = Sessao.getUtilizadorId();
        if (id == null) {
            Alertas.erro("Sessão inválida",
                    "Não existe um funcionário autenticado na sessão atual.");
        }
        return id;
    }

    private void definirOcupado(boolean ocupado) {
        this.ocupado = ocupado;
        btnAtualizar.setDisable(ocupado);
        atualizarEstadoBotaoDeposito();
    }

    private void atualizarEstadoBotaoDeposito() {
        CacifoDetalhe selecionado = tabelaCacifos == null
                ? null : tabelaCacifos.getSelectionModel().getSelectedItem();
        boolean podeDepositar = !ocupado
                && Sessao.getUtilizadorId() != null
                && selecionado != null
                && selecionado.id() != null;
        btnRegistarDeposito.setDisable(!podeDepositar);
    }

    private static String classeEstadoCacifo(String estado) {
        if ("LIVRE".equalsIgnoreCase(estado)) {
            return "estado-verde";
        }
        if ("RESERVADO".equalsIgnoreCase(estado) || "POR_PREPARAR".equalsIgnoreCase(estado)) {
            return "estado-laranja";
        }
        if ("OCUPADO".equalsIgnoreCase(estado)) {
            return "estado-alerta";
        }
        return "estado-neutro";
    }

    private static String formatarPrazo(String prazo) {
        if (prazo == null || prazo.isBlank()) {
            return "—";
        }
        String formatado = Datas.paraInterface(prazo);
        return formatado.isBlank() ? prazo : formatado;
    }

    private static String valorOuTraco(Object valor) {
        if (valor == null) {
            return "—";
        }
        String texto = valor.toString().trim();
        return texto.isEmpty() ? "—" : texto;
    }
}

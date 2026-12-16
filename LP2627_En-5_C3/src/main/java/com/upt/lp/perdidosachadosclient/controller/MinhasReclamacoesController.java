package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.util.List;

import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.service.ReclamacaoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;

/**
 * mostra as reclamacoes e os levantamentos do cliente
 */
public class MinhasReclamacoesController {

    /** painel usado na consulta dos levantamentos */
    @FXML private BorderPane painelLevantamentos;
    /** filtro pelo estado da reclamacao */
    @FXML private ComboBox<String> cmbEstadoFiltro;
    /** botao que atualiza os dados da pagina */
    @FXML private Button btnAtualizar;
    /** botao que abre o formulario de reclamacao */
    @FXML private Button btnNovaReclamacao;
    /** botao que abre a escolha do levantamento */
    @FXML private Button btnEscolherLevantamento;
    /** botao que consulta os detalhes do levantamento */
    @FXML private Button btnDetalhePresencial;
    /** botao que elimina uma reclamacao pendente */
    @FXML private Button btnEliminar;
    /** texto que apresenta as mensagens da consulta */
    @FXML private Label lblFeedback;
    /** tabela que apresenta as reclamacoes do cliente */
    @FXML private TableView<ReclamacaoDTO> tblReclamacoes;
    /** coluna do identificador da reclamacao */
    @FXML private TableColumn<ReclamacaoDTO, Long> colId;
    /** coluna do identificador do objeto */
    @FXML private TableColumn<ReclamacaoDTO, Long> colObjetoId;
    /** coluna dos detalhes da reclamacao */
    @FXML private TableColumn<ReclamacaoDTO, String> colDetalhes;
    /** coluna do estado da reclamacao */
    @FXML private TableColumn<ReclamacaoDTO, String> colEstado;
    /** coluna da modalidade de levantamento */
    @FXML private TableColumn<ReclamacaoDTO, String> colTipoLevantamento;
    /** coluna do motivo da rejeicao */
    @FXML private TableColumn<ReclamacaoDTO, String> colMotivoRejeicao;

    /** servico responsavel pelos pedidos de reclamacoes */
    private final ReclamacaoService reclamacaoService = new ReclamacaoService();
    /** lista das reclamacoes consultadas */
    private List<ReclamacaoDTO> reclamacoes = List.of();
    /** indica se existe um pedido em curso */
    private boolean ocupado;

    /** configura a tabela e os botoes */
    @FXML
    private void initialize() {
        tblReclamacoes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));
        colObjetoId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().objetoId()));
        colDetalhes.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().detalhes()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().estado()));
        colTipoLevantamento.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().tipoLevantamento() == null ? "Por definir" : c.getValue().tipoLevantamento()));
        colMotivoRejeicao.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().motivoRejeicao()));

        cmbEstadoFiltro.getItems().setAll("TODAS", "PENDENTE", "APROVADA", "REJEITADA");
        cmbEstadoFiltro.setValue("TODAS");
        cmbEstadoFiltro.setOnAction(e -> aplicarFiltro());
        tblReclamacoes.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, atual) -> atualizarBotoes());

        if (painelLevantamentos != null) {
            for (Button botao : List.of(btnNovaReclamacao, btnEscolherLevantamento, btnEliminar)) {
                botao.setVisible(false);
                botao.setManaged(false);
            }
        }
        carregarReclamacoes();
    }

    /** atualiza a tabela */
    @FXML
    private void onAtualizar() {
        carregarReclamacoes();
    }

    /** abre o formulario de reclamacao */
    @FXML
    private void onNovaReclamacao() {
        if (btnNovaReclamacao.isDisabled()) return;
        try {
            Navegacao.carregarConteudo("/views/reclamacao/nova_reclamacao.fxml");
        } catch (IOException e) {
            Alertas.erro("Erro ao abrir nova reclamação", e);
        }
    }

    /** abre a escolha de levantamento */
    @FXML
    private void onEscolherLevantamento() {
        if (btnEscolherLevantamento.isDisabled()) return;
        try {
            EscolherLevantamentoController.setReclamacaoSelecionada(
                    tblReclamacoes.getSelectionModel().getSelectedItem());
            Navegacao.carregarConteudo("/views/reclamacao/escolher_levantamento.fxml");
        } catch (IOException e) {
            Alertas.erro("Erro ao abrir escolha de levantamento", e);
        }
    }

    /** consulta o levantamento selecionado */
    @FXML
    private void onDetalhePresencial() {
        if (btnDetalhePresencial.isDisabled()) return;
        try {
            LevantamentoPresencialController.setReclamacaoSelecionada(
                    tblReclamacoes.getSelectionModel().getSelectedItem(), painelLevantamentos != null);
            Navegacao.carregarConteudo("/views/reclamacao/levantamento_presencial.fxml");
        } catch (IOException e) {
            Alertas.erro("Erro ao abrir levantamento", e);
        }
    }

    /** elimina uma reclamacao pendente do cliente */
    @FXML
    private void onEliminar() {
        if (btnEliminar.isDisabled()) return;
        ReclamacaoDTO r = tblReclamacoes.getSelectionModel().getSelectedItem();
        if (!Alertas.confirmar("Eliminar reclamação", "Confirma a eliminação da reclamação #" + r.id() + "?")) return;
        ocupado = true;
        atualizarBotoes();
        lblFeedback.setText("A eliminar reclamação...");
        TarefaApi.executar("eliminar-reclamacao",
                () -> {
                    // confirma o estado atual antes de eliminar
                    boolean pendente = reclamacaoService.listarDoCliente(r.utilizadorId()).stream()
                            .anyMatch(atual -> r.id().equals(atual.id())
                                    && "PENDENTE".equalsIgnoreCase(atual.estado())
                                    && atual.tipoLevantamento() == null);
                    if (!pendente) {
                        throw new IllegalArgumentException("A reclamação já não pode ser eliminada.");
                    }
                    return new ApiService().delete("/api/reclamacoes/" + r.id());
                },
                resposta -> {
                    ocupado = false;
                    carregarReclamacoes();
                },
                erro -> {
                    ocupado = false;
                    atualizarBotoes();
                    lblFeedback.setText("Não foi possível eliminar a reclamação.");
                    Alertas.erro("Erro ao eliminar reclamação", erro);
                });
    }

    /** verifica as operacoes disponiveis para o registo selecionado */
    private void atualizarBotoes() {
        ReclamacaoDTO r = tblReclamacoes.getSelectionModel().getSelectedItem();
        boolean cliente = Perfis.CLIENTE.equals(Sessao.getPerfil()) && Sessao.getUtilizadorId() != null;
        boolean propria = cliente && r != null && Sessao.getUtilizadorId().equals(r.utilizadorId());
        boolean bloqueado = ocupado || !cliente;
        boolean modoLevantamentos = painelLevantamentos != null;
        btnAtualizar.setDisable(bloqueado);
        btnNovaReclamacao.setDisable(bloqueado || modoLevantamentos);
        btnEscolherLevantamento.setDisable(bloqueado || modoLevantamentos || !propria
                || !"APROVADA".equalsIgnoreCase(r.estado()) || r.tipoLevantamento() != null);
        btnDetalhePresencial.setDisable(bloqueado || !propria || r.tipoLevantamento() == null);
        btnEliminar.setDisable(bloqueado || modoLevantamentos || !propria
                || !"PENDENTE".equalsIgnoreCase(r.estado()) || r.tipoLevantamento() != null);
    }

    /** consulta as reclamacoes do utilizador autenticado */
    private void carregarReclamacoes() {
        if (ocupado) return;
        Long clienteId = Sessao.getUtilizadorId();
        if (clienteId == null || !Perfis.CLIENTE.equals(Sessao.getPerfil())) {
            atualizarBotoes();
            lblFeedback.setText("Sessão de cliente necessária.");
            return;
        }
        ocupado = true;
        atualizarBotoes();
        lblFeedback.setText("A carregar...");
        TarefaApi.executar("carregar-minhas-reclamacoes",
                () -> reclamacaoService.listarDoCliente(clienteId),
                lista -> {
                    ocupado = false;
                    reclamacoes = lista;
                    aplicarFiltro();
                    atualizarBotoes();
                },
                erro -> {
                    ocupado = false;
                    reclamacoes = List.of();
                    aplicarFiltro();
                    atualizarBotoes();
                    lblFeedback.setText("Erro ao carregar reclamações.");
                    Alertas.erro("Erro ao carregar reclamações", erro);
                });
    }

    /** filtra as reclamacoes por estado ou modalidade definida */
    private void aplicarFiltro() {
        String filtro = cmbEstadoFiltro.getValue();
        List<ReclamacaoDTO> lista = reclamacoes.stream()
                .filter(r -> painelLevantamentos == null || r.tipoLevantamento() != null)
                .filter(r -> filtro == null || "TODAS".equals(filtro)
                        || filtro.equalsIgnoreCase(r.estado()))
                .toList();
        tblReclamacoes.getItems().setAll(lista);
        lblFeedback.setText("Total: " + lista.size());
    }
}

package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.service.ReclamacaoService;
import com.upt.lp.perdidosachadosclient.service.ReclamacaoService.Ponto;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;

/**
 * permite ao cliente escolher a modalidade de levantamento
 */
public class EscolherLevantamentoController {

    /** reclamacao selecionada para abrir a pagina */
    private static ReclamacaoDTO proximaReclamacao;
    /** reclamacao atualmente selecionada */
    private ReclamacaoDTO reclamacao;
    /** identificador do cliente autenticado */
    private Long clienteId;
    /** modalidade de levantamento escolhida */
    private String modalidade;
    /** indica se existe um pedido em curso */
    private boolean ocupado;
    /** servico que consulta e guarda os levantamentos */
    private final ReclamacaoService servico = new ReclamacaoService();

    /** texto com os dados da reclamacao selecionada */
    @FXML private Label lblReclamacaoInfo;
    /** opcao de levantamento presencial */
    @FXML private RadioButton rbPresencial;
    /** opcao de levantamento locky */
    @FXML private RadioButton rbLocky;
    /** botao que confirma a escolha do levantamento */
    @FXML private Button btnConfirmar;
    /** botao que abre os agendamentos do cliente */
    @FXML private Button btnIntegrarAgendamento;
    /** botao que consulta os levantamentos do cliente */
    @FXML private Button btnIntegrarLocky;
    /** botao que regressa a pagina anterior */
    @FXML private Button btnVoltar;
    /** texto que apresenta o estado da escolha do levantamento */
    @FXML private Label lblEstadoOperacao;

    /**
     * recebe a reclamacao escolhida na tabela
     *
     * @param selecionada reclamacao do cliente
     */
    public static void setReclamacaoSelecionada(ReclamacaoDTO selecionada) {
        proximaReclamacao = selecionada;
    }

    /** prepara a escolha */
    @FXML
    private void initialize() {
        reclamacao = proximaReclamacao;
        proximaReclamacao = null;
        clienteId = Sessao.getUtilizadorId();

        ToggleGroup grupo = new ToggleGroup();
        rbPresencial.setToggleGroup(grupo);
        rbLocky.setToggleGroup(grupo);
        rbPresencial.setSelected(true);

        if (reclamacao != null && clienteId != null
                && clienteId.equals(reclamacao.utilizadorId())) {
            lblReclamacaoInfo.setText("Reclamação #" + reclamacao.id()
                    + " | Objeto #" + reclamacao.objetoId());
            modalidade = reclamacao.tipoLevantamento();
        } else {
            lblReclamacaoInfo.setText("Nenhuma reclamação válida selecionada.");
        }
        atualizarBotoes();
    }

    /**
     * indica se a reclamacao permite escolher o levantamento
     *
     * @return verdadeiro quando a escolha da modalidade esta disponivel
     */
    private boolean podeEscolher() {
        return Perfis.CLIENTE.equals(Sessao.getPerfil()) && clienteId != null
                && clienteId.equals(Sessao.getUtilizadorId()) && reclamacao != null
                && clienteId.equals(reclamacao.utilizadorId())
                && "APROVADA".equalsIgnoreCase(reclamacao.estado()) && modalidade == null;
    }

    /** bloqueia as operacoes durante os pedidos */
    private void atualizarBotoes() {
        boolean bloqueado = ocupado || !podeEscolher();
        rbPresencial.setDisable(bloqueado);
        rbLocky.setDisable(bloqueado);
        btnConfirmar.setDisable(bloqueado);
        btnVoltar.setDisable(ocupado);
        btnIntegrarAgendamento.setDisable(ocupado || !"PRESENCIAL".equalsIgnoreCase(modalidade));
        btnIntegrarLocky.setDisable(ocupado || !"LOCKY".equalsIgnoreCase(modalidade));
    }

    /** confirma a modalidade e consulta os dados do objeto */
    @FXML
    private void onConfirmar() {
        if (ocupado || !podeEscolher()) return;
        boolean presencial = rbPresencial.isSelected();
        ocupado = true;
        atualizarBotoes();
        lblEstadoOperacao.setText("A consultar o local de recolha...");

        TarefaApi.executar("consultar-local-levantamento",
                () -> {
                    Long local = new ObjetoService().obter(reclamacao.objetoId()).localRecolhaId();
                    if (local == null) {
                        throw new IllegalArgumentException("O objeto não tem local de recolha atribuído.");
                    }
                    List<Ponto> pontos = presencial ? List.of() : servico.listarPontos(local);
                    return new Destinos(local, pontos);
                },
                destinos -> {
                    if (presencial) {
                        if (Alertas.confirmar("Levantamento presencial",
                                "Confirma o levantamento no edifício de recolha?")) {
                            guardar(true, destinos.localId());
                        } else {
                            libertar();
                        }
                    } else if (destinos.pontos().isEmpty()) {
                        libertar();
                        lblEstadoOperacao.setText("Não existem cacifos livres no local de recolha.");
                    } else {
                        ChoiceDialog<Ponto> dialogo = new ChoiceDialog<>(
                                destinos.pontos().get(0), destinos.pontos());
                        dialogo.setTitle("Ponto Locky");
                        dialogo.setHeaderText("Escolha um ponto Locky com cacifos livres");
                        dialogo.showAndWait().ifPresentOrElse(
                                ponto -> {
                                    if (Alertas.confirmar("Reservar cacifo", "Confirma a escolha deste ponto?")) {
                                        guardar(false, ponto.id());
                                    } else {
                                        libertar();
                                    }
                                }, this::libertar);
                    }
                }, this::mostrarErro);
    }

    /**
     * envia o pedido real de escolha a api
     *
     * @param presencial indica se o levantamento e presencial
     * @param destinoId identificador do local ou ponto locky
     */
    private void guardar(boolean presencial, Long destinoId) {
        if (!podeEscolher()) {
            libertar();
            return;
        }
        lblEstadoOperacao.setText("A guardar o levantamento...");
        TarefaApi.executar("escolher-levantamento",
                () -> servico.escolher(reclamacao.id(), clienteId, presencial, destinoId),
                resposta -> {
                    modalidade = resposta.path("tipoLevantamento").asText(null);
                    if (modalidade == null) {
                        // a api aceitou o pedido pelo que nao deve ser repetido
                        modalidade = presencial ? "PRESENCIAL" : "LOCKY";
                    }
                    ocupado = false;
                    atualizarBotoes();
                    lblEstadoOperacao.setText("Levantamento confirmado. Consulte os detalhes ou os agendamentos.");
                }, this::mostrarErro);
    }

    /** termina uma operacao cancelada */
    private void libertar() {
        ocupado = false;
        atualizarBotoes();
        lblEstadoOperacao.setText("");
    }

    /**
     * mostra o erro e reativa os botoes
     *
     * @param erro erro recebido durante a operacao
     */
    private void mostrarErro(Throwable erro) {
        ocupado = false;
        atualizarBotoes();
        lblEstadoOperacao.setText("");
        Alertas.erro("Não foi possível escolher o levantamento", erro);
    }

    /** abre os agendamentos do cliente */
    @FXML
    private void onIntegrarAgendamento() {
        if (!btnIntegrarAgendamento.isDisabled()) Navegacao.abrirPaginaMenu("Agendamentos");
    }

    /** abre os levantamentos do cliente */
    @FXML
    private void onIntegrarLocky() {
        if (!btnIntegrarLocky.isDisabled()) Navegacao.abrirPaginaMenu("Levantamentos");
    }

    /** volta a lista de reclamacoes */
    @FXML
    private void onVoltar() {
        if (!ocupado) Navegacao.abrirPaginaMenu("Reclamações");
    }

    /**
     * dados do local e dos pontos disponiveis
     *
     * @param localId identificador do local
     * @param pontos lista dos pontos locky disponiveis
     */
    private record Destinos(Long localId, List<Ponto> pontos) {}
}

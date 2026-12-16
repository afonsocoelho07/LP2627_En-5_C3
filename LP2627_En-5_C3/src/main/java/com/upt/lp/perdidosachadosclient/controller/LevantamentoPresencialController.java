package com.upt.lp.perdidosachadosclient.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.service.ReclamacaoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * mostra o estado real do levantamento presencial ou locky
 */
public class LevantamentoPresencialController {

    /** reclamacao selecionada para abrir a pagina */
    private static ReclamacaoDTO proximaReclamacao;
    /** indica se a proxima consulta vem da pagina de levantamentos */
    private static boolean proximaOrigem;
    /** indica se a pagina anterior e a de levantamentos */
    private boolean origemLevantamentos;

    /** texto com o identificador da reclamacao */
    @FXML private Label lblIdReclamacao;
    /** texto com o identificador do objeto */
    @FXML private Label lblIdObjeto;
    /** texto com o estado do levantamento */
    @FXML private Label lblEstado;
    /** texto com os dados do local de levantamento */
    @FXML private Label lblLocalInfo;
    /** botao que abre os agendamentos do cliente */
    @FXML private Button btnAbrirAgendamentos;
    /** botao que regressa a pagina anterior */
    @FXML private Button btnVoltar;

    /**
     * guarda a reclamacao selecionada e a pagina anterior
     *
     * @param reclamacao reclamacao escolhida
     * @param origem indica se a pagina anterior e levantamentos
     */
    public static void setReclamacaoSelecionada(ReclamacaoDTO reclamacao, boolean origem) {
        proximaReclamacao = reclamacao;
        proximaOrigem = origem;
    }

    /** consulta os dados atuais do levantamento */
    @FXML
    private void initialize() {
        ReclamacaoDTO reclamacao = proximaReclamacao;
        origemLevantamentos = proximaOrigem;
        proximaReclamacao = null;
        proximaOrigem = false;
        btnAbrirAgendamentos.setDisable(true);

        Long clienteId = Sessao.getUtilizadorId();
        if (reclamacao == null || clienteId == null || !Perfis.CLIENTE.equals(Sessao.getPerfil())
                || !clienteId.equals(reclamacao.utilizadorId())) {
            lblIdReclamacao.setText("Nenhuma reclamação válida selecionada.");
            return;
        }
        lblIdReclamacao.setText("Reclamação #" + reclamacao.id());
        lblIdObjeto.setText("Objeto #" + reclamacao.objetoId());
        lblEstado.setText("A consultar levantamento...");
        TarefaApi.executar("consultar-levantamento",
                () -> new ReclamacaoService().consultarLevantamento(reclamacao.id(), clienteId),
                this::mostrar,
                erro -> {
                    lblEstado.setText("Não foi possível consultar o levantamento.");
                    Alertas.erro("Erro ao consultar levantamento", erro);
                });
    }

    /**
     * apresenta os dados devolvidos pela api
     *
     * @param dados dados do levantamento devolvidos pela api
     */
    private void mostrar(JsonNode dados) {
        String modalidade = dados.path("tipoLevantamento").asText("");
        lblEstado.setText("Estado do objeto: " + dados.path("estadoObjeto").asText("Por definir"));
        String local = dados.path("nomeLocal").asText("Por definir");
        String texto = "Local: " + local;
        if ("PRESENCIAL".equalsIgnoreCase(modalidade)) {
            texto = "Modalidade: Presencial\n" + texto;
            btnAbrirAgendamentos.setDisable(false);
        } else if ("LOCKY".equalsIgnoreCase(modalidade)) {
            texto = "Modalidade: Locky\n" + texto
                    + "\nPonto: " + dados.path("nomePonto").asText("Por definir");
            JsonNode cacifo = dados.path("cacifo");
            if (!cacifo.isMissingNode() && !cacifo.isNull()) {
                texto += "\nCacifo: " + cacifo.path("codigoCacifo").asText("Por definir")
                        + "\nEstado do cacifo: " + cacifo.path("estado").asText("Por definir")
                        + "\nPrazo: " + cacifo.path("prazoLevantamento").asText("Por definir").replace('T', ' ');
            } else {
                texto += "\nSem cacifo atualmente reservado.";
            }
        } else {
            texto = "Modalidade de levantamento ainda não definida.";
        }
        lblLocalInfo.setText(texto);
    }

    /** abre os agendamentos do cliente */
    @FXML
    private void onAbrirAgendamentos() {
        if (!btnAbrirAgendamentos.isDisabled()) Navegacao.abrirPaginaMenu("Agendamentos");
    }

    /** volta a pagina anterior */
    @FXML
    private void onVoltar() {
        Navegacao.abrirPaginaMenu(origemLevantamentos ? "Levantamentos" : "Reclamações");
    }
}

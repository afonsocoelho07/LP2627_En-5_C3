package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Controlador JavaFX da vista de detalhe do levantamento presencial de uma reclamação,
 * apresentando os dados da reclamação, o eventual agendamento associado e o acesso a agendamentos.
 *
 * @author Diogo Cardoso
 */
public class LevantamentoPresencialController {

    private static ReclamacaoDTO reclamacaoSelecionada;

    @FXML
    private Label lblIdReclamacao;

    @FXML
    private Label lblIdObjeto;

    @FXML
    private Label lblEstado;

    @FXML
    private Label lblAgendamentoInfo;

    @FXML
    private Button btnAbrirAgendamentos;

    @FXML
    private Button btnVoltar;

    /**
     * Define a reclamação selecionada para consulta do levantamento presencial.
     *
     * @param reclamacao objeto {@link ReclamacaoDTO} selecionado pelo cliente
     */
    public static void setReclamacaoSelecionada(ReclamacaoDTO reclamacao) {
        reclamacaoSelecionada = reclamacao;
    }

    /**
     * Preenche os dados da reclamação e do agendamento associado.
     */
    @FXML
    private void initialize() {
        if (reclamacaoSelecionada != null) {
            lblIdReclamacao.setText("Reclamação: #" + reclamacaoSelecionada.id());
            lblIdObjeto.setText("Objeto: #" + reclamacaoSelecionada.objetoId());
            lblEstado.setText("Estado atual: " + reclamacaoSelecionada.estado());
            lblAgendamentoInfo.setText(reclamacaoSelecionada.agendamentoId() != null
                    ? "Agendamento associado: #" + reclamacaoSelecionada.agendamentoId()
                    : "Sem agendamento associado. Utilize a secção de agendamentos para marcar.");
        } else {
            lblIdReclamacao.setText("Nenhuma reclamação selecionada.");
        }
    }

    /**
     * Abre a vista de agendamentos do cliente.
     */
    @FXML
    private void onAbrirAgendamentos() {
        Navegacao.abrirVista(btnAbrirAgendamentos, "/views/agendamento/meus_agendamentos.fxml");
    }

    /**
     * Regressa à vista das reclamações do cliente.
     */
    @FXML
    private void onVoltar() {
        Navegacao.abrirVista(btnVoltar, "/views/reclamacao/minhas_reclamacoes.fxml");
    }
}

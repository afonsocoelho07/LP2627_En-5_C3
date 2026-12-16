package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoRequestDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.RecebeObjetoReclamado;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * controlador javafx responsavel pela criacao de uma nova reclamacao de objeto encontrado
 * implementa recebeobjetoreclamado para receber automaticamente o objeto
 * selecionado na vista de objetos disponiveis
 *
 * @author diogo cardoso
 */
public class NovaReclamacaoController implements RecebeObjetoReclamado {

    /** campo do identificador do objeto reclamado */
    @FXML
    private TextField txtObjetoId;

    /** campo dos detalhes da reclamacao */
    @FXML
    private TextArea txtDetalhes;

    /** botao que submete a reclamacao */
    @FXML
    private Button btnSubmeter;

    /** botao que regressa a pagina anterior */
    @FXML
    private Button btnVoltar;

    /** texto que apresenta o resultado do pedido de reclamacao */
    @FXML
    private Label lblMensagem;

    /** servico que comunica com a api */
    private final ApiService apiService = new ApiService();

    /**
     * preenche o identificador do objeto selecionado na vista de objetos disponiveis
     *
     * @param objeto objeto selecionado na tabela
     */
    @Override
    public void definirObjetoReclamado(ObjetoDTO objeto) {
        if (objeto != null && objeto.id() != null && txtObjetoId != null) {
            txtObjetoId.setText(String.valueOf(objeto.id()));
            txtObjetoId.setEditable(false);
        }
    }

    /**
     * valida os campos obrigatorios e submete a reclamacao via post api reclamacoes
     */
    @FXML
    private void onSubmeter() {
        if (btnSubmeter.isDisabled()) return;
        Long utilizadorId = Sessao.getUtilizadorId();
        if (utilizadorId == null || !Perfis.CLIENTE.equals(Sessao.getPerfil())) {
            Alertas.erro("Sessão inválida", "Utilizador não autenticado.");
            return;
        }

        String objetoIdTexto = txtObjetoId.getText() != null ? txtObjetoId.getText().trim() : "";
        String detalhes = txtDetalhes.getText() != null ? txtDetalhes.getText().trim() : "";

        if (objetoIdTexto.isEmpty()) {
            Alertas.erro("Validação", "Indique o ID do objeto encontrado.");
            return;
        }

        long objetoId;
        try {
            objetoId = Long.parseLong(objetoIdTexto);
            if (objetoId <= 0) {
                Alertas.erro("Validação", "O ID do objeto deve ser um número inteiro positivo.");
                return;
            }
        } catch (NumberFormatException ex) {
            Alertas.erro("Validação", "O ID do objeto tem de ser numérico.");
            return;
        }

        if (detalhes.isEmpty()) {
            Alertas.erro("Validação", "Preencha os detalhes/justificação da reclamação.");
            return;
        }

        ReclamacaoRequestDTO pedido = new ReclamacaoRequestDTO(
                utilizadorId,
                objetoId,
                detalhes,
                null,
                null);

        btnSubmeter.setDisable(true);
        btnVoltar.setDisable(true);
        lblMensagem.setText("A submeter reclamação...");

        TarefaApi.executar(
                "criar-reclamacao",
                () -> {
                    if (new ObjetoService().listarDisponiveis().stream()
                            .noneMatch(o -> Long.valueOf(objetoId).equals(o.id()))) {
                        throw new IllegalArgumentException("O objeto não está disponível para reclamação.");
                    }
                    String json = JsonUtil.MAPPER.writeValueAsString(pedido);
                    return apiService.post("/api/reclamacoes", json);
                },
                resposta -> {
                    btnSubmeter.setDisable(false);
                    btnVoltar.setDisable(false);
                    Alertas.info("Reclamação criada", "A reclamação foi submetida com sucesso.");
                    voltarParaLista();
                },
                erro -> {
                    btnSubmeter.setDisable(false);
                    btnVoltar.setDisable(false);
                    lblMensagem.setText("");
                    Alertas.erro("Não foi possível criar a reclamação", erro);
                });
    }

    /**
     * regressa a vista das reclamacoes do cliente
     */
    @FXML
    private void onVoltar() {
        voltarParaLista();
    }

    /** regressa a lista de reclamacoes do cliente */
    private void voltarParaLista() {
        Navegacao.abrirPaginaMenu("Reclamações");
    }
}

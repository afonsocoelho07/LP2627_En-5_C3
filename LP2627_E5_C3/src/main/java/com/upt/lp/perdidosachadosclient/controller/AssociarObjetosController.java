package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.upt.lp.perdidosachadosclient.dto.LocalTrabalhoDTO;
import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.ConversorObjeto;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.TarefaApi;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

/**
 * controller da pagina associar objetos do funcionario
 * associa um objeto perdido a um objeto encontrado em armazem
 */
public class AssociarObjetosController {

    /** lista de objetos perdidos */
    @FXML private ComboBox<ObjetoDTO> comboPerdido;

    /** lista de objetos encontrados */
    @FXML private ComboBox<ObjetoDTO> comboEncontrado;

    /** caixa de informacao com o local de trabalho */
    @FXML private Label info;

    /** botao associar */
    @FXML private Button botaoAssociar;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /** id do objeto escolhido na gestao que pode ser null */
    private Long idPreSelecionado;

    /**
     * dados lidos da api numa unica task
     *
     * @param local local de trabalho do funcionario
     * @param perdidos objetos perdidos sem associacao
     * @param encontrados objetos em armazem do local sem associacao
     */
    private record Dados(LocalTrabalhoDTO local,
            List<ObjetoDTO> perdidos, List<ObjetoDTO> encontrados) {
    }

    /**
     * chamado pelo javafx depois de carregar o fxml
     */
    @FXML
    private void initialize() {

        // define o texto mostrado nas listas
        comboPerdido.setConverter(new ConversorObjeto());
        comboEncontrado.setConverter(new ConversorObjeto());

        carregarDados();
    }

    /**
     * recebe o objeto selecionado na gestao de objetos
     *
     * @param objeto objeto selecionado ou null
     */
    public void preSelecionar(ObjetoDTO objeto) {
        idPreSelecionado = (objeto == null) ? null : objeto.id();
        aplicarPreSelecao();
    }

    /**
     * le o local de trabalho e os objetos numa task
     */
    private void carregarDados() {

        Long funcionarioId = Sessao.getUtilizadorId();

        TarefaApi.executar("carregar-associacao",
                () -> {
                    LocalTrabalhoDTO local =
                            objetoService.obterLocalTrabalho(funcionarioId);

                    Long localId = local.localTrabalhoId();

                    // a api so aceita perdidos no estado perdido e sem associacao
                    // a api compara o estado exatamente por isso usa equals
                    List<ObjetoDTO> perdidos = objetoService
                            .listarPorEstado("Perdido").stream()
                            .filter(o -> "Perdido".equals(o.estado()))
                            .filter(o -> o.objetoAssociadoId() == null)
                            .toList();

                    // a api so aceita encontrados em armazem sem associacao
                    // e do local de trabalho do funcionario
                    // sem local de trabalho a lista fica vazia
                    // dois locais nulos nunca contam como o mesmo local
                    List<ObjetoDTO> encontrados = objetoService
                            .listarPorEstado("Em Armazém").stream()
                            .filter(o -> localId != null)
                            .filter(o -> "Em Armazém".equals(o.estado()))
                            .filter(o -> o.objetoAssociadoId() == null)
                            .filter(o -> localId.equals(o.localRecolhaId()))
                            .toList();

                    return new Dados(local, perdidos, encontrados);
                },
                dados -> {
                    // preenche as listas
                    comboPerdido.getItems().setAll(dados.perdidos());
                    comboEncontrado.getItems().setAll(dados.encontrados());

                    // sem local de trabalho nao pode associar
                    if (dados.local().localTrabalhoId() == null) {
                        info.setText("O funcionário não tem local de trabalho "
                                + "atribuído. Contacte o administrador.");
                        botaoAssociar.setDisable(true);
                        return;
                    }

                    info.setText("O objeto encontrado deve pertencer ao local "
                            + "de trabalho do funcionário. Ambos devem estar "
                            + "sem associação.");
                    botaoAssociar.setDisable(false);
                    aplicarPreSelecao();
                },
                erro -> {
                    info.setText("Não foi possível carregar os objetos.");
                    Alertas.erro("Não foi possível carregar os objetos", erro);
                });
    }

    /**
     * seleciona nas listas o objeto escolhido na gestao
     */
    private void aplicarPreSelecao() {

        if (idPreSelecionado == null) {
            return;
        }

        // procura o objeto na lista de perdidos
        for (ObjetoDTO o : comboPerdido.getItems()) {
            if (o.id().equals(idPreSelecionado)) {
                comboPerdido.setValue(o);
            }
        }

        // procura o objeto na lista de encontrados
        for (ObjetoDTO o : comboEncontrado.getItems()) {
            if (o.id().equals(idPreSelecionado)) {
                comboEncontrado.setValue(o);
            }
        }
    }

    /**
     * chamado ao carregar em associar
     * envia o pedido de associacao a api
     */
    @FXML
    private void onAssociar() {

        ObjetoDTO perdido = comboPerdido.getValue();
        ObjetoDTO encontrado = comboEncontrado.getValue();

        // os dois objetos sao obrigatorios
        if (perdido == null || encontrado == null) {
            Alertas.erro("Seleção incompleta",
                    "Selecione o objeto perdido e o objeto encontrado.");
            return;
        }

        Long funcionarioId = Sessao.getUtilizadorId();

        botaoAssociar.setDisable(true);

        TarefaApi.executar("associar-objetos",
                () -> objetoService.associar(
                        perdido.id(), encontrado.id(), funcionarioId),
                resultado -> {
                    // mostra o novo estado devolvido pela api
                    Alertas.info("Objetos associados",
                            "Objeto " + resultado.id() + " associado ao objeto "
                            + resultado.objetoAssociadoId()
                            + ". Estado: " + resultado.estado());
                    voltar();
                },
                erro -> {
                    botaoAssociar.setDisable(false);
                    Alertas.erro("Não foi possível associar os objetos", erro);
                });
    }

    /**
     * chamado ao carregar em cancelar
     */
    @FXML
    private void onCancelar() {
        voltar();
    }

    /**
     * volta a gestao de objetos
     */
    private void voltar() {
        try {
            Navegacao.carregarConteudo("/views/objetos/gestao-objetos.fxml");
        } catch (Exception e) {
            Alertas.erro("Não foi possível voltar à gestão de objetos", e);
        }
    }
}

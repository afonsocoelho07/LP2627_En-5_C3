package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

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
import javafx.scene.control.TextField;

/**
 * controller da pagina operacoes sobre objetos do funcionario
 * desassociar arquivar e definir o destino final
 * as listas seguem as condicoes verificadas pelo objetoservice da api
 */
public class OperacoesObjetosController {

    /** texto com o local de trabalho */
    @FXML private Label labelLocal;

    /** lista de objetos que podem ser desassociados */
    @FXML private ComboBox<ObjetoDTO> comboDesassociar;

    /** lista de objetos que podem ser arquivados */
    @FXML private ComboBox<ObjetoDTO> comboArquivar;

    /** campo com o objeto escolhido para o destino final */
    @FXML private TextField campoDestino;

    /** botao desassociar */
    @FXML private Button botaoDesassociar;

    /** botao arquivar */
    @FXML private Button botaoArquivar;

    /** botao confirmar destino final */
    @FXML private Button botaoDestino;

    /** servico dos pedidos de objetos */
    private final ObjetoService objetoService = new ObjetoService();

    /** objeto selecionado na gestao que pode ser null */
    private ObjetoDTO selecionado;

    /** indica se o funcionario tem local de trabalho atribuido */
    private boolean temLocal;

    /** indica se existe um pedido a api em curso */
    private boolean ocupado;

    /**
     * dados lidos da api numa unica task
     *
     * @param local local de trabalho do funcionario
     * @param associados objetos que podem ser desassociados
     * @param concluidos objetos que podem ser arquivados
     * @param porId todos os objetos lidos organizados por id
     */
    private record Dados(LocalTrabalhoDTO local,
            List<ObjetoDTO> associados, List<ObjetoDTO> concluidos,
            Map<Long, ObjetoDTO> porId) {
    }

    /**
     * chamado pelo javafx depois de carregar o fxml
     */
    @FXML
    private void initialize() {

        // define o texto mostrado nas listas
        comboDesassociar.setConverter(new ConversorObjeto());
        comboArquivar.setConverter(new ConversorObjeto());

        definirObjetoSelecionado(null);
        carregarDados();
    }

    /**
     * recebe o objeto selecionado na gestao de objetos
     *
     * @param objeto objeto selecionado ou null
     */
    public void definirObjetoSelecionado(ObjetoDTO objeto) {

        selecionado = objeto;

        mostrarDestino();
        aplicarPreSelecao();
    }

    /**
     * indica se o estado permite doar ou eliminar
     * estados aceites pelo objetoservice da api ao doar ou eliminar
     *
     * @param objeto objeto a verificar
     * @return verdadeiro se o estado permitir o destino final
     */
    public static boolean permiteDestinoFinal(ObjetoDTO objeto) {
        return objeto != null
                && ("Em Armazém".equals(objeto.estado())
                        || "Expirado (No Armazém)".equals(objeto.estado()));
    }

    /**
     * mostra o objeto do destino final e ativa o botao so quando permitido
     */
    private void mostrarDestino() {

        if (selecionado == null) {
            campoDestino.setText("Nenhum objeto selecionado");
        } else if (permiteDestinoFinal(selecionado)) {
            campoDestino.setText(selecionado.descricao()
                    + " (" + selecionado.estado() + ")");
        } else {
            // o estado atual nao permite doar ou eliminar
            campoDestino.setText(selecionado.descricao()
                    + " (" + selecionado.estado()
                    + ") — estado não permite doar ou eliminar");
        }

        atualizarBotoes();
    }

    /**
     * ativa ou desativa os tres botoes num unico sitio
     * durante um pedido todos ficam desativados
     * desassociar e arquivar precisam de local de trabalho
     * o destino final precisa de um estado aceite pela api
     */
    private void atualizarBotoes() {
        botaoDesassociar.setDisable(ocupado || !temLocal);
        botaoArquivar.setDisable(ocupado || !temLocal);
        botaoDestino.setDisable(ocupado || !permiteDestinoFinal(selecionado));
    }

    /**
     * marca o inicio ou o fim de um pedido a api
     *
     * @param valor verdadeiro no inicio e falso no fim
     */
    private void definirOcupado(boolean valor) {
        ocupado = valor;
        atualizarBotoes();
    }

    /**
     * le o local de trabalho e os objetos numa task
     * e chamado ao abrir a pagina e depois de cada operacao
     */
    private void carregarDados() {

        Long funcionarioId = Sessao.getUtilizadorId();

        // os botoes ficam desativados enquanto os dados sao carregados
        definirOcupado(true);

        TarefaApi.executar("carregar-operacoes",
                () -> {
                    LocalTrabalhoDTO local =
                            objetoService.obterLocalTrabalho(funcionarioId);

                    List<ObjetoDTO> todos = objetoService.listarTodos();

                    // mapa id objeto para encontrar o objeto associado
                    Map<Long, ObjetoDTO> porId = todos.stream()
                            .collect(Collectors.toMap(
                                    ObjetoDTO::id, Function.identity()));

                    Long localId = local.localTrabalhoId();

                    // condicoes verificadas pela api ao desassociar
                    // o perdido esta autorizado para levantamento
                    // o encontrado esta arquivado correspondido
                    // a associacao e reciproca e o local e o do funcionario
                    List<ObjetoDTO> associados = todos.stream()
                            .filter(o -> localId != null)
                            .filter(o -> "Autorizado para Levantamento".equals(o.estado()))
                            .filter(o -> o.objetoAssociadoId() != null)
                            .filter(o -> {
                                ObjetoDTO achado = porId.get(o.objetoAssociadoId());
                                return achado != null
                                        && Objects.equals(achado.objetoAssociadoId(), o.id())
                                        && "Arquivado (Correspondido)".equals(achado.estado());
                            })
                            .filter(o -> localId.equals(o.localRecolhaId()))
                            .toList();

                    // condicoes usadas ao arquivar
                    // apenas objetos concluidos do local do funcionario
                    // o estado e comparado exatamente como a api o atribui
                    List<ObjetoDTO> concluidos = todos.stream()
                            .filter(o -> localId != null)
                            .filter(o -> "Concluído".equals(o.estado()))
                            .filter(o -> localId.equals(o.localRecolhaId()))
                            .toList();

                    // o mapa segue para a thread do javafx
                    // o objeto selecionado so e procurado quando o pedido termina
                    return new Dados(local, associados, concluidos, porId);
                },
                dados -> {
                    // limpa as escolhas anteriores e preenche as listas
                    comboDesassociar.setValue(null);
                    comboArquivar.setValue(null);
                    comboDesassociar.getItems().setAll(dados.associados());
                    comboArquivar.getItems().setAll(dados.concluidos());

                    temLocal = dados.local().localTrabalhoId() != null;

                    // sem local de trabalho as operacoes ficam desativadas
                    if (!temLocal) {
                        labelLocal.setText("O funcionário não tem local de "
                                + "trabalho atribuído. Contacte o administrador.");
                    } else {
                        labelLocal.setText(
                                "As ações dependem do estado e das regras da API.");
                    }

                    // o objeto pode ter sido recebido depois de o pedido comecar
                    // por isso o id e lido do objeto selecionado neste momento
                    // e o objeto e substituido pelos dados atuais da api
                    if (selecionado != null) {
                        selecionado = dados.porId().get(selecionado.id());
                        mostrarDestino();
                    }

                    aplicarPreSelecao();

                    // fim do pedido repoe os botoes
                    definirOcupado(false);
                },
                erro -> {
                    // sem dados confirmados desassociar e arquivar ficam desativados
                    temLocal = false;
                    labelLocal.setText("Não foi possível carregar os objetos.");
                    definirOcupado(false);
                    Alertas.erro("Não foi possível carregar os objetos", erro);
                });
    }

    /**
     * seleciona nas listas o objeto escolhido na gestao
     */
    private void aplicarPreSelecao() {

        if (selecionado == null) {
            return;
        }

        // procura o objeto na lista desassociar
        for (ObjetoDTO o : comboDesassociar.getItems()) {
            if (o.id().equals(selecionado.id())) {
                comboDesassociar.setValue(o);
            }
        }

        // procura o objeto na lista arquivar
        for (ObjetoDTO o : comboArquivar.getItems()) {
            if (o.id().equals(selecionado.id())) {
                comboArquivar.setValue(o);
            }
        }
    }

    /**
     * chamado ao carregar em desassociar
     * pede confirmacao e envia o pedido delete
     */
    @FXML
    private void onDesassociar() {

        // sem local de trabalho ou com um pedido em curso nao avanca
        if (!temLocal || ocupado) {
            return;
        }

        ObjetoDTO objeto = comboDesassociar.getValue();

        if (objeto == null) {
            Alertas.erro("Seleção em falta", "Selecione o objeto a desassociar.");
            return;
        }

        // operacao destrutiva pede confirmacao
        if (!Alertas.confirmar("Desassociar o objeto " + objeto.id() + "?",
                "A ligação ao objeto " + objeto.objetoAssociadoId()
                + " será removida.")) {
            return;
        }

        Long funcionarioId = Sessao.getUtilizadorId();

        // bloqueia todas as operacoes durante o pedido
        definirOcupado(true);

        TarefaApi.executar("desassociar-objetos",
                () -> objetoService.desassociar(objeto.id(), funcionarioId),
                resultado -> {
                    Alertas.info("Objetos desassociados",
                            "Objeto " + resultado.id() + " com o estado: "
                            + resultado.estado());

                    // atualiza as listas o selecionado e os botoes
                    carregarDados();
                },
                erro -> {
                    definirOcupado(false);
                    Alertas.erro("Não foi possível desassociar", erro);
                });
    }

    /**
     * chamado ao carregar em arquivar
     * pede confirmacao e envia o pedido put
     */
    @FXML
    private void onArquivar() {

        // sem local de trabalho ou com um pedido em curso nao avanca
        if (!temLocal || ocupado) {
            return;
        }

        ObjetoDTO objeto = comboArquivar.getValue();

        if (objeto == null) {
            Alertas.erro("Seleção em falta", "Selecione o objeto a arquivar.");
            return;
        }

        // pede confirmacao antes de arquivar
        if (!Alertas.confirmar("Arquivar o objeto " + objeto.id() + "?",
                "O estado passa a Arquivado e o processo fica no histórico.")) {
            return;
        }

        Long funcionarioId = Sessao.getUtilizadorId();

        // bloqueia todas as operacoes durante o pedido
        definirOcupado(true);

        TarefaApi.executar("arquivar-objeto",
                () -> objetoService.arquivar(objeto.id(), funcionarioId),
                resultado -> {
                    Alertas.info("Objeto arquivado",
                            "Objeto " + resultado.id() + " com o estado: "
                            + resultado.estado());

                    // atualiza as listas o selecionado e os botoes
                    carregarDados();
                },
                erro -> {
                    definirOcupado(false);
                    Alertas.erro("Não foi possível arquivar", erro);
                });
    }

    /**
     * chamado ao carregar em confirmar destino final
     * usa a operacao conjunta doado eliminado da api
     */
    @FXML
    private void onDestinoFinal() {

        // so avanca com um objeto num estado aceite pela api e sem pedido em curso
        if (!permiteDestinoFinal(selecionado) || ocupado) {
            return;
        }

        // operacao destrutiva pede confirmacao
        if (!Alertas.confirmar(
                "Confirmar destino final do objeto " + selecionado.id() + "?",
                "O estado passa a Doado/Eliminado. Esta operação não pode "
                + "ser revertida a partir da interface.")) {
            return;
        }

        Long objetoId = selecionado.id();
        Long funcionarioId = Sessao.getUtilizadorId();

        // bloqueia todas as operacoes durante o pedido
        definirOcupado(true);

        TarefaApi.executar("destino-final",
                () -> objetoService.definirDestinoFinal(objetoId, funcionarioId),
                resultado -> {
                    Alertas.info("Destino final registado",
                            "Objeto " + resultado.id() + " com o estado: "
                            + resultado.estado());

                    // volta a gestao que mostra a tabela atualizada
                    onVoltar();
                },
                erro -> {
                    definirOcupado(false);
                    Alertas.erro("Não foi possível registar o destino final", erro);
                });
    }

    /**
     * volta a gestao de objetos
     */
    @FXML
    private void onVoltar() {
        try {
            Navegacao.carregarConteudo("/views/objetos/gestao-objetos.fxml");
        } catch (Exception e) {
            Alertas.erro("Não foi possível voltar à gestão de objetos", e);
        }
    }
}

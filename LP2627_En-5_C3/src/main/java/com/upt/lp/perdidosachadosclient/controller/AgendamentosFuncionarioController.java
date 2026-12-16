package com.upt.lp.perdidosachadosclient.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.AgendamentoDTO;
import com.upt.lp.perdidosachadosclient.dto.LocalTrabalhoDTO;
import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.service.ObjetoService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Perfis;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * controla a consulta e a conclusao dos agendamentos pelo funcionario
 */
public class AgendamentosFuncionarioController {

    @FXML private DatePicker dataInicio;
    @FXML private TextField horaInicio;
    @FXML private DatePicker dataFim;
    @FXML private TextField horaFim;
    @FXML private TableView<AgendamentoDTO> tabelaAgendamentos;
    @FXML private TableColumn<AgendamentoDTO, Long> colunaId;
    @FXML private TableColumn<AgendamentoDTO, String> colunaDataHora;
    @FXML private TableColumn<AgendamentoDTO, String> colunaObjeto;
    @FXML private TableColumn<AgendamentoDTO, String> colunaCliente;
    @FXML private Label mensagem;
    @FXML private Button botaoPesquisar;
    @FXML private Button botaoFuturos;
    @FXML private Button botaoExpirados;
    @FXML private Button botaoAtualizar;
    @FXML private Button botaoConcluir;

    private final ApiService apiService = new ApiService();

    /** servico dos objetos usado para ler o local de trabalho atual */
    private final ObjetoService objetoService = new ObjetoService();

    /** indica se existe um pedido a api em curso */
    private boolean ocupado;

    /** indica se o funcionario tem local de trabalho atribuido */
    private boolean temLocal;

    /**
     * dados lidos da api numa unica task
     *
     * @param local local de trabalho atual do funcionario
     * @param agendamentos agendamentos do local ou lista vazia sem local
     */
    private record Dados(LocalTrabalhoDTO local, List<AgendamentoDTO> agendamentos) { }
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private String ultimoEndpoint;
    private String ultimaDescricao;

    /**
     * inicializa os componentes e os dados da pagina
     */
    @FXML
    private void initialize() {
        colunaId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colunaDataHora.setCellValueFactory(c -> new SimpleObjectProperty<>(
                c.getValue().dataHora() == null ? "—" : c.getValue().dataHora().format(FORMATO)));
        colunaObjeto.setCellValueFactory(c -> new SimpleObjectProperty<>(texto(c.getValue().objetoDescricao())));
        colunaCliente.setCellValueFactory(c -> new SimpleObjectProperty<>(texto(c.getValue().utilizadorNome())));

        LocalDate hoje = LocalDate.now();
        dataInicio.setValue(hoje);
        dataFim.setValue(YearMonth.from(hoje).atEndOfMonth());
        horaInicio.setText("00:00");
        horaFim.setText("23:59");

        // concluir fica desativado ate o local de trabalho ser confirmado
        atualizarBotoes();

        if (!Perfis.FUNCIONARIO.equals(Sessao.getPerfil())) {
            mensagem.setText("Esta área está reservada a funcionários autenticados.");
            tabelaAgendamentos.setDisable(true);
            return;
        }
        pesquisarIntervalo();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onPesquisarIntervalo() {
        pesquisarIntervalo();
    }

    /**
     * consulta os agendamentos dentro do intervalo indicado
     */
    private void pesquisarIntervalo() {
        if (dataInicio.getValue() == null || dataFim.getValue() == null) {
            mensagem.setText("Selecione as datas de início e fim.");
            return;
        }

        LocalDateTime inicio;
        LocalDateTime fim;
        try {
            inicio = LocalDateTime.of(dataInicio.getValue(), LocalTime.parse(valor(horaInicio)));
            fim = LocalDateTime.of(dataFim.getValue(), LocalTime.parse(valor(horaFim)));
        } catch (Exception e) {
            mensagem.setText("As horas devem respeitar o formato HH:mm.");
            return;
        }
        if (fim.isBefore(inicio)) {
            mensagem.setText("A data/hora final não pode ser anterior ao início.");
            return;
        }

        String endpoint = "/api/agendamentos/intervalo?inicio="
                + codificarParametro(inicio.toString())
                + "&fim=" + codificarParametro(fim.toString());
        consultar(endpoint, "intervalo selecionado");
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onFuturos() {
        consultar("/api/agendamentos/futuros", "agendamentos futuros");
    }

    /**
     * ativa ou desativa os botoes que fazem pedidos a api
     * durante um pedido ficam todos desativados
     * concluir levantamento precisa de local de trabalho
     */
    private void atualizarBotoes() {
        botaoPesquisar.setDisable(ocupado);
        botaoFuturos.setDisable(ocupado);
        botaoExpirados.setDisable(ocupado);
        botaoAtualizar.setDisable(ocupado);
        botaoConcluir.setDisable(ocupado || !temLocal);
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
     * consulta os agendamentos atraves do endpoint indicado
     * o local de trabalho e lido da api em cada consulta
     * assim uma alteracao feita pelo administrador e logo usada
     */
    private void consultar(String endpoint, String descricao) {
        // nao inicia um segundo pedido enquanto outro decorre
        if (ocupado) return;

        ultimoEndpoint = endpoint;
        ultimaDescricao = descricao;
        mensagem.setText("A consultar " + descricao + "...");

        Long funcionarioId = Sessao.getUtilizadorId();
        definirOcupado(true);

        Task<Dados> task = new Task<>() {
            /**
             * executa a operacao de comunicacao com a api
             */
            @Override
            protected Dados call() throws Exception {
                // local de trabalho atual pedido get api utilizadores id
                LocalTrabalhoDTO local = objetoService.obterLocalTrabalho(funcionarioId);
                Long localId = local.localTrabalhoId();

                // sem local de trabalho nao ha agendamentos para mostrar
                if (localId == null) {
                    return new Dados(local, List.of());
                }

                String jsonAgendamentos = apiService.get(endpoint);
                String jsonObjetos = apiService.get("/api/objetos");
                List<AgendamentoDTO> agendamentos = JsonUtil.MAPPER.readValue(
                        jsonAgendamentos, new TypeReference<List<AgendamentoDTO>>() { });
                List<ObjetoDTO> objetos = JsonUtil.MAPPER.readValue(
                        jsonObjetos, new TypeReference<List<ObjetoDTO>>() { });

                Map<Long, ObjetoDTO> porId = objetos.stream()
                        .filter(o -> o.id() != null)
                        .collect(Collectors.toMap(ObjetoDTO::id, Function.identity(), (a, b) -> a));

                // agendamentodto nao contem localrecolhaid consulta-se o objeto relacionado
                List<AgendamentoDTO> doLocal = agendamentos.stream()
                        .filter(a -> {
                            ObjetoDTO objeto = porId.get(a.objetoId());
                            return objeto != null && Objects.equals(objeto.localRecolhaId(), localId);
                        })
                        .toList();
                return new Dados(local, doLocal);
            }
        };

        task.setOnSucceeded(event -> {
            Dados dados = task.getValue();
            temLocal = dados.local().localTrabalhoId() != null;
            tabelaAgendamentos.getItems().setAll(dados.agendamentos());

            // sem local de trabalho nao e possivel concluir levantamentos
            if (!temLocal) {
                mensagem.setText("A tua conta não tem um edifício atribuído. Contacta o administrador.");
            } else {
                String nomeLocal = dados.local().nomeLocalTrabalho() == null
                        ? String.valueOf(dados.local().localTrabalhoId())
                        : dados.local().nomeLocalTrabalho();
                mensagem.setText("Agendamentos do edifício " + nomeLocal + " neste "
                        + descricao + ": " + dados.agendamentos().size());
            }
            definirOcupado(false);
        });
        task.setOnFailed(event -> {
            // sem dados confirmados o levantamento fica desativado
            temLocal = false;
            tabelaAgendamentos.getItems().clear();
            definirOcupado(false);
            mostrarErro("Não foi possível consultar os agendamentos", task.getException());
        });
        Thread worker = new Thread(task, "consultar-agendamentos-funcionario");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onVerificarExpirados() {
        if (ocupado) return;
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Verificar agendamentos expirados");
        confirmacao.setHeaderText("Executar processamento de agendamentos expirados?");
        confirmacao.setContentText("A API processa todos os agendamentos expirados do sistema, não apenas os deste edifício. "
                + "Os objetos afetados regressam ao estado de armazenamento definido pela API.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        mensagem.setText("A verificar agendamentos expirados em todo o sistema...");
        definirOcupado(true);
        Task<Integer> task = new Task<>() {
            /**
             * executa a operacao de comunicacao com a api
             */
            @Override
            protected Integer call() throws Exception {
                String resposta = apiService.post("/api/agendamentos/expirados", null);
                return Integer.parseInt(resposta.trim());
            }
        };
        task.setOnSucceeded(event -> {
            // a tabela e atualizada com um novo pedido
            definirOcupado(false);
            Alert resultado = new Alert(Alert.AlertType.INFORMATION);
            resultado.setHeaderText("Verificação concluída");
            resultado.setContentText("Agendamentos expirados processados: " + task.getValue());
            resultado.showAndWait();
            if (ultimoEndpoint != null) consultar(ultimoEndpoint, ultimaDescricao);
            else pesquisarIntervalo();
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("Não foi possível processar agendamentos expirados", task.getException());
        });
        Thread worker = new Thread(task, "processar-agendamentos-expirados");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onAtualizar() {
        if (ultimoEndpoint != null) consultar(ultimoEndpoint, ultimaDescricao);
        else pesquisarIntervalo();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onConcluirLevantamento() {
        // sem local de trabalho ou com um pedido em curso nao avanca
        if (ocupado || !temLocal) return;
        AgendamentoDTO selecionado = tabelaAgendamentos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mensagem.setText("Selecione um agendamento da tabela.");
            return;
        }
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setHeaderText("Concluir levantamento " + selecionado.id() + "?");
        confirmacao.setContentText("A API verifica se o teu edifício corresponde ao local de recolha. "
                + "O objeto passa a Concluído e o agendamento é removido.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        mensagem.setText("A confirmar levantamento...");
        Long funcionarioId = Sessao.getUtilizadorId();
        definirOcupado(true);
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                apiService.put("/api/agendamentos/" + selecionado.id()
                        + "/concluir?funcionarioId=" + funcionarioId, null);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            // a tabela e atualizada com um novo pedido
            definirOcupado(false);
            mensagem.setText("Levantamento concluído com sucesso.");
            onAtualizar();
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("Não foi possível concluir o levantamento", task.getException());
        });
        Thread worker = new Thread(task, "concluir-levantamento");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * obtem um valor textual seguro para apresentacao ou validacao
     */
    private String valor(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    /**
     * obtem um valor textual seguro para apresentacao ou validacao
     */
    private String texto(String valor) { return valor == null ? "—" : valor; }

    /**
     * apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String titulo, Throwable erro) {
        mensagem.setText(erro == null ? titulo : Alertas.mensagem(erro));
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(titulo);
        alert.setContentText(erro == null ? "Erro inesperado." : Alertas.mensagem(erro));
        alert.showAndWait();
    }

    /**
     * codifica um valor para utilizacao num parametro de endereco
     */
    private String codificarParametro(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}

package com.upt.lp.perdidosachadosclient.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.AgendamentoDTO;
import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * controla a consulta e a gestao dos agendamentos do cliente
 */
public class AgendamentosClienteController {

    /** tabela que apresenta os agendamentos */
    @FXML private TableView<AgendamentoDTO> tabelaAgendamentos;
    /** coluna do identificador */
    @FXML private TableColumn<AgendamentoDTO, Long> colunaId;
    /** coluna da data e hora do agendamento */
    @FXML private TableColumn<AgendamentoDTO, String> colunaDataHora;
    /** coluna do objeto do agendamento */
    @FXML private TableColumn<AgendamentoDTO, String> colunaObjeto;
    /** coluna do local */
    @FXML private TableColumn<AgendamentoDTO, String> colunaLocal;
    /** seletor dos objetos que podem ser levantados */
    @FXML private ComboBox<ObjetoDTO> objetoDisponivel;
    /** campo da data do novo agendamento */
    @FXML private DatePicker dataNova;
    /** campo da hora do novo agendamento */
    @FXML private TextField horaNova;
    /** campo da nova data do agendamento selecionado */
    @FXML private DatePicker dataReagendar;
    /** campo da nova hora do agendamento selecionado */
    @FXML private TextField horaReagendar;
    /** texto que apresenta as mensagens da operacao */
    @FXML private Label mensagem;
    /** botao que atualiza os dados da pagina */
    @FXML private Button botaoAtualizar;
    /** botao que cria um agendamento */
    @FXML private Button botaoCriarAgendamento;
    /** botao que altera a data e hora do agendamento */
    @FXML private Button botaoReagendar;
    /** botao que cancela o agendamento */
    @FXML private Button botaoCancelarAgendamento;

    /** servico que comunica com a api */
    private final ApiService apiService = new ApiService();

    /** indica se existe um pedido a api em curso */
    private boolean ocupado;
    /** formato da data e hora apresentada na tabela */
    private static final DateTimeFormatter FORMATO_TABELA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * dados lidos da api numa unica task
     *
     * @param meusAgendamentos lista dos agendamentos do cliente
     * @param objetosElegiveis lista dos objetos autorizados
     */
    private record Dados(List<AgendamentoDTO> meusAgendamentos, List<ObjetoDTO> objetosElegiveis) { }

    /**
     * inicializa os componentes e os dados da pagina
     */
    @FXML
    private void initialize() {
        colunaId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colunaDataHora.setCellValueFactory(c -> new SimpleObjectProperty<>(formatar(c.getValue().dataHora())));
        colunaObjeto.setCellValueFactory(c -> new SimpleObjectProperty<>(texto(c.getValue().objetoDescricao())));
        colunaLocal.setCellValueFactory(c -> new SimpleObjectProperty<>(texto(c.getValue().localRecolha())));
        objetoDisponivel.setConverter(new StringConverter<>() {
            /**
             * apresenta a descricao do objeto selecionado
             *
             * @param objeto objeto que sera apresentado
             * @return descricao do objeto ou indicacao para selecionar
             */
            @Override public String toString(ObjetoDTO objeto) { return objeto == null ? "Selecionar objeto autorizado" : objeto.descricao(); }
            /**
             * nao converte texto livre em registos do seletor
             *
             * @param value texto recebido
             * @return nulo porque a conversao nao e utilizada
             */
            @Override public ObjetoDTO fromString(String value) { return null; }
        });
        tabelaAgendamentos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, atual) -> preencherReagendamento(atual));
        horaNova.setText("14:00");
        horaReagendar.setText("14:00");
        dataNova.setValue(LocalDate.now().plusDays(1));
        dataReagendar.setValue(LocalDate.now().plusDays(1));
        carregarDados();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onAtualizar() {
        carregarDados();
    }

    /**
     * ativa ou desativa os botoes que fazem pedidos a api
     * durante um pedido ficam todos desativados
     *
     * @param valor verdadeiro no inicio do pedido e falso no fim
     */
    private void definirOcupado(boolean valor) {
        ocupado = valor;
        botaoAtualizar.setDisable(valor);
        botaoCriarAgendamento.setDisable(valor);
        botaoReagendar.setDisable(valor);
        botaoCancelarAgendamento.setDisable(valor);
    }

    /**
     * obtem os dados necessarios atraves da api
     */
    private void carregarDados() {
        // nao inicia um segundo pedido enquanto outro decorre
        if (ocupado) return;
        Long utilizadorId = Sessao.getUtilizadorId();
        if (utilizadorId == null) {
            mensagem.setText("Não existe uma sessão ativa.");
            return;
        }
        mensagem.setText("A consultar os teus agendamentos e objetos autorizados...");
        definirOcupado(true);

        Task<Dados> task = new Task<>() {
            /**
             * executa a operacao de comunicacao com a api
             *
             * @return dados consultados na api
             * @throws Exception quando o pedido falha
             */
            @Override
            protected Dados call() throws Exception {
                String jsonMeus = apiService.get("/api/agendamentos/utilizador/" + utilizadorId);
                String jsonReclamacoes = apiService.get("/api/reclamacoes");
                // a componente 2 disponibiliza objetos do proprio utilizador por este endpoint
                String jsonObjetos = apiService.get("/api/objetos/utilizador/" + utilizadorId);

                List<AgendamentoDTO> meus = JsonUtil.MAPPER.readValue(
                        jsonMeus, new TypeReference<List<AgendamentoDTO>>() { });
                List<ReclamacaoDTO> reclamacoes = JsonUtil.MAPPER.readValue(
                        jsonReclamacoes, new TypeReference<List<ReclamacaoDTO>>() { });
                List<ObjetoDTO> objetos = JsonUtil.MAPPER.readValue(
                        jsonObjetos, new TypeReference<List<ObjetoDTO>>() { });

                // a api nao tem um endpoint de reclamacoes por cliente filtramos pelo id da sessao
                Set<Long> objetosComReclamacaoPresencialAprovada = reclamacoes.stream()
                        .filter(r -> Objects.equals(r.utilizadorId(), utilizadorId))
                        .filter(r -> "APROVADA".equalsIgnoreCase(texto(r.estado())))
                        .filter(r -> "PRESENCIAL".equalsIgnoreCase(texto(r.tipoLevantamento())))
                        .map(ReclamacaoDTO::objetoId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                Set<Long> objetosJaAgendadosPeloCliente = meus.stream()
                        .map(AgendamentoDTO::objetoId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());

                // a escolha presencial atribui o objeto ao cliente e muda o seu estado
                // a api tambem rejeita um segundo agendamento para o mesmo objeto
                List<ObjetoDTO> elegiveis = objetos.stream()
                        .filter(o -> o.id() != null && objetosComReclamacaoPresencialAprovada.contains(o.id()))
                        .filter(o -> "Autorizado para Levantamento".equalsIgnoreCase(texto(o.estado())))
                        .filter(o -> !objetosJaAgendadosPeloCliente.contains(o.id()))
                        .toList();

                List<AgendamentoDTO> apenasMeus = meus.stream()
                        .filter(a -> Objects.equals(a.utilizadorId(), utilizadorId))
                        .toList();
                return new Dados(apenasMeus, elegiveis);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            tabelaAgendamentos.getItems().setAll(task.getValue().meusAgendamentos());
            objetoDisponivel.getItems().setAll(task.getValue().objetosElegiveis());
            mensagem.setText("Agendamentos: " + task.getValue().meusAgendamentos().size()
                    + " | Objetos elegíveis para levantamento presencial: " + task.getValue().objetosElegiveis().size());
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("Não foi possível consultar os agendamentos", task.getException());
        });
        Thread worker = new Thread(task, "consultar-agendamentos-cliente");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onCriarAgendamento() {
        ObjetoDTO objeto = objetoDisponivel.getValue();
        if (objeto == null) {
            mensagem.setText("Selecione um objeto com reclamação aprovada para levantamento presencial.");
            return;
        }
        LocalDateTime dataHora;
        try {
            dataHora = obterDataHora(dataNova, horaNova);
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
            return;
        }
        if (!dataHora.isAfter(LocalDateTime.now())) {
            mensagem.setText("A data e hora têm de ser futuras.");
            return;
        }

        Long utilizadorId = Sessao.getUtilizadorId();
        String dataCodificada = codificarParametro(dataHora.toString());
        String caminho = "/api/agendamentos?objetoId=" + objeto.id()
                + "&utilizadorId=" + utilizadorId + "&dataHora=" + dataCodificada;

        executarOperacao("A criar agendamento...", "Agendamento criado com sucesso.", () -> {
            apiService.post(caminho, null);
            return null;
        });
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onReagendar() {
        AgendamentoDTO selecionado = tabelaAgendamentos.getSelectionModel().getSelectedItem();
        if (selecionado == null || !Objects.equals(selecionado.utilizadorId(), Sessao.getUtilizadorId())) {
            mensagem.setText("Selecione um dos seus agendamentos.");
            return;
        }
        LocalDateTime novaDataHora;
        try {
            novaDataHora = obterDataHora(dataReagendar, horaReagendar);
        } catch (IllegalArgumentException e) {
            mensagem.setText(e.getMessage());
            return;
        }
        if (!novaDataHora.isAfter(LocalDateTime.now())) {
            mensagem.setText("A nova data e hora têm de ser futuras.");
            return;
        }

        String dataCodificada = codificarParametro(novaDataHora.toString());
        String caminho = "/api/agendamentos/" + selecionado.id() + "?novaDataHora=" + dataCodificada;
        executarOperacao("A reagendar...", "Agendamento atualizado com sucesso.", () -> {
            apiService.put(caminho, null);
            return null;
        });
    }

    /**
     * trata a acao solicitada pelo utilizador
     */
    @FXML
    private void onCancelarAgendamento() {
        AgendamentoDTO selecionado = tabelaAgendamentos.getSelectionModel().getSelectedItem();
        if (selecionado == null || !Objects.equals(selecionado.utilizadorId(), Sessao.getUtilizadorId())) {
            mensagem.setText("Selecione um dos seus agendamentos.");
            return;
        }
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setHeaderText("Cancelar agendamento " + selecionado.id() + "?");
        confirmacao.setContentText("O agendamento será removido e o estado do objeto será reposto pela API.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        executarOperacao("A cancelar agendamento...", "Agendamento cancelado com sucesso.", () -> {
            apiService.delete("/api/agendamentos/" + selecionado.id());
            return null;
        });
    }

    /**
     * preenche os campos com os dados do agendamento selecionado
     *
     * @param agendamento agendamento selecionado
     */
    private void preencherReagendamento(AgendamentoDTO agendamento) {
        if (agendamento == null || agendamento.dataHora() == null) return;
        dataReagendar.setValue(agendamento.dataHora().toLocalDate());
        horaReagendar.setText(agendamento.dataHora().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
    }

    /**
     * combina a data e a hora introduzidas pelo utilizador
     *
     * @param data campo da data
     * @param hora campo da hora
     * @return data e hora escolhidas
     */
    private LocalDateTime obterDataHora(DatePicker data, TextField hora) {
        if (data.getValue() == null) throw new IllegalArgumentException("Selecione uma data.");
        String textoHora = hora.getText() == null ? "" : hora.getText().trim();
        if (textoHora.isBlank()) throw new IllegalArgumentException("Introduza uma hora no formato HH:mm.");
        try {
            LocalTime horaEscolhida = LocalTime.parse(textoHora);
            return LocalDateTime.of(data.getValue(), horaEscolhida);
        } catch (Exception e) {
            throw new IllegalArgumentException("A hora deve respeitar o formato HH:mm.");
        }
    }

    /** representa uma operacao de agendamento que pode falhar */
    @FunctionalInterface
    private interface Operacao { 
        /**
         * executa a operacao de agendamento
         *
         * @return resultado da operacao
         * @throws Exception quando a operacao falha
         */
        Void executar() throws Exception; }

    /**
     * executa uma operacao assincrona e apresenta o resultado
     *
     * @param emCurso mensagem apresentada durante o pedido
     * @param sucesso mensagem apresentada apos o sucesso
     * @param operacao operacao a executar em segundo plano
     */
    private void executarOperacao(String emCurso, String sucesso, Operacao operacao) {
        // nao inicia um segundo pedido enquanto outro decorre
        if (ocupado) return;
        mensagem.setText(emCurso);
        definirOcupado(true);
        Task<Void> task = new Task<>() {
            /**
             * executa a operacao de agendamento
             *
             * @return resultado da operacao
             * @throws Exception quando o pedido falha
             */
            @Override protected Void call() throws Exception { return operacao.executar(); }
        };
        task.setOnSucceeded(event -> {
            // a tabela e atualizada com um novo pedido
            definirOcupado(false);
            carregarDados();
            mensagem.setText(sucesso);
        });
        task.setOnFailed(event -> {
            definirOcupado(false);
            mostrarErro("A operação de agendamento falhou", task.getException());
        });
        Thread worker = new Thread(task, "operacao-agendamento-cliente");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * formata a data e hora para apresentacao na tabela
     *
     * @param dataHora data e hora a apresentar
     * @return data e hora formatadas
     */
    private String formatar(LocalDateTime dataHora) { return dataHora == null ? "—" : dataHora.format(FORMATO_TABELA); }
    /**
     * obtem um valor textual seguro para apresentacao ou validacao
     *
     * @param valor valor recebido
     * @return texto recebido ou texto vazio
     */
    private static String texto(String valor) { return valor == null ? "" : valor; }

    /**
     * apresenta uma mensagem de erro ao utilizador
     *
     * @param titulo titulo da mensagem ou janela
     * @param erro erro recebido durante a operacao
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
     *
     * @param valor valor recebido
     * @return valor preparado para o endereco do pedido
     */
    private String codificarParametro(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}

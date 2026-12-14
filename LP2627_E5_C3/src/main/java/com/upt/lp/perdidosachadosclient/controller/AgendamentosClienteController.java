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
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
  controla a consulta e a gestão dos agendamentos do cliente
 */
public class AgendamentosClienteController {

    @FXML private TableView<AgendamentoDTO> tabelaAgendamentos;
    @FXML private TableColumn<AgendamentoDTO, Long> colunaId;
    @FXML private TableColumn<AgendamentoDTO, String> colunaDataHora;
    @FXML private TableColumn<AgendamentoDTO, String> colunaObjeto;
    @FXML private TableColumn<AgendamentoDTO, String> colunaLocal;
    @FXML private ComboBox<ObjetoDTO> objetoDisponivel;
    @FXML private DatePicker dataNova;
    @FXML private TextField horaNova;
    @FXML private DatePicker dataReagendar;
    @FXML private TextField horaReagendar;
    @FXML private Label mensagem;

    private final ApiService apiService = new ApiService();
    private static final DateTimeFormatter FORMATO_TABELA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
      executa a operação indicada pelo método
     */
    private record Dados(List<AgendamentoDTO> meusAgendamentos, List<ObjetoDTO> objetosElegiveis) { }

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
    private void initialize() {
        colunaId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colunaDataHora.setCellValueFactory(c -> new SimpleObjectProperty<>(formatar(c.getValue().dataHora())));
        colunaObjeto.setCellValueFactory(c -> new SimpleObjectProperty<>(texto(c.getValue().objetoDescricao())));
        colunaLocal.setCellValueFactory(c -> new SimpleObjectProperty<>(texto(c.getValue().localRecolha())));
        objetoDisponivel.setConverter(new StringConverter<>() {
            @Override public String toString(ObjetoDTO objeto) { return objeto == null ? "Selecionar objeto autorizado" : objeto.toString(); }
            @Override public ObjetoDTO fromString(String value) { return null; }
        });
        tabelaAgendamentos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, atual) -> preencherReagendamento(atual));
        horaNova.setText("14:00");
        horaReagendar.setText("14:00");
        dataNova.setValue(LocalDate.now().plusDays(1));
        dataReagendar.setValue(LocalDate.now().plusDays(1));
        carregarDados();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onAtualizar() {
        carregarDados();
    }

    /**
      obtém os dados necessários através da api
     */
    private void carregarDados() {
        Long utilizadorId = Sessao.getUtilizadorId();
        if (utilizadorId == null) {
            mensagem.setText("Não existe uma sessão ativa.");
            return;
        }
        mensagem.setText("A consultar os teus agendamentos e objetos autorizados...");

        Task<Dados> task = new Task<>() {
            @Override
    /**
      executa a operação de comunicação com a api
     */
            protected Dados call() throws Exception {
                String jsonMeus = apiService.get("/api/agendamentos/utilizador/" + utilizadorId);
                String jsonReclamacoes = apiService.get("/api/reclamacoes");
                // A Componente 2 disponibiliza objetos do próprio utilizador por este endpoint.
                String jsonObjetos = apiService.get("/api/objetos/utilizador/" + utilizadorId);

                List<AgendamentoDTO> meus = JsonUtil.MAPPER.readValue(
                        jsonMeus, new TypeReference<List<AgendamentoDTO>>() { });
                List<ReclamacaoDTO> reclamacoes = JsonUtil.MAPPER.readValue(
                        jsonReclamacoes, new TypeReference<List<ReclamacaoDTO>>() { });
                List<ObjetoDTO> objetos = JsonUtil.MAPPER.readValue(
                        jsonObjetos, new TypeReference<List<ObjetoDTO>>() { });

                // A API não tem um endpoint de reclamações por cliente; filtramos pelo ID da sessão.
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

                // A escolha presencial atribui o objeto ao cliente e muda o seu estado.
                // A API também rejeita um segundo agendamento para o mesmo objeto.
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
            tabelaAgendamentos.getItems().setAll(task.getValue().meusAgendamentos());
            objetoDisponivel.getItems().setAll(task.getValue().objetosElegiveis());
            mensagem.setText("Agendamentos: " + task.getValue().meusAgendamentos().size()
                    + " | Objetos elegíveis para levantamento presencial: " + task.getValue().objetosElegiveis().size());
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível consultar os agendamentos", task.getException()));
        Thread worker = new Thread(task, "consultar-agendamentos-cliente");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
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

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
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

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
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
      preenche os campos com os dados do agendamento selecionado
     */
    private void preencherReagendamento(AgendamentoDTO agendamento) {
        if (agendamento == null || agendamento.dataHora() == null) return;
        dataReagendar.setValue(agendamento.dataHora().toLocalDate());
        horaReagendar.setText(agendamento.dataHora().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
    }

    /**
      combina a data e a hora introduzidas pelo utilizador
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

    @FunctionalInterface
    private interface Operacao { Void executar() throws Exception; }

    /**
      executa uma operação assíncrona e apresenta o resultado
     */
    private void executarOperacao(String emCurso, String sucesso, Operacao operacao) {
        mensagem.setText(emCurso);
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception { return operacao.executar(); }
        };
        task.setOnSucceeded(event -> {
            mensagem.setText(sucesso);
            carregarDados();
        });
        task.setOnFailed(event -> mostrarErro("A operação de agendamento falhou", task.getException()));
        Thread worker = new Thread(task, "operacao-agendamento-cliente");
        worker.setDaemon(true);
        worker.start();
    }

    /**
      formata a data e hora para apresentação na tabela
     */
    private String formatar(LocalDateTime dataHora) { return dataHora == null ? "—" : dataHora.format(FORMATO_TABELA); }
    /**
      obtém um valor textual seguro para apresentação ou validação
     */
    private static String texto(String valor) { return valor == null ? "" : valor; }

    /**
      apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String titulo, Throwable erro) {
        mensagem.setText(erro == null ? titulo : erro.getMessage());
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(titulo);
        alert.setContentText(erro == null ? "Erro inesperado." : erro.getMessage());
        alert.showAndWait();
    }

    /**
      codifica um valor para utilização num parâmetro de endereço
     */
    private String codificarParametro(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}

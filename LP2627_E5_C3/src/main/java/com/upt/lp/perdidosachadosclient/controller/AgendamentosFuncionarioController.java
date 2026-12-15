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
import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
  controla a consulta e a conclusão dos agendamentos pelo funcionário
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

    private final ApiService apiService = new ApiService();
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private String ultimoEndpoint;
    private String ultimaDescricao;

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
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

        if (!"Funcionário".equals(Sessao.getPerfil())) {
            mensagem.setText("Esta área está reservada a funcionários autenticados.");
            tabelaAgendamentos.setDisable(true);
            return;
        }
        pesquisarIntervalo();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onPesquisarIntervalo() {
        pesquisarIntervalo();
    }

    /**
      consulta os agendamentos dentro do intervalo indicado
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

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onFuturos() {
        consultar("/api/agendamentos/futuros", "agendamentos futuros");
    }

    /**
      consulta os agendamentos através do endpoint indicado
     */
    private void consultar(String endpoint, String descricao) {
        Long localId = Sessao.getLocalTrabalhoId();
        if (localId == null) {
            tabelaAgendamentos.getItems().clear();
            mensagem.setText("A tua conta não tem um edifício atribuído. Contacta o administrador.");
            return;
        }

        ultimoEndpoint = endpoint;
        ultimaDescricao = descricao;
        mensagem.setText("A consultar " + descricao + " do edifício "
                + (Sessao.getNomeLocalTrabalho() == null ? localId : Sessao.getNomeLocalTrabalho()) + "...");

        Task<List<AgendamentoDTO>> task = new Task<>() {
            @Override
    /**
      executa a operação de comunicação com a api
     */
            protected List<AgendamentoDTO> call() throws Exception {
                String jsonAgendamentos = apiService.get(endpoint);
                String jsonObjetos = apiService.get("/api/objetos");
                List<AgendamentoDTO> agendamentos = JsonUtil.MAPPER.readValue(
                        jsonAgendamentos, new TypeReference<List<AgendamentoDTO>>() { });
                List<ObjetoDTO> objetos = JsonUtil.MAPPER.readValue(
                        jsonObjetos, new TypeReference<List<ObjetoDTO>>() { });

                Map<Long, ObjetoDTO> porId = objetos.stream()
                        .filter(o -> o.id() != null)
                        .collect(Collectors.toMap(ObjetoDTO::id, Function.identity(), (a, b) -> a));

                // AgendamentoDTO não contém localRecolhaId; consulta-se o objeto relacionado.
                return agendamentos.stream()
                        .filter(a -> {
                            ObjetoDTO objeto = porId.get(a.objetoId());
                            return objeto != null && Objects.equals(objeto.localRecolhaId(), localId);
                        })
                        .toList();
            }
        };

        task.setOnSucceeded(event -> {
            tabelaAgendamentos.getItems().setAll(task.getValue());
            mensagem.setText("Agendamentos do edifício neste " + descricao + ": " + task.getValue().size());
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível consultar os agendamentos", task.getException()));
        Thread worker = new Thread(task, "consultar-agendamentos-funcionario");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onVerificarExpirados() {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Verificar agendamentos expirados");
        confirmacao.setHeaderText("Executar processamento de agendamentos expirados?");
        confirmacao.setContentText("A API processa todos os agendamentos expirados do sistema, não apenas os deste edifício. "
                + "Os objetos afetados regressam ao estado de armazenamento definido pela API.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        mensagem.setText("A verificar agendamentos expirados em todo o sistema...");
        Task<Integer> task = new Task<>() {
            @Override
    /**
      executa a operação de comunicação com a api
     */
            protected Integer call() throws Exception {
                String resposta = apiService.post("/api/agendamentos/expirados", null);
                return Integer.parseInt(resposta.trim());
            }
        };
        task.setOnSucceeded(event -> {
            Alert resultado = new Alert(Alert.AlertType.INFORMATION);
            resultado.setHeaderText("Verificação concluída");
            resultado.setContentText("Agendamentos expirados processados: " + task.getValue());
            resultado.showAndWait();
            if (ultimoEndpoint != null) consultar(ultimoEndpoint, ultimaDescricao);
            else pesquisarIntervalo();
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível processar agendamentos expirados", task.getException()));
        Thread worker = new Thread(task, "processar-agendamentos-expirados");
        worker.setDaemon(true);
        worker.start();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onAtualizar() {
        if (ultimoEndpoint != null) consultar(ultimoEndpoint, ultimaDescricao);
        else pesquisarIntervalo();
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onConcluirLevantamento() {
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
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception {
                apiService.put("/api/agendamentos/" + selecionado.id()
                        + "/concluir?funcionarioId=" + funcionarioId, null);
                return null;
            }
        };
        task.setOnSucceeded(event -> {
            mensagem.setText("Levantamento concluído com sucesso.");
            onAtualizar();
        });
        task.setOnFailed(event -> mostrarErro("Não foi possível concluir o levantamento", task.getException()));
        Thread worker = new Thread(task, "concluir-levantamento");
        worker.setDaemon(true);
        worker.start();
    }

    /**
      obtém um valor textual seguro para apresentação ou validação
     */
    private String valor(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    /**
      obtém um valor textual seguro para apresentação ou validação
     */
    private String texto(String valor) { return valor == null ? "—" : valor; }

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

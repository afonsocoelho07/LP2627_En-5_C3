package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.CacifoDetalhe;
import com.upt.lp.perdidosachadosclient.dto.CriarCacifoPedido;
import com.upt.lp.perdidosachadosclient.dto.CriarPontoPedido;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.dto.PontoResumo;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.Datas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/**
 * Controlador da vista de gestão de Pontos Locky e cacifos do administrador.
 */
public class PontosLockyAdminController {

    @FXML private Button btnAtualizar;

    @FXML private TableView<PontoResumo> tabelaPontos;
    @FXML private TableColumn<PontoResumo, Long> colPontoId;
    @FXML private TableColumn<PontoResumo, String> colPontoNome;
    @FXML private TableColumn<PontoResumo, String> colPontoLocal;
    @FXML private TableColumn<PontoResumo, String> colPontoTotal;
    @FXML private Button btnConsultarCacifos;

    @FXML private TextField campoNomePonto;
    @FXML private ComboBox<LocalResumoDTO> comboLocal;
    @FXML private TextField campoQuantidade;
    @FXML private Button btnCriarPonto;

    @FXML private Label labelPontoSelecionado;
    @FXML private TextField campoCodigoCacifo;
    @FXML private Button btnAdicionarCacifo;

    @FXML private TableView<CacifoDetalhe> tabelaCacifos;
    @FXML private TableColumn<CacifoDetalhe, Long> colCacifoId;
    @FXML private TableColumn<CacifoDetalhe, String> colCacifoCodigo;
    @FXML private TableColumn<CacifoDetalhe, String> colCacifoEstado;
    @FXML private TableColumn<CacifoDetalhe, String> colCacifoPorta;
    @FXML private TableColumn<CacifoDetalhe, String> colCacifoReclamacao;
    @FXML private TableColumn<CacifoDetalhe, String> colCacifoObjeto;
    @FXML private TableColumn<CacifoDetalhe, String> colCacifoPrazo;
    @FXML private TableColumn<CacifoDetalhe, String> colCacifoElegibilidade;

    @FXML private Label detalheBadgeSituacao;
    @FXML private Label detalheIdCodigo;
    @FXML private Label detalheEstado;
    @FXML private Label detalhePortaAberta;
    @FXML private Label detalheReclamacaoId;
    @FXML private Label detalheObjetoId;
    @FXML private Label detalhePrazoLevantamento;
    @FXML private Label detalheElegibilidade;
    @FXML private Button btnDesbloquear;

    @FXML private Label mensagemEstado;

    private final ApiService apiService = new ApiService();

    private record DadosIniciais(List<PontoResumo> pontos, List<LocalResumoDTO> locais) { }

    @FXML
    private void initialize() {
        configurarTabelaPontos();
        configurarComboLocais();
        configurarTabelaCacifos();
        mostrarDetalheCacifo(null);

        tabelaPontos.getSelectionModel().selectedItemProperty().addListener((obs, antigo, atual) -> {
            if (atual != null) {
                labelPontoSelecionado.setText("Ponto #" + atual.id() + " — " + valorOuTraco(atual.nome()));
                Long adminId = Sessao.getUtilizadorId();
                if (adminId != null) {
                    carregarCacifosDoPonto(atual, adminId);
                }
            } else {
                labelPontoSelecionado.setText("Selecione um ponto Locky para listar os respetivos cacifos.");
                tabelaCacifos.getItems().clear();
                mostrarDetalheCacifo(null);
            }
        });

        tabelaCacifos.getSelectionModel().selectedItemProperty().addListener(
                (obs, antigo, atual) -> mostrarDetalheCacifo(atual));

        carregarDadosIniciais(null);
    }

    private void configurarTabelaPontos() {
        colPontoId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colPontoNome.setCellValueFactory(c -> new SimpleStringProperty(valorOuTraco(c.getValue().nome())));
        colPontoLocal.setCellValueFactory(c -> {
            PontoResumo ponto = c.getValue();
            if (ponto.nomeEdificio() != null && !ponto.nomeEdificio().isBlank()) {
                return new SimpleStringProperty(ponto.nomeEdificio());
            }
            if (ponto.localId() != null) {
                return new SimpleStringProperty("Local #" + ponto.localId());
            }
            return new SimpleStringProperty("—");
        });
        colPontoTotal.setCellValueFactory(c -> {
            PontoResumo ponto = c.getValue();
            Integer total = ponto.totalCacifos();
            if (total == null && ponto.cacifos() != null) {
                total = ponto.cacifos().size();
            }
            return new SimpleStringProperty(total == null ? "—" : String.valueOf(total));
        });
    }

    private void configurarComboLocais() {
        comboLocal.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalResumoDTO local) {
                return local == null ? "" : local.toString();
            }

            @Override
            public LocalResumoDTO fromString(String value) {
                return null;
            }
        });
    }

    private void configurarTabelaCacifos() {
        colCacifoId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().id()));
        colCacifoCodigo.setCellValueFactory(c -> new SimpleStringProperty(valorOuTraco(c.getValue().codigoCacifo())));
        colCacifoEstado.setCellValueFactory(c -> new SimpleStringProperty(valorOuTraco(c.getValue().estado())));
        colCacifoEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                if (empty || estado == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(estado);
                badge.getStyleClass().addAll("estado", classeEstadoCacifo(estado));
                setText(null);
                setGraphic(badge);
            }
        });
        colCacifoPorta.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().portaAberta() ? "Aberta" : "Fechada"));
        colCacifoReclamacao.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().reclamacaoId() == null ? "—" : "#" + c.getValue().reclamacaoId()));
        colCacifoObjeto.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().objetoId() == null ? "—" : "#" + c.getValue().objetoId()));
        colCacifoPrazo.setCellValueFactory(c -> new SimpleStringProperty(
                formatarPrazo(c.getValue().prazoLevantamento())));
        colCacifoElegibilidade.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().resumoElegibilidadeTabela()));
    }

    @FXML
    private void onAtualizar() {
        PontoResumo selecionado = tabelaPontos.getSelectionModel().getSelectedItem();
        carregarDadosIniciais(selecionado == null ? null : selecionado.id());
    }

    @FXML
    private void onConsultarCacifos() {
        PontoResumo ponto = tabelaPontos.getSelectionModel().getSelectedItem();
        if (ponto == null) {
            Alertas.erro("Seleção necessária", "Selecione um ponto Locky na tabela para consultar os cacifos.");
            return;
        }
        Long adminId = obterAdminIdSessao();
        if (adminId == null) {
            return;
        }
        carregarCacifosDoPonto(ponto, adminId);
    }

    @FXML
    private void onCriarPonto() {
        String nome = textoLimpo(campoNomePonto.getText());
        LocalResumoDTO local = comboLocal.getValue();
        String textoQuantidade = textoLimpo(campoQuantidade.getText());
        Long adminId = obterAdminIdSessao();

        if (adminId == null) {
            return;
        }
        if (nome == null) {
            Alertas.erro("Dados inválidos", "O nome do ponto Locky é obrigatório.");
            campoNomePonto.requestFocus();
            return;
        }
        if (local == null || local.id() == null || local.id() <= 0) {
            Alertas.erro("Dados inválidos", "Selecione um local válido para o ponto Locky.");
            comboLocal.requestFocus();
            return;
        }

        int quantidade;
        try {
            quantidade = Integer.parseInt(textoQuantidade == null ? "" : textoQuantidade);
        } catch (NumberFormatException e) {
            Alertas.erro("Dados inválidos", "Indique uma quantidade inteira de cacifos entre 1 e 100.");
            campoQuantidade.requestFocus();
            return;
        }
        if (quantidade < 1 || quantidade > 100) {
            Alertas.erro("Dados inválidos", "A quantidade de cacifos deve estar entre 1 e 100.");
            campoQuantidade.requestFocus();
            return;
        }

        CriarPontoPedido pedido = new CriarPontoPedido(nome, local.id(), quantidade);

        definirOcupado(true);
        mensagemEstado.setText("A criar ponto Locky...");

        Task<PontoResumo> task = new Task<>() {
            @Override
            protected PontoResumo call() throws Exception {
                String corpo = JsonUtil.MAPPER.writeValueAsString(pedido);
                String resposta = apiService.post(
                        "/api/locais/pontos-locky?administradorId=" + adminId, corpo);
                if (resposta == null || resposta.isBlank()) {
                    return null;
                }
                return JsonUtil.MAPPER.readValue(resposta, PontoResumo.class);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            PontoResumo criado = task.getValue();
            campoNomePonto.clear();
            campoQuantidade.clear();
            String msg = criado != null && criado.id() != null
                    ? "Ponto Locky criado com ID " + criado.id() + " (" + criado.nome() + ")."
                    : "Ponto Locky criado com sucesso.";
            mensagemEstado.setText(msg);
            Alertas.info("Ponto Locky criado", msg);
            carregarDadosIniciais(criado == null ? null : criado.id());
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            mensagemEstado.setText("Não foi possível criar o ponto Locky.");
            Alertas.erro("Não foi possível criar o ponto Locky", task.getException());
        });

        Thread thread = new Thread(task, "criar-ponto-locky");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onAdicionarCacifo() {
        PontoResumo ponto = tabelaPontos.getSelectionModel().getSelectedItem();
        if (ponto == null || ponto.id() == null) {
            Alertas.erro("Seleção necessária", "Selecione primeiro um ponto Locky na tabela.");
            return;
        }

        Long adminId = obterAdminIdSessao();
        if (adminId == null) {
            return;
        }

        String codigoCacifo = textoLimpo(campoCodigoCacifo.getText());
        if (codigoCacifo == null) {
            Alertas.erro("Dados inválidos", "O código do cacifo é obrigatório.");
            campoCodigoCacifo.requestFocus();
            return;
        }

        CriarCacifoPedido pedido = new CriarCacifoPedido(codigoCacifo);

        definirOcupado(true);
        mensagemEstado.setText("A adicionar cacifo ao ponto #" + ponto.id() + "...");

        Task<CacifoDetalhe> task = new Task<>() {
            @Override
            protected CacifoDetalhe call() throws Exception {
                String corpo = JsonUtil.MAPPER.writeValueAsString(pedido);
                String resposta = apiService.post(
                        "/api/locais/pontos-locky/" + ponto.id()
                                + "/cacifos?administradorId=" + adminId,
                        corpo);
                if (resposta == null || resposta.isBlank()) {
                    return null;
                }
                return JsonUtil.MAPPER.readValue(resposta, CacifoDetalhe.class);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            CacifoDetalhe criado = task.getValue();
            campoCodigoCacifo.clear();
            String msg = criado != null && criado.id() != null
                    ? "Cacifo " + valorOuTraco(criado.codigoCacifo()) + " criado com ID " + criado.id() + "."
                    : "Cacifo adicionado com sucesso.";
            mensagemEstado.setText(msg);
            Alertas.info("Cacifo adicionado", msg);
            carregarCacifosDoPonto(ponto, adminId);
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            mensagemEstado.setText("Não foi possível adicionar o cacifo.");
            Alertas.erro("Não foi possível adicionar o cacifo", task.getException());
        });

        Thread thread = new Thread(task, "adicionar-cacifo");
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onDesbloquearCacifo() {
        CacifoDetalhe cacifo = tabelaCacifos.getSelectionModel().getSelectedItem();
        if (cacifo == null || cacifo.id() == null) {
            Alertas.erro("Seleção necessária", "Selecione um cacifo na tabela para desbloquear.");
            return;
        }

        Long adminId = obterAdminIdSessao();
        if (adminId == null) {
            return;
        }

        String avisoElegibilidade = cacifo.isElegivelAparenteDesbloqueio()
                ? "O cacifo apresenta elegibilidade aparente para desbloqueio."
                : "Atenção: o cacifo NÃO apresenta elegibilidade aparente (requer estado OCUPADO, "
                        + "porta fechada e prazo de levantamento definido). A API poderá recusar o pedido.";

        boolean confirmado = Alertas.confirmar(
                "Confirmar desbloqueio do cacifo " + valorOuTraco(cacifo.codigoCacifo()),
                avisoElegibilidade + "\n\nNota: o contador de tentativas falhadas é validado apenas pela API.\n"
                        + "Deseja prosseguir com o desbloqueio (POST /api/locais/cacifos/"
                        + cacifo.id() + "/desbloqueio)?");
        if (!confirmado) {
            return;
        }

        PontoResumo pontoAtual = tabelaPontos.getSelectionModel().getSelectedItem();

        definirOcupado(true);
        mensagemEstado.setText("A desbloquear cacifo #" + cacifo.id() + "...");

        Task<CacifoDetalhe> task = new Task<>() {
            @Override
            protected CacifoDetalhe call() throws Exception {
                String resposta = apiService.post(
                        "/api/locais/cacifos/" + cacifo.id()
                                + "/desbloqueio?administradorId=" + adminId,
                        null);
                if (resposta == null || resposta.isBlank()) {
                    return null;
                }
                return JsonUtil.MAPPER.readValue(resposta, CacifoDetalhe.class);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            String msg = "Desbloqueio do cacifo " + valorOuTraco(cacifo.codigoCacifo())
                    + " executado com sucesso.";
            mensagemEstado.setText(msg);
            Alertas.info("Cacifo desbloqueado", msg);
            if (pontoAtual != null) {
                carregarCacifosDoPonto(pontoAtual, adminId);
            }
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            mensagemEstado.setText("Não foi possível desbloquear o cacifo.");
            Alertas.erro("Não foi possível desbloquear o cacifo", task.getException());
        });

        Thread thread = new Thread(task, "desbloquear-cacifo");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Carrega GET /api/locais/pontos-locky e GET /api/locais numa Task em Thread daemon.
     */
    private void carregarDadosIniciais(Long pontoIdParaSelecionar) {
        definirOcupado(true);
        mensagemEstado.setText("A carregar pontos Locky e locais...");

        Task<DadosIniciais> task = new Task<>() {
            @Override
            protected DadosIniciais call() throws Exception {
                String jsonPontos = apiService.get("/api/locais/pontos-locky");
                String jsonLocais = apiService.get("/api/locais");
                List<PontoResumo> pontos = JsonUtil.MAPPER.readValue(
                        jsonPontos, new TypeReference<List<PontoResumo>>() {});
                List<LocalResumoDTO> locais = JsonUtil.MAPPER.readValue(
                        jsonLocais, new TypeReference<List<LocalResumoDTO>>() {});
                return new DadosIniciais(pontos, locais);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            DadosIniciais dados = task.getValue();
            List<PontoResumo> pontos = dados.pontos() == null ? List.of() : dados.pontos();
            List<LocalResumoDTO> locais = dados.locais() == null ? List.of() : dados.locais();

            tabelaPontos.getItems().setAll(pontos);
            LocalResumoDTO localAnterior = comboLocal.getValue();
            comboLocal.getItems().setAll(locais);
            if (localAnterior != null) {
                locais.stream()
                        .filter(l -> l.id() != null && l.id().equals(localAnterior.id()))
                        .findFirst()
                        .ifPresent(comboLocal::setValue);
            }

            mensagemEstado.setText("Pontos Locky: " + pontos.size() + " | Locais: " + locais.size());

            if (pontoIdParaSelecionar != null) {
                pontos.stream()
                        .filter(p -> p.id() != null && p.id().equals(pontoIdParaSelecionar))
                        .findFirst()
                        .ifPresent(p -> tabelaPontos.getSelectionModel().select(p));
            } else if (!pontos.isEmpty()) {
                tabelaPontos.getSelectionModel().selectFirst();
            } else {
                tabelaCacifos.getItems().clear();
                mostrarDetalheCacifo(null);
            }
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            mensagemEstado.setText("Não foi possível carregar os pontos Locky e locais.");
            Alertas.erro("Não foi possível carregar os dados", task.getException());
        });

        Thread thread = new Thread(task, "carregar-pontos-locky-e-locais");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Consulta GET /api/locais/pontos-locky/{pontoId}/cacifos?administradorId={adminId}.
     */
    private void carregarCacifosDoPonto(PontoResumo ponto, Long adminId) {
        definirOcupado(true);
        mensagemEstado.setText("A consultar cacifos do ponto #" + ponto.id() + "...");

        Task<List<CacifoDetalhe>> task = new Task<>() {
            @Override
            protected List<CacifoDetalhe> call() throws Exception {
                String json = apiService.get(
                        "/api/locais/pontos-locky/" + ponto.id()
                                + "/cacifos?administradorId=" + adminId);
                return JsonUtil.MAPPER.readValue(json, new TypeReference<List<CacifoDetalhe>>() {});
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            List<CacifoDetalhe> cacifos = task.getValue() == null ? List.of() : task.getValue();
            tabelaCacifos.getItems().setAll(cacifos);
            labelPontoSelecionado.setText("Ponto #" + ponto.id() + " — " + valorOuTraco(ponto.nome())
                    + " (" + cacifos.size() + (cacifos.size() == 1 ? " cacifo)" : " cacifos)"));
            mensagemEstado.setText(cacifos.isEmpty()
                    ? "O ponto selecionado não tem cacifos registados."
                    : "Cacifos carregados: " + cacifos.size() + ".");
            if (!cacifos.isEmpty()) {
                tabelaCacifos.getSelectionModel().selectFirst();
            } else {
                mostrarDetalheCacifo(null);
            }
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            tabelaCacifos.getItems().clear();
            mostrarDetalheCacifo(null);
            mensagemEstado.setText("Não foi possível consultar os cacifos do ponto selecionado.");
            Alertas.erro("Não foi possível consultar os cacifos", task.getException());
        });

        Thread thread = new Thread(task, "carregar-cacifos-ponto");
        thread.setDaemon(true);
        thread.start();
    }

    private void mostrarDetalheCacifo(CacifoDetalhe cacifo) {
        if (cacifo == null) {
            atualizarBadge(detalheBadgeSituacao, "Sem seleção", "estado-neutro");
            detalheIdCodigo.setText("—");
            atualizarBadge(detalheEstado, "—", "estado-neutro");
            detalhePortaAberta.setText("—");
            detalheReclamacaoId.setText("—");
            detalheObjetoId.setText("—");
            detalhePrazoLevantamento.setText("—");
            detalheElegibilidade.setText(
                    "Selecione um cacifo na tabela para ver os detalhes e a elegibilidade aparente para desbloqueio.");
            definirEstiloCaixaElegibilidade("caixa-info");
            return;
        }

        String estadoTexto = valorOuTraco(cacifo.estado());
        detalheIdCodigo.setText("#" + valorOuTraco(cacifo.id()) + " — " + valorOuTraco(cacifo.codigoCacifo()));
        atualizarBadge(detalheEstado, estadoTexto, classeEstadoCacifo(cacifo.estado()));
        detalhePortaAberta.setText(cacifo.portaAberta() ? "Sim (Aberta)" : "Não (Fechada)");
        detalheReclamacaoId.setText(cacifo.reclamacaoId() == null ? "—" : "#" + cacifo.reclamacaoId());
        detalheObjetoId.setText(cacifo.objetoId() == null ? "—" : "#" + cacifo.objetoId());
        detalhePrazoLevantamento.setText(formatarPrazo(cacifo.prazoLevantamento()));

        if ("LIVRE".equalsIgnoreCase(cacifo.estado())) {
            atualizarBadge(detalheBadgeSituacao, "Disponível", "estado-verde");
            detalheElegibilidade.setText(
                    "Cacifo LIVRE e disponível para reserva. Não necessita de desbloqueio administrativo.");
            definirEstiloCaixaElegibilidade("caixa-info");
        } else if (cacifo.isElegivelAparenteDesbloqueio()) {
            atualizarBadge(detalheBadgeSituacao, "Elegível p/ desbloqueio", "estado-alerta");
            detalheElegibilidade.setText(cacifo.descricaoElegibilidadeDesbloqueio());
            definirEstiloCaixaElegibilidade("caixa-aviso");
        } else if ("RESERVADO".equalsIgnoreCase(cacifo.estado())) {
            atualizarBadge(detalheBadgeSituacao, "Reservado", "estado-laranja");
            detalheElegibilidade.setText(cacifo.descricaoElegibilidadeDesbloqueio());
            definirEstiloCaixaElegibilidade("caixa-info");
        } else {
            atualizarBadge(detalheBadgeSituacao, "Não elegível", "estado-neutro");
            detalheElegibilidade.setText(cacifo.descricaoElegibilidadeDesbloqueio());
            definirEstiloCaixaElegibilidade("caixa-info");
        }
    }

    private void atualizarBadge(Label label, String texto, String classeEstado) {
        label.setText(texto);
        label.getStyleClass().removeAll("estado-verde", "estado-laranja", "estado-alerta", "estado-neutro");
        if (!label.getStyleClass().contains("estado")) {
            label.getStyleClass().add("estado");
        }
        label.getStyleClass().add(classeEstado);
    }

    private void definirEstiloCaixaElegibilidade(String classeCaixa) {
        detalheElegibilidade.getStyleClass().removeAll("caixa-info", "caixa-aviso");
        detalheElegibilidade.getStyleClass().add(classeCaixa);
    }

    private Long obterAdminIdSessao() {
        Long id = Sessao.getUtilizadorId();
        if (id == null || id <= 0) {
            Alertas.erro("Sessão inválida",
                    "Não existe um administrador autenticado na sessão atual.");
            return null;
        }
        return id;
    }

    private void definirOcupado(boolean ocupado) {
        btnAtualizar.setDisable(ocupado);
        btnConsultarCacifos.setDisable(ocupado);
        btnCriarPonto.setDisable(ocupado);
        btnAdicionarCacifo.setDisable(ocupado);
        btnDesbloquear.setDisable(ocupado);
    }

    private static String classeEstadoCacifo(String estado) {
        if ("LIVRE".equalsIgnoreCase(estado)) {
            return "estado-verde";
        }
        if ("RESERVADO".equalsIgnoreCase(estado) || "POR_PREPARAR".equalsIgnoreCase(estado)) {
            return "estado-laranja";
        }
        if ("OCUPADO".equalsIgnoreCase(estado)) {
            return "estado-alerta";
        }
        return "estado-neutro";
    }

    private static String formatarPrazo(String prazo) {
        if (prazo == null || prazo.isBlank()) {
            return "—";
        }
        String formatado = Datas.paraInterface(prazo);
        return formatado.isBlank() ? prazo : formatado;
    }

    private static String textoLimpo(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }

    private static String valorOuTraco(Object valor) {
        if (valor == null) {
            return "—";
        }
        String texto = valor.toString().trim();
        return texto.isEmpty() ? "—" : texto;
    }
}

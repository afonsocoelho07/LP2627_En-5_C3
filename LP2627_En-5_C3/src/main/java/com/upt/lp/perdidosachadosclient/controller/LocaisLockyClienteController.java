package com.upt.lp.perdidosachadosclient.controller;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.dto.PontoResumo;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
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
import javafx.util.StringConverter;

/**
 * Controlador da vista só de leitura de Locais e Pontos Locky para o Cliente.
 * Consulta GET /api/locais e GET /api/locais/pontos-locky e permite filtrar
 * os pontos Locky pelo edifício escolhido.
 */
public class LocaisLockyClienteController {

    @FXML private Button btnAtualizar;

    @FXML private Label labelTotalLocais;
    @FXML private TableView<LocalResumoDTO> tabelaLocais;
    @FXML private TableColumn<LocalResumoDTO, String> colLocalNome;
    @FXML private TableColumn<LocalResumoDTO, String> colLocalDescricao;
    @FXML private TableColumn<LocalResumoDTO, String> colLocalHorario;

    @FXML private Label labelTotalPontos;
    @FXML private ComboBox<LocalResumoDTO> comboFiltroLocal;
    @FXML private Button btnLimparFiltro;
    @FXML private TableView<PontoResumo> tabelaPontos;
    @FXML private TableColumn<PontoResumo, String> colPontoNome;
    @FXML private TableColumn<PontoResumo, String> colPontoEdificio;
    @FXML private TableColumn<PontoResumo, String> colPontoTotal;
    @FXML private TableColumn<PontoResumo, Integer> colPontoLivres;

    @FXML private Label labelTipoDetalhe;
    @FXML private Label labelDetalheConteudo;
    @FXML private Label labelDetalheInfo;
    @FXML private Label mensagemEstado;

    private final ApiService apiService = new ApiService();

    private List<LocalResumoDTO> todosLocais = new ArrayList<>();
    private List<PontoResumo> todosPontos = new ArrayList<>();

    private record DadosConsulta(List<LocalResumoDTO> locais, List<PontoResumo> pontos) { }

    @FXML
    private void initialize() {
        configurarTabelaLocais();
        configurarTabelaPontos();
        configurarFiltroLocal();
        limparDetalhe();

        tabelaLocais.getSelectionModel().selectedItemProperty().addListener((obs, anterior, atual) -> {
            if (atual != null) {
                mostrarDetalheLocal(atual);
            }
        });

        tabelaPontos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, atual) -> {
            if (atual != null) {
                mostrarDetalhePonto(atual);
            }
        });

        carregarDados();
    }

    private void configurarTabelaLocais() {
        colLocalNome.setCellValueFactory(c -> new SimpleStringProperty(valorOuTraco(c.getValue().nomeEdificio())));
        colLocalDescricao.setCellValueFactory(c -> new SimpleStringProperty(
                textoLimpo(c.getValue().descricaoLocal()) == null ? "—" : c.getValue().descricaoLocal().trim()));
        colLocalHorario.setCellValueFactory(c -> new SimpleStringProperty(formatarHorario(c.getValue())));
    }

    private void configurarTabelaPontos() {
        colPontoNome.setCellValueFactory(c -> new SimpleStringProperty(valorOuTraco(c.getValue().nome())));
        colPontoEdificio.setCellValueFactory(c -> new SimpleStringProperty(resolverNomeEdificio(c.getValue())));
        colPontoTotal.setCellValueFactory(c -> {
            Integer total = resolverTotalCacifos(c.getValue());
            return new SimpleStringProperty(total == null ? "—" : String.valueOf(total));
        });
        colPontoLivres.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().cacifosLivres()));
        colPontoLivres.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer livres, boolean empty) {
                super.updateItem(livres, empty);
                if (empty) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                if (livres == null) {
                    setText("—");
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(String.valueOf(livres));
                badge.getStyleClass().addAll("estado", livres > 0 ? "estado-verde" : "estado-alerta");
                setText(null);
                setGraphic(badge);
            }
        });
    }

    private void configurarFiltroLocal() {
        comboFiltroLocal.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalResumoDTO local) {
                return local == null ? "Todos os locais" : valorOuTraco(local.nomeEdificio());
            }

            @Override
            public LocalResumoDTO fromString(String value) {
                return null;
            }
        });
        comboFiltroLocal.setOnAction(event -> aplicarFiltroPontos());
    }

    @FXML
    private void onAtualizar() {
        carregarDados();
    }

    @FXML
    private void onLimparFiltro() {
        comboFiltroLocal.setValue(null);
        aplicarFiltroPontos();
    }

    /**
     * Consulta GET /api/locais e GET /api/locais/pontos-locky numa Task em Thread daemon.
     */
    private void carregarDados() {
        definirOcupado(true);
        labelTotalLocais.setText("A carregar...");
        labelTotalPontos.setText("A carregar...");
        mensagemEstado.setText("A consultar locais e pontos Locky na API...");

        Task<DadosConsulta> task = new Task<>() {
            @Override
            protected DadosConsulta call() throws Exception {
                String jsonLocais = apiService.get("/api/locais");
                String jsonPontos = apiService.get("/api/locais/pontos-locky");
                List<LocalResumoDTO> locais = JsonUtil.MAPPER.readValue(
                        jsonLocais, new TypeReference<List<LocalResumoDTO>>() {});
                List<PontoResumo> pontos = JsonUtil.MAPPER.readValue(
                        jsonPontos, new TypeReference<List<PontoResumo>>() {});
                return new DadosConsulta(locais, pontos);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            DadosConsulta dados = task.getValue();
            todosLocais = dados.locais() == null ? List.of() : dados.locais();
            todosPontos = dados.pontos() == null ? List.of() : dados.pontos();

            LocalResumoDTO filtroAnterior = comboFiltroLocal.getValue();

            tabelaLocais.getItems().setAll(todosLocais);
            labelTotalLocais.setText(todosLocais.size() == 1 ? "1 edifício" : todosLocais.size() + " edifícios");

            List<LocalResumoDTO> opcoesFiltro = new ArrayList<>();
            opcoesFiltro.add(null);
            opcoesFiltro.addAll(todosLocais);
            comboFiltroLocal.getItems().setAll(opcoesFiltro);

            if (filtroAnterior != null && filtroAnterior.id() != null) {
                todosLocais.stream()
                        .filter(l -> filtroAnterior.id().equals(l.id()))
                        .findFirst()
                        .ifPresentOrElse(comboFiltroLocal::setValue, () -> comboFiltroLocal.setValue(null));
            } else {
                comboFiltroLocal.setValue(null);
            }

            aplicarFiltroPontos();
            limparDetalhe();

            if (!todosLocais.isEmpty()) {
                tabelaLocais.getSelectionModel().selectFirst();
            } else if (!tabelaPontos.getItems().isEmpty()) {
                tabelaPontos.getSelectionModel().selectFirst();
            }

            mensagemEstado.setText("Locais: " + todosLocais.size() + " | Pontos Locky: " + todosPontos.size());
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            todosLocais = List.of();
            todosPontos = List.of();
            tabelaLocais.getItems().clear();
            tabelaPontos.getItems().clear();
            labelTotalLocais.setText("Erro ao carregar");
            labelTotalPontos.setText("Erro ao carregar");
            limparDetalhe();
            mensagemEstado.setText("Não foi possível consultar os locais e pontos Locky.");
            Alertas.erro("Não foi possível carregar os dados", task.getException());
        });

        Thread thread = new Thread(task, "carregar-locais-locky-cliente");
        thread.setDaemon(true);
        thread.start();
    }

    private void aplicarFiltroPontos() {
        LocalResumoDTO localEscolhido = comboFiltroLocal.getValue();
        List<PontoResumo> filtrados;
        if (localEscolhido == null || localEscolhido.id() == null) {
            filtrados = todosPontos;
        } else {
            Long localId = localEscolhido.id();
            filtrados = todosPontos.stream()
                    .filter(p -> localId.equals(p.localId()))
                    .toList();
        }
        tabelaPontos.getItems().setAll(filtrados);
        labelTotalPontos.setText(filtrados.size() == 1 ? "1 ponto" : filtrados.size() + " pontos");
    }

    private void mostrarDetalheLocal(LocalResumoDTO local) {
        atualizarBadgeTipo("Edifício", "estado-neutro");

        long pontosNoLocal = local.id() == null ? 0 : todosPontos.stream()
                .filter(p -> local.id().equals(p.localId()))
                .count();
        int livresNoLocal = local.id() == null ? 0 : todosPontos.stream()
                .filter(p -> local.id().equals(p.localId()))
                .mapToInt(p -> p.cacifosLivres() == null ? 0 : p.cacifosLivres())
                .sum();

        StringBuilder sb = new StringBuilder();
        sb.append("Edifício: ").append(valorOuTraco(local.nomeEdificio()))
                .append(" (ID #").append(valorOuTraco(local.id())).append(")")
                .append("\nHorário: ").append(formatarHorario(local))
                .append("\nDescrição: ").append(
                        textoLimpo(local.descricaoLocal()) == null ? "Sem descrição" : local.descricaoLocal().trim());
        labelDetalheConteudo.setText(sb.toString());

        definirInfoDetalhe("Pontos Locky neste edifício: " + pontosNoLocal
                + " | Cacifos livres disponíveis: " + livresNoLocal + ".");
    }

    private void mostrarDetalhePonto(PontoResumo ponto) {
        Integer livres = ponto.cacifosLivres();
        Integer total = resolverTotalCacifos(ponto);
        String classeBadge = (livres != null && livres > 0) ? "estado-verde"
                : (livres != null ? "estado-alerta" : "estado-neutro");
        String textoBadge = (livres != null && livres > 0) ? "Ponto Locky (com livres)"
                : (livres != null ? "Ponto Locky (sem livres)" : "Ponto Locky");
        atualizarBadgeTipo(textoBadge, classeBadge);

        StringBuilder sb = new StringBuilder();
        sb.append("Ponto Locky: ").append(valorOuTraco(ponto.nome()))
                .append(" (ID #").append(valorOuTraco(ponto.id())).append(")")
                .append("\nEdifício: ").append(resolverNomeEdificio(ponto))
                .append("\nCacifos: ")
                .append(livres == null ? "—" : livres).append(" livre(s) de ")
                .append(total == null ? "—" : total).append(" no total.");
        labelDetalheConteudo.setText(sb.toString());

        LocalResumoDTO localAssociado = ponto.localId() == null ? null : todosLocais.stream()
                .filter(l -> ponto.localId().equals(l.id()))
                .findFirst()
                .orElse(null);
        if (localAssociado != null) {
            definirInfoDetalhe("Horário do edifício: " + formatarHorario(localAssociado) + ".");
        } else {
            definirInfoDetalhe(null);
        }
    }

    private void limparDetalhe() {
        atualizarBadgeTipo("Sem seleção", "estado-neutro");
        labelDetalheConteudo.setText(
                "Selecione um edifício ou um Ponto Locky nas tabelas acima para consultar os detalhes.");
        definirInfoDetalhe(null);
    }

    private void atualizarBadgeTipo(String texto, String classeEstado) {
        labelTipoDetalhe.setText(texto);
        labelTipoDetalhe.getStyleClass().removeAll("estado-verde", "estado-laranja", "estado-alerta", "estado-neutro");
        if (!labelTipoDetalhe.getStyleClass().contains("estado")) {
            labelTipoDetalhe.getStyleClass().add("estado");
        }
        labelTipoDetalhe.getStyleClass().add(classeEstado);
    }

    private void definirInfoDetalhe(String texto) {
        boolean visivel = texto != null && !texto.isBlank();
        labelDetalheInfo.setText(visivel ? texto : "");
        labelDetalheInfo.setVisible(visivel);
        labelDetalheInfo.setManaged(visivel);
    }

    private void definirOcupado(boolean ocupado) {
        btnAtualizar.setDisable(ocupado);
        btnLimparFiltro.setDisable(ocupado);
        comboFiltroLocal.setDisable(ocupado);
    }

    private String resolverNomeEdificio(PontoResumo ponto) {
        if (ponto.nomeEdificio() != null && !ponto.nomeEdificio().isBlank()) {
            return ponto.nomeEdificio();
        }
        if (ponto.localId() != null) {
            return todosLocais.stream()
                    .filter(l -> ponto.localId().equals(l.id()))
                    .map(LocalResumoDTO::nomeEdificio)
                    .filter(n -> n != null && !n.isBlank())
                    .findFirst()
                    .orElse("Local #" + ponto.localId());
        }
        return "—";
    }

    private Integer resolverTotalCacifos(PontoResumo ponto) {
        if (ponto.totalCacifos() != null) {
            return ponto.totalCacifos();
        }
        return ponto.cacifos() == null ? null : ponto.cacifos().size();
    }

    private String formatarHorario(LocalResumoDTO local) {
        String inicio = textoLimpo(local.horaInicio());
        String fim = textoLimpo(local.horaFim());
        if (inicio == null && fim == null) {
            return "Não definido";
        }
        return (inicio == null ? "?" : inicio) + " – " + (fim == null ? "?" : fim);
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

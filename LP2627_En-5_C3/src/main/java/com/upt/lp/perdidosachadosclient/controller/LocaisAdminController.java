package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.ArmazemDetalhe;
import com.upt.lp.perdidosachadosclient.dto.CriarLocalPedido;
import com.upt.lp.perdidosachadosclient.dto.FuncionarioResumo;
import com.upt.lp.perdidosachadosclient.dto.LocalDetalhe;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.dto.PrateleiraDetalhe;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.util.Alertas;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;

/**
 * Controlador da vista de gestão de locais do administrador.
 * Apresenta a árvore hierárquica de locais, horários, funcionários, armazéns e prateleiras,
 * mostra os detalhes do item selecionado e permite criar novos locais através da API.
 */
public class LocaisAdminController {

    private enum TipoNo {
        RAIZ,
        LOCAL,
        FUNCIONARIO,
        ARMAZEM,
        PRATELEIRA,
        INFO
    }

    private record NoArvore(
            TipoNo tipo,
            String texto,
            LocalDetalhe local,
            FuncionarioResumo funcionario,
            ArmazemDetalhe armazem,
            PrateleiraDetalhe prateleira) {

        @Override
        public String toString() {
            return texto;
        }
    }

    @FXML private TreeView<NoArvore> arvoreLocais;
    @FXML private Label labelResumo;
    @FXML private Label mensagemEstado;

    @FXML private Label labelTipoSelecionado;
    @FXML private Label labelDetalhesItem;

    @FXML private TextField campoNomeEdificio;
    @FXML private TextArea campoDescricaoLocal;
    @FXML private TextField campoHoraInicio;
    @FXML private TextField campoHoraFim;

    @FXML private Button btnAtualizar;
    @FXML private Button btnExpandir;
    @FXML private Button btnRecolher;
    @FXML private Button btnCriarLocal;
    @FXML private Button btnLimpar;

    private final ApiService apiService = new ApiService();

    @FXML
    private void initialize() {
        arvoreLocais.setRoot(new TreeItem<>(noRaiz()));
        arvoreLocais.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, atual) -> atualizarPainelDetalhes(atual == null ? null : atual.getValue()));
        atualizarPainelDetalhes(null);
        carregarLocais();
    }

    @FXML
    private void onAtualizar() {
        carregarLocais();
    }

    @FXML
    private void onExpandirTudo() {
        definirExpansao(arvoreLocais.getRoot(), true);
    }

    @FXML
    private void onRecolherTudo() {
        TreeItem<NoArvore> raiz = arvoreLocais.getRoot();
        if (raiz == null) {
            return;
        }
        for (TreeItem<NoArvore> filho : raiz.getChildren()) {
            definirExpansao(filho, false);
        }
    }

    @FXML
    private void onLimpar() {
        limparFormulario();
    }

    @FXML
    private void onCriarLocal() {
        String nomeEdificio = textoLimpo(campoNomeEdificio.getText());
        String descricaoLocal = textoLimpo(campoDescricaoLocal.getText());
        String horaInicio = textoLimpo(campoHoraInicio.getText());
        String horaFim = textoLimpo(campoHoraFim.getText());

        if (nomeEdificio == null) {
            Alertas.erro("Dados inválidos", "O nome do edifício é obrigatório.");
            campoNomeEdificio.requestFocus();
            return;
        }

        if (horaInicio != null && !horaValida(horaInicio)) {
            Alertas.erro("Hora de início inválida", "Indique a hora de início no formato HH:mm (ex.: 09:00).");
            campoHoraInicio.requestFocus();
            return;
        }

        if (horaFim != null && !horaValida(horaFim)) {
            Alertas.erro("Hora de fim inválida", "Indique a hora de fim no formato HH:mm (ex.: 18:00).");
            campoHoraFim.requestFocus();
            return;
        }

        CriarLocalPedido pedido = new CriarLocalPedido(
                nomeEdificio,
                descricaoLocal,
                horaInicio,
                horaFim);

        definirOcupado(true);
        mensagemEstado.setText("A criar local...");

        Task<LocalResumoDTO> task = new Task<>() {
            @Override
            protected LocalResumoDTO call() throws Exception {
                String corpo = JsonUtil.MAPPER.writeValueAsString(pedido);
                String resposta = apiService.post("/api/locais", corpo);
                if (resposta == null || resposta.isBlank()) {
                    return null;
                }
                return JsonUtil.MAPPER.readValue(resposta, LocalResumoDTO.class);
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            LocalResumoDTO criado = task.getValue();
            limparFormulario();
            String detalhe = criado != null && criado.id() != null
                    ? "Local criado com o ID " + criado.id() + " (" + criado.nomeEdificio() + ")."
                    : "Local criado com sucesso.";
            mensagemEstado.setText(detalhe);
            Alertas.info("Local criado", detalhe);
            carregarLocais();
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            mensagemEstado.setText("Não foi possível criar o local.");
            Alertas.erro("Não foi possível criar o local", task.getException());
        });

        Thread thread = new Thread(task, "criar-local");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Consulta GET /api/locais/detalhes numa Task em Thread daemon e constrói a árvore.
     */
    private void carregarLocais() {
        definirOcupado(true);
        labelResumo.setText("A carregar...");
        mensagemEstado.setText("A consultar locais detalhados na API...");

        Task<List<LocalDetalhe>> task = new Task<>() {
            @Override
            protected List<LocalDetalhe> call() throws Exception {
                String json = apiService.get("/api/locais/detalhes");
                return JsonUtil.MAPPER.readValue(json, new TypeReference<List<LocalDetalhe>>() {});
            }
        };

        task.setOnSucceeded(event -> {
            definirOcupado(false);
            List<LocalDetalhe> locais = task.getValue();
            construirArvore(locais);
            int total = locais == null ? 0 : locais.size();
            labelResumo.setText(total == 1 ? "1 local" : total + " locais");
            mensagemEstado.setText(total == 0
                    ? "Não existem locais registados na API."
                    : "Locais carregados com sucesso.");
        });

        task.setOnFailed(event -> {
            definirOcupado(false);
            labelResumo.setText("Erro ao carregar");
            mensagemEstado.setText("Não foi possível consultar os locais.");
            Alertas.erro("Não foi possível consultar os locais", task.getException());
        });

        Thread thread = new Thread(task, "carregar-locais-detalhes");
        thread.setDaemon(true);
        thread.start();
    }

    private void construirArvore(List<LocalDetalhe> locais) {
        TreeItem<NoArvore> raiz = new TreeItem<>(noRaiz());
        raiz.setExpanded(true);

        if (locais != null) {
            for (LocalDetalhe local : locais) {
                String tituloLocal = String.format("#%s — %s",
                        valorOuTraco(local.id()),
                        valorOuTraco(local.nomeEdificio()));
                TreeItem<NoArvore> noLocal = new TreeItem<>(noLocal(tituloLocal, local));
                noLocal.setExpanded(true);

                // Descricao e horario
                if (local.descricaoLocal() != null && !local.descricaoLocal().isBlank()) {
                    noLocal.getChildren().add(new TreeItem<>(noInfo("Descrição: " + local.descricaoLocal(), local)));
                }
                noLocal.getChildren().add(new TreeItem<>(noInfo("Horário: " + formatarHorario(local), local)));

                // Funcionarios
                List<FuncionarioResumo> funcionarios = local.funcionarios();
                int totalFuncionarios = funcionarios == null ? 0 : funcionarios.size();
                TreeItem<NoArvore> noFuncionarios = new TreeItem<>(
                        noInfo("Funcionários (" + totalFuncionarios + ")", local));
                noFuncionarios.setExpanded(totalFuncionarios > 0);
                if (funcionarios == null || funcionarios.isEmpty()) {
                    noFuncionarios.getChildren().add(new TreeItem<>(noInfo("(Sem funcionários atribuídos)", local)));
                } else {
                    for (FuncionarioResumo f : funcionarios) {
                        noFuncionarios.getChildren().add(new TreeItem<>(noFuncionario(formatarFuncionario(f), local, f)));
                    }
                }
                noLocal.getChildren().add(noFuncionarios);

                // Armazens e prateleiras
                List<ArmazemDetalhe> armazens = local.armazens();
                int totalArmazens = armazens == null ? 0 : armazens.size();
                TreeItem<NoArvore> noArmazens = new TreeItem<>(
                        noInfo("Armazéns (" + totalArmazens + ")", local));
                noArmazens.setExpanded(totalArmazens > 0);
                if (armazens == null || armazens.isEmpty()) {
                    noArmazens.getChildren().add(new TreeItem<>(noInfo("(Sem armazéns registados)", local)));
                } else {
                    for (ArmazemDetalhe armazem : armazens) {
                        TreeItem<NoArvore> noArmazem = new TreeItem<>(
                                noArmazem(formatarArmazem(armazem), local, armazem));
                        noArmazem.setExpanded(true);
                        List<PrateleiraDetalhe> prateleiras = armazem.prateleiras();
                        if (prateleiras == null || prateleiras.isEmpty()) {
                            noArmazem.getChildren().add(new TreeItem<>(noInfo("(Sem prateleiras)", local)));
                        } else {
                            for (PrateleiraDetalhe p : prateleiras) {
                                noArmazem.getChildren().add(new TreeItem<>(
                                        noPrateleira(formatarPrateleira(p), local, armazem, p)));
                            }
                        }
                        noArmazens.getChildren().add(noArmazem);
                    }
                }
                noLocal.getChildren().add(noArmazens);

                raiz.getChildren().add(noLocal);
            }
        }

        arvoreLocais.setRoot(raiz);
        arvoreLocais.getSelectionModel().clearSelection();
        atualizarPainelDetalhes(null);
    }

    private void atualizarPainelDetalhes(NoArvore no) {
        if (no == null || no.tipo() == TipoNo.RAIZ) {
            labelTipoSelecionado.setText("Sem seleção");
            labelDetalhesItem.setText(
                    "Selecione um local, funcionário, armazém ou prateleira na árvore para consultar os respetivos detalhes.");
            return;
        }

        switch (no.tipo()) {
            case LOCAL -> {
                LocalDetalhe local = no.local();
                int numFuncionarios = local.funcionarios() == null ? 0 : local.funcionarios().size();
                int numArmazens = local.armazens() == null ? 0 : local.armazens().size();
                labelTipoSelecionado.setText("Local");
                StringBuilder sb = new StringBuilder();
                sb.append("ID: #").append(valorOuTraco(local.id()))
                        .append("  |  Edifício: ").append(valorOuTraco(local.nomeEdificio()))
                        .append("\nHorário: ").append(formatarHorario(local))
                        .append("\nDescrição: ").append(
                                textoLimpo(local.descricaoLocal()) == null ? "Sem descrição" : local.descricaoLocal().trim())
                        .append("\nResumo: ").append(numFuncionarios)
                        .append(numFuncionarios == 1 ? " funcionário, " : " funcionários, ")
                        .append(numArmazens)
                        .append(numArmazens == 1 ? " armazém." : " armazéns.");
                labelDetalhesItem.setText(sb.toString());
            }
            case ARMAZEM -> {
                ArmazemDetalhe armazem = no.armazem();
                LocalDetalhe local = no.local();
                int numPrateleiras = armazem.prateleiras() == null ? 0 : armazem.prateleiras().size();
                labelTipoSelecionado.setText("Armazém");
                StringBuilder sb = new StringBuilder();
                sb.append("ID: #").append(valorOuTraco(armazem.id()))
                        .append("  |  Nome: ").append(valorOuTraco(armazem.nome()));
                if (local != null) {
                    sb.append("\nLocal: #").append(valorOuTraco(local.id()))
                            .append(" — ").append(valorOuTraco(local.nomeEdificio()));
                }
                if (textoLimpo(armazem.descricao()) != null) {
                    sb.append("\nDescrição: ").append(armazem.descricao().trim());
                }
                sb.append("\nPrateleiras: ").append(numPrateleiras);
                labelDetalhesItem.setText(sb.toString());
            }
            case PRATELEIRA -> {
                PrateleiraDetalhe prateleira = no.prateleira();
                ArmazemDetalhe armazem = no.armazem();
                LocalDetalhe local = no.local();
                labelTipoSelecionado.setText("Prateleira");
                StringBuilder sb = new StringBuilder();
                sb.append("ID: #").append(valorOuTraco(prateleira.id()))
                        .append("  |  Código: ").append(valorOuTraco(prateleira.codigo()));
                if (armazem != null) {
                    sb.append("\nArmazém: #").append(valorOuTraco(armazem.id()))
                            .append(" — ").append(valorOuTraco(armazem.nome()));
                }
                if (local != null) {
                    sb.append("  |  Local: ").append(valorOuTraco(local.nomeEdificio()));
                }
                if (textoLimpo(prateleira.descricao()) != null) {
                    sb.append("\nDescrição: ").append(prateleira.descricao().trim());
                }
                sb.append("\nOcupação: ")
                        .append(prateleira.ocupacao() == null ? "—" : prateleira.ocupacao())
                        .append(" / ")
                        .append(prateleira.capacidade() == null ? "—" : prateleira.capacidade());
                if (Boolean.TRUE.equals(prateleira.cheia())) {
                    sb.append(" (CHEIA)");
                }
                labelDetalhesItem.setText(sb.toString());
            }
            case FUNCIONARIO -> {
                FuncionarioResumo f = no.funcionario();
                LocalDetalhe local = no.local();
                labelTipoSelecionado.setText("Funcionário");
                StringBuilder sb = new StringBuilder();
                sb.append("ID: #").append(valorOuTraco(f.id()))
                        .append("  |  Nome: ").append(valorOuTraco(f.nomeUtilizador()))
                        .append("\nEmail: ").append(valorOuTraco(f.email()))
                        .append("  |  Contacto: ").append(valorOuTraco(f.contacto()));
                if (local != null) {
                    sb.append("\nLocal atribuído: #").append(valorOuTraco(local.id()))
                            .append(" — ").append(valorOuTraco(local.nomeEdificio()));
                }
                labelDetalhesItem.setText(sb.toString());
            }
            case INFO -> {
                labelTipoSelecionado.setText("Informação");
                String texto = no.texto();
                if (no.local() != null) {
                    texto = texto + "\nLocal: #" + valorOuTraco(no.local().id())
                            + " — " + valorOuTraco(no.local().nomeEdificio());
                }
                labelDetalhesItem.setText(texto);
            }
            default -> {
                labelTipoSelecionado.setText("Sem seleção");
                labelDetalhesItem.setText("");
            }
        }
    }

    private String formatarHorario(LocalDetalhe local) {
        String inicio = textoLimpo(local.horaInicio());
        String fim = textoLimpo(local.horaFim());
        if (inicio == null && fim == null) {
            return "Não definido";
        }
        return (inicio == null ? "?" : inicio) + " – " + (fim == null ? "?" : fim);
    }

    private String formatarFuncionario(FuncionarioResumo f) {
        StringBuilder sb = new StringBuilder();
        sb.append("#").append(valorOuTraco(f.id())).append(" — ").append(valorOuTraco(f.nomeUtilizador()));
        if (f.email() != null && !f.email().isBlank()) {
            sb.append(" | ").append(f.email());
        }
        if (f.contacto() != null) {
            sb.append(" | Tel.: ").append(f.contacto());
        }
        return sb.toString();
    }

    private String formatarArmazem(ArmazemDetalhe a) {
        StringBuilder sb = new StringBuilder("Armazém #")
                .append(valorOuTraco(a.id()))
                .append(" — ")
                .append(valorOuTraco(a.nome()));
        if (a.descricao() != null && !a.descricao().isBlank()) {
            sb.append(" (").append(a.descricao()).append(")");
        }
        int numPrateleiras = a.prateleiras() == null ? 0 : a.prateleiras().size();
        sb.append(" [").append(numPrateleiras)
                .append(numPrateleiras == 1 ? " prateleira]" : " prateleiras]");
        return sb.toString();
    }

    private String formatarPrateleira(PrateleiraDetalhe p) {
        StringBuilder sb = new StringBuilder("Prateleira #")
                .append(valorOuTraco(p.id()));
        if (p.codigo() != null && !p.codigo().isBlank()) {
            sb.append(" — ").append(p.codigo());
        }
        if (p.descricao() != null && !p.descricao().isBlank()) {
            sb.append(" (").append(p.descricao()).append(")");
        }
        if (p.ocupacao() != null || p.capacidade() != null) {
            sb.append(" | Ocupação: ")
                    .append(p.ocupacao() == null ? "?" : p.ocupacao())
                    .append("/")
                    .append(p.capacidade() == null ? "?" : p.capacidade());
        }
        if (Boolean.TRUE.equals(p.cheia())) {
            sb.append(" [CHEIA]");
        }
        return sb.toString();
    }

    private void definirExpansao(TreeItem<NoArvore> item, boolean expandido) {
        if (item == null) {
            return;
        }
        item.setExpanded(expandido);
        for (TreeItem<NoArvore> filho : item.getChildren()) {
            definirExpansao(filho, expandido);
        }
    }

    private void definirOcupado(boolean ocupado) {
        btnAtualizar.setDisable(ocupado);
        btnCriarLocal.setDisable(ocupado);
        btnLimpar.setDisable(ocupado);
        btnExpandir.setDisable(ocupado);
        btnRecolher.setDisable(ocupado);
    }

    private void limparFormulario() {
        campoNomeEdificio.clear();
        campoDescricaoLocal.clear();
        campoHoraInicio.clear();
        campoHoraFim.clear();
    }

    private static NoArvore noRaiz() {
        return new NoArvore(TipoNo.RAIZ, "Locais", null, null, null, null);
    }

    private static NoArvore noLocal(String texto, LocalDetalhe local) {
        return new NoArvore(TipoNo.LOCAL, texto, local, null, null, null);
    }

    private static NoArvore noFuncionario(String texto, LocalDetalhe local, FuncionarioResumo funcionario) {
        return new NoArvore(TipoNo.FUNCIONARIO, texto, local, funcionario, null, null);
    }

    private static NoArvore noArmazem(String texto, LocalDetalhe local, ArmazemDetalhe armazem) {
        return new NoArvore(TipoNo.ARMAZEM, texto, local, null, armazem, null);
    }

    private static NoArvore noPrateleira(
            String texto, LocalDetalhe local, ArmazemDetalhe armazem, PrateleiraDetalhe prateleira) {
        return new NoArvore(TipoNo.PRATELEIRA, texto, local, null, armazem, prateleira);
    }

    private static NoArvore noInfo(String texto, LocalDetalhe local) {
        return new NoArvore(TipoNo.INFO, texto, local, null, null, null);
    }

    private static String textoLimpo(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }

    private static boolean horaValida(String hora) {
        return hora.matches("^([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$");
    }

    private static String valorOuTraco(Object valor) {
        if (valor == null) {
            return "—";
        }
        String texto = valor.toString().trim();
        return texto.isEmpty() ? "—" : texto;
    }
}

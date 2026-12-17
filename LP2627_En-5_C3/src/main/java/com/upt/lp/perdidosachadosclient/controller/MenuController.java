package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * controla o menu principal e a navegacao
 */
public class MenuController {

    /** nome do perfil no topo do menu lateral */
    @FXML
    private Label labelPerfil;

    /** perfil e nome do utilizador na barra de topo */
    @FXML
    private Label labelUtilizador;

    /** caminho da pagina atual */
    @FXML
    private Label tituloPagina;

    /** caixa com os botoes do menu lateral */
    @FXML
    private VBox menuBotoes;

    /** area central onde as paginas sao mostradas */
    @FXML
    private StackPane areaConteudo;

    /** tipo da api do utilizador autenticado */
    private String perfilAtual;

    /** nome do botao e caminho do fxml da pagina */
    private final Map<String, String> paginas = criarPaginas();

    /** nome do botao e icone mostrado */
    private final Map<String, String> icones = criarIcones();

    /**
     * cria o mapa das paginas
     * as paginas dos restantes elementos sao acrescentadas quando forem integradas
     *
     * @return mapa com o nome do botao e o caminho do fxml
     */
    private Map<String, String> criarPaginas() {

        Map<String, String> mapa = new HashMap<>();

        // paginas de afonso coelho

        mapa.put("Objetos",
                "/views/objetos/gestao-objetos.fxml");

        mapa.put("Correspondências",
                "/views/objetos/correspondencias.fxml");

        mapa.put("Objetos disponíveis",
                "/views/objetos/objetos-disponiveis.fxml");

        mapa.put("Os meus objetos",
                "/views/objetos/meus-objetos.fxml");

        mapa.put("Arquivo",
                "/views/objetos/arquivo.fxml");

        // paginas de david henriques

        mapa.put("Utilizadores",
                "/views/admin/utilizadores.fxml");

        mapa.put("A minha conta",
                "/views/cliente/minha-conta.fxml");

        // paginas de locais, pontos locky e cacifos (filipe neves)

        mapa.put("Locais",
                "/views/admin/locais.fxml");

        mapa.put("Pontos Locky e cacifos",
                "/views/admin/pontos-locky.fxml");

        mapa.put("Preparar cacifos",
                "/views/funcionario/preparar-cacifos.fxml");

        mapa.put("Locais e Pontos Locky",
                "/views/cliente/locais-locky.fxml");

        // paginas de armazens e prateleiras (tiago saraiva)

        mapa.put("Armazéns e prateleiras",
                "/views/locais/locais.fxml");

        return mapa;
    }

    /**
     * cria o mapa dos icones
     *
     * @return mapa com o nome do botao e o icone
     */
    private Map<String, String> criarIcones() {

        Map<String, String> mapa = new HashMap<>();

        mapa.put("Início", "⌂");
        mapa.put("Utilizadores", "♙");
        mapa.put("Locais", "▤");
        mapa.put("Armazéns e prateleiras", "▣");
        mapa.put("Pontos Locky e cacifos", "▥");
        mapa.put("Arquivo", "▣");
        mapa.put("Objetos", "◇");
        mapa.put("Correspondências", "↔");
        mapa.put("Reclamações", "▱");
        mapa.put("Agendamentos", "▦");
        mapa.put("Preparar cacifos", "▥");
        mapa.put("Objetos disponíveis", "◇");
        mapa.put("Os meus objetos", "◇");
        mapa.put("Levantamentos", "▥");
        mapa.put("Locais e Pontos Locky", "▤");
        mapa.put("A minha conta", "♙");

        return mapa;
    }

    /**
     * inicializa a navegacao e o menu
     */
    @FXML
    private void initialize() {

        Navegacao.definirAreaConteudo(areaConteudo);
        Navegacao.definirMenu(this::mostrarPagina);

        if (Sessao.estaAtiva()) {

            configurarPerfil(
                    Sessao.getPerfil(),
                    Sessao.getNome());
        }
    }

    /**
     * configura o menu de acordo com o perfil
     * um tipo desconhecido nao recebe menu
     *
     * @param perfil tipo do utilizador na api
     * @param nome nome do utilizador
     */
    public void configurarPerfil(String perfil, String nome) {

        perfilAtual = Perfis.normalizar(perfil);

        menuBotoes.getChildren().clear();

        if (perfilAtual == null) {

            labelPerfil.setText("");
            labelUtilizador.setText(nome);
            tituloPagina.setText("");

            areaConteudo.getChildren().setAll(
                    new Label("Tipo de utilizador desconhecido."));

            return;
        }

        String apresentado = Perfis.nomeApresentado(perfilAtual);

        labelPerfil.setText(apresentado.toUpperCase());

        labelUtilizador.setText(apresentado + " | " + nome);

        adicionarBotao("Início");

        switch (perfilAtual) {

        case Perfis.ADMIN:

            adicionarBotao("Utilizadores");
            adicionarBotao("Locais");
            adicionarBotao("Armazéns e prateleiras");
            adicionarBotao("Pontos Locky e cacifos");
            adicionarBotao("Arquivo");

            break;

        case Perfis.FUNCIONARIO:

            adicionarBotao("Objetos");
            adicionarBotao("Correspondências");
            adicionarBotao("Reclamações");
            adicionarBotao("Agendamentos");
            adicionarBotao("Preparar cacifos");

            break;

        case Perfis.CLIENTE:

            adicionarBotao("Objetos disponíveis");
            adicionarBotao("Os meus objetos");
            adicionarBotao("Reclamações");
            adicionarBotao("Levantamentos");
            adicionarBotao("Locais e Pontos Locky");
            adicionarBotao("Agendamentos");
            adicionarBotao("A minha conta");

            break;

        default:
            break;
        }

        mostrarPagina("Início");
    }

    /**
     * adiciona um botao ao menu lateral
     *
     * @param nome texto do botao
     */
    private void adicionarBotao(String nome) {

        Button botao = new Button(nome);

        Label icone = new Label(
                icones.getOrDefault(nome, "•"));

        icone.getStyleClass().add("menu-icone");

        botao.setGraphic(icone);

        botao.getStyleClass().add("menu-botao");

        botao.setMaxWidth(Double.MAX_VALUE);

        botao.setWrapText(true);

        botao.setMinHeight(Region.USE_PREF_SIZE);

        botao.setOnAction(event -> mostrarPagina(nome));

        menuBotoes.getChildren().add(botao);
    }

    /**
     * devolve o dashboard do perfil atual
     *
     * @return caminho do fxml do dashboard
     */
    private String paginaInicio() {

        if (Perfis.ADMIN.equals(perfilAtual)) {
            return "/views/common/dashboard-admin.fxml";
        }

        if (Perfis.FUNCIONARIO.equals(perfilAtual)) {
            return "/views/common/dashboard-funcionario.fxml";
        }

        return "/views/common/dashboard-cliente.fxml";
    }

    /**
     * devolve a pagina de agendamentos do perfil atual
     *
     * @return caminho do fxml ou null para o administrador
     */
    private String paginaAgendamentos() {

        if (Perfis.CLIENTE.equals(perfilAtual)) {
            return "/views/cliente/agendamentos.fxml";
        }

        if (Perfis.FUNCIONARIO.equals(perfilAtual)) {
            return "/views/funcionario/agendamentos.fxml";
        }

        return null;
    }

    /**
     * devolve a pagina de reclamacoes do perfil atual
     *
     * @return caminho do fxml ou null para o administrador
     */
    private String paginaReclamacoes() {

        if (Perfis.CLIENTE.equals(perfilAtual)) {
            return "/views/reclamacao/minhas_reclamacoes.fxml";
        }

        if (Perfis.FUNCIONARIO.equals(perfilAtual)) {
            return "/views/reclamacao/gestao_reclamacoes_funcionario.fxml";
        }

        return null;
    }

    /**
     * apresenta a pagina selecionada
     * so abre paginas que existem no menu do perfil
     *
     * @param nome nome do botao do menu
     */
    private void mostrarPagina(String nome) {

        if (perfilAtual == null || !Sessao.estaAtiva()) {
            return;
        }

        boolean permitido = menuBotoes.getChildren().stream()
                .anyMatch(elemento ->
                        elemento instanceof Button botao
                        && botao.getText().equals(nome));

        if (!permitido) {
            mostrarErro("Página não disponível para este perfil.");
            return;
        }

        tituloPagina.setText(
                (Perfis.nomeApresentado(perfilAtual)
                + " / " + nome).toUpperCase());

        String caminho;

        if ("Início".equals(nome)) {

            caminho = paginaInicio();

        } else if ("Agendamentos".equals(nome)) {

            caminho = paginaAgendamentos();

        } else if ("Reclamações".equals(nome)) {

            caminho = paginaReclamacoes();

        } else if ("Levantamentos".equals(nome) && Perfis.CLIENTE.equals(perfilAtual)) {

            caminho = "/views/reclamacao/levantamentos.fxml";

        } else {

            caminho = paginas.get(nome);
        }

        if (caminho != null) {

            carregarPagina(caminho);

        } else {

            areaConteudo.getChildren().clear();

            Label texto = new Label(nome);

            texto.getStyleClass().add("titulo");

            areaConteudo.getChildren().add(texto);
        }

        for (var elemento : menuBotoes.getChildren()) {

            if (elemento instanceof Button botao) {

                botao.getStyleClass().remove("menu-botao-ativo");

                if (botao.getText().equals(nome)) {

                    botao.getStyleClass().add("menu-botao-ativo");
                }
            }
        }
    }

    /**
     * carrega uma pagina na area central
     *
     * @param caminho caminho do ficheiro fxml
     */
    public void carregarPagina(String caminho) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(caminho));

            Parent pagina = loader.load();

            areaConteudo.getChildren().setAll(pagina);

        } catch (IOException | RuntimeException e) {

            mostrarErro(
                    "Erro ao carregar a página: " + e.getMessage());
        }
    }

    /**
     * termina a sessao e regressa ao login
     */
    @FXML
    private void onTerminarSessao() {

        Sessao.terminar();

        Navegacao.definirAreaConteudo(null);
        Navegacao.definirMenu(null);

        Stage stage = (Stage)
                tituloPagina.getScene().getWindow();

        try {

            Navegacao.abrir(
                    stage, "/views/common/login.fxml");

        } catch (IOException e) {

            mostrarErro(
                    "Erro ao abrir o login: " + e.getMessage());
        }
    }

    /**
     * apresenta uma mensagem de erro
     *
     * @param detalhe texto do erro
     */
    private void mostrarErro(String detalhe) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setHeaderText("Navegação");
        alert.setContentText(detalhe);
        alert.showAndWait();
    }
}
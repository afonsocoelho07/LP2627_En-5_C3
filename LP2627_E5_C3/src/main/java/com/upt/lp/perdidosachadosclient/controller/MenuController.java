package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;
import javafx.scene.Parent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * controller do menu principal
 * cria os botoes de cada perfil e mostra as paginas na area central
 * as paginas dos colegas ficam preparadas com o nome do botao
 */
public class MenuController {

    /** texto com o perfil do utilizador no menu lateral */
    @FXML
    private Label labelPerfil;

    /** texto com o perfil e o nome do utilizador na barra de topo */
    @FXML
    private Label labelUtilizador;

    /** caminho da pagina aberta por exemplo funcionario objetos */
    @FXML
    private Label tituloPagina;

    /** caixa onde ficam os botoes do menu */
    @FXML
    private VBox menuBotoes;

    /** area central onde as paginas sao mostradas */
    @FXML
    private StackPane areaConteudo;

    /** tipo do utilizador na api */
    private String perfilAtual;

    /**
     * liga o nome de cada botao ao ficheiro fxml da pagina
     * cada elemento da equipa acrescenta aqui as suas paginas
     */
    private final Map<String, String> paginas = criarPaginas();

    /**
     * liga o nome de cada botao a um icone simples
     */
    private final Map<String, String> icones = criarIcones();

    /**
     * cria o mapa das paginas
     * o inicio e escolhido conforme o perfil ao mostrar a pagina
     *
     * @return mapa com o nome do botao e o caminho do fxml
     */
    private Map<String, String> criarPaginas() {

        Map<String, String> mapa = new HashMap<>();

        // objetos correspondencias e arquivo de afonso coelho
        mapa.put("Objetos", "/views/objetos/gestao-objetos.fxml");
        mapa.put("Correspondências", "/views/objetos/correspondencias.fxml");
        mapa.put("Objetos disponíveis", "/views/objetos/objetos-disponiveis.fxml");
        mapa.put("Os meus objetos", "/views/objetos/meus-objetos.fxml");
        mapa.put("Arquivo", "/views/objetos/arquivo.fxml");

        // os colegas acrescentam aqui as suas paginas

        return mapa;
    }

    /**
     * cria o mapa dos icones do menu
     *
     * @return mapa com o nome do botao e o icone
     */
    private Map<String, String> criarIcones() {

        Map<String, String> mapa = new HashMap<>();

        mapa.put("Início", "⌂");
        mapa.put("Utilizadores", "♙");
        mapa.put("Locais", "▤");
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
        mapa.put("A minha conta", "♙");

        return mapa;
    }

    /**
     * chamado pelo javafx depois de carregar o fxml
     * regista a area central e configura o menu da sessao
     */
    @FXML
    private void initialize() {

        // permite que outras paginas abram paginas na area central
        Navegacao.definirAreaConteudo(areaConteudo);

        // permite que os dashboards abram paginas do menu
        Navegacao.definirMenu(this::mostrarPagina);

        // com sessao ativa cria o menu do perfil
        if (Sessao.estaAtiva()) {
            configurarPerfil(
                    Sessao.getPerfil(),
                    Sessao.getNome());
        }
    }

    /**
     * cria os botoes do menu de acordo com o perfil
     *
     * @param perfil tipo do utilizador na api admin funcionario ou cliente
     * @param nome nome do utilizador
     */
    public void configurarPerfil(String perfil, String nome) {

        perfilAtual = Perfis.normalizar(perfil);

        // apaga os botoes anteriores
        menuBotoes.getChildren().clear();

        // um tipo desconhecido nao recebe menu
        if (perfilAtual == null) {
            labelPerfil.setText("");
            labelUtilizador.setText(nome);
            tituloPagina.setText("");
            areaConteudo.getChildren().setAll(
                    new Label("Tipo de utilizador desconhecido."));
            return;
        }

        // mostra o perfil e o nome como nas imagens
        String apresentado = Perfis.nomeApresentado(perfilAtual);
        labelPerfil.setText(apresentado.toUpperCase());
        labelUtilizador.setText(apresentado + " | " + nome);

        adicionarBotao("Início");

        // botoes de cada perfil
        switch (perfilAtual) {

        case Perfis.ADMIN:

            adicionarBotao("Utilizadores");
            adicionarBotao("Locais");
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
            adicionarBotao("Agendamentos");
            adicionarBotao("A minha conta");

            break;

        default:
            break;
        }

        // abre o inicio por defeito
        mostrarPagina("Início");
    }

    /**
     * cria um botao no menu lateral
     *
     * @param nome texto do botao
     */
    private void adicionarBotao(String nome) {

        Button botao = new Button(nome);

        // icone simples antes do texto
        Label icone = new Label(icones.getOrDefault(nome, "•"));
        icone.getStyleClass().add("menu-icone");
        botao.setGraphic(icone);

        // aplica o estilo do menu
        botao.getStyleClass().add("menu-botao");
        botao.setMaxWidth(Double.MAX_VALUE);

        // nomes longos passam para a linha seguinte como nas imagens
        botao.setWrapText(true);
        botao.setMinHeight(Region.USE_PREF_SIZE);

        // ao carregar abre a pagina com o mesmo nome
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
     * mostra a pagina escolhida no menu
     *
     * @param nome nome do botao carregado
     */
    private void mostrarPagina(String nome) {

        // sem perfil valido nao abre paginas
        if (perfilAtual == null) {
            return;
        }

        // caminho mostrado por cima da pagina por exemplo funcionario objetos
        tituloPagina.setText((Perfis.nomeApresentado(perfilAtual)
                + " / " + nome).toUpperCase());

        // procura o ficheiro fxml da pagina
        String caminho = nome.equals("Início") ? paginaInicio() : paginas.get(nome);

        if (caminho != null) {

            carregarPagina(caminho);

        } else {

            // pagina de um colega ainda sem fxml mostra apenas o nome
            areaConteudo.getChildren().clear();

            Label texto = new Label(nome);
            texto.getStyleClass().add("titulo");

            areaConteudo.getChildren().add(texto);
        }

        // marca o botao da pagina aberta
        for (var elemento : menuBotoes.getChildren()) {

            Button botao = (Button) elemento;

            botao.getStyleClass().remove("menu-botao-ativo");

            if (botao.getText().equals(nome)) {
                botao.getStyleClass().add("menu-botao-ativo");
            }
        }
    }

    /**
     * carrega um ficheiro fxml na area central
     *
     * @param caminho caminho do ficheiro fxml
     */
    public void carregarPagina(String caminho) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(caminho));

            Parent pagina = loader.load();

            areaConteudo.getChildren().setAll(pagina);

        } catch (IOException | IllegalStateException e) {

            // mostra o erro se a pagina nao abrir
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Erro ao carregar a página");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * chamado ao carregar em terminar sessao
     * apaga a sessao e volta ao login
     */
    @FXML
    private void onTerminarSessao() {

        Sessao.terminar();

        Stage stage = (Stage) tituloPagina.getScene().getWindow();

        try {

            Navegacao.abrir(stage, "/views/common/login.fxml");

        } catch (IOException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Erro ao abrir o login");
            alert.showAndWait();
        }
    }
}

package com.upt.lp.perdidosachadosclient.util;

import java.io.IOException;
import java.util.function.Consumer;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * trata da mudanca entre paginas da aplicacao
 * abre janelas completas e paginas dentro da area central do menu
 */
public class Navegacao {

    /** area central do menu onde as paginas sao mostradas */
    private static StackPane areaConteudo;

    /** metodo do menu que abre uma pagina pelo nome do botao */
    private static Consumer<String> abrirMenu;

    /**
     * abre um ficheiro fxml numa janela e aplica o css comum
     *
     * @param stage janela onde a pagina e mostrada
     * @param caminho caminho do ficheiro fxml
     * @throws IOException quando o ficheiro fxml nao pode ser carregado
     */
    public static void abrir(Stage stage, String caminho)
            throws IOException {

        // le o ficheiro fxml e cria a pagina
        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Scene scene = new Scene(loader.load());

        // aplica o css comum a toda a janela
        scene.getStylesheets().add(
                Navegacao.class.getResource("/css/style.css")
                        .toExternalForm());

        // mostra a pagina na janela
        stage.setScene(scene);
        stage.show();
    }

    /**
     * abre um ficheiro fxml numa janela de dialogo e aplica o css comum
     * a janela bloqueia a janela principal ate ser fechada
     *
     * @param owner janela que abre o dialogo
     * @param caminho caminho do ficheiro fxml
     * @param titulo titulo da janela de dialogo
     * @throws IOException quando o ficheiro fxml nao pode ser carregado
     */
    public static void abrirDialogo(
            Window owner,
            String caminho,
            String titulo) throws IOException {

        // le o ficheiro fxml e cria a pagina
        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Scene scene = new Scene(loader.load());

        // aplica o css comum ao dialogo
        scene.getStylesheets().add(
                Navegacao.class.getResource("/css/style.css")
                        .toExternalForm());

        // cria a janela de dialogo sobre a janela principal
        Stage dialogo = new Stage();

        dialogo.setTitle(titulo);
        dialogo.initOwner(owner);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setScene(scene);
        dialogo.setResizable(false);
        dialogo.showAndWait();
    }

    /**
     * guarda a area central do menu
     * e chamado pelo menu quando e carregado
     *
     * @param area area central do menu
     */
    public static void definirAreaConteudo(StackPane area) {
        areaConteudo = area;
    }

    /**
     * guarda o metodo do menu que abre uma pagina pelo nome
     * e chamado pelo menu quando e carregado
     *
     * @param metodo metodo que recebe o nome do botao
     */
    public static void definirMenu(Consumer<String> metodo) {
        abrirMenu = metodo;
    }

    /**
     * abre uma pagina do menu como se o botao fosse carregado
     * usado pelos acessos rapidos dos dashboards
     *
     * @param nome nome do botao do menu
     */
    public static void abrirPaginaMenu(String nome) {
        if (abrirMenu != null) {
            abrirMenu.accept(nome);
        }
    }

    /**
     * carrega uma pagina na area central do menu
     * devolve o controller para a pagina anterior lhe passar dados
     *
     * @param <T> tipo do controller da pagina
     * @param caminho caminho do ficheiro fxml
     * @return controller da pagina carregada
     * @throws IOException quando a pagina nao pode ser carregada
     */
    public static <T> T carregarConteudo(String caminho)
            throws IOException {

        // sem area central nao e possivel mostrar a pagina
        if (areaConteudo == null) {
            throw new IOException("A área de conteúdo não está disponível");
        }

        // le o ficheiro fxml
        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Parent pagina = loader.load();

        // troca a pagina mostrada na area central
        areaConteudo.getChildren().setAll(pagina);

        // devolve o controller criado pelo fxml
        return loader.getController();
    }

    /**
     * mostra na area central uma pagina ja carregada
     *
     * @param pagina pagina a mostrar
     * @throws IOException quando a area central nao esta disponivel
     */
    public static void mostrarConteudo(Parent pagina) throws IOException {

        // sem area central nao e possivel mostrar a pagina
        if (areaConteudo == null) {
            throw new IOException("A área de conteúdo não está disponível");
        }

        areaConteudo.getChildren().setAll(pagina);
    }
}

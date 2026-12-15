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
 * trata da navegacao entre paginas e janelas
 */
public class Navegacao {

    private static StackPane areaConteudo;
    private static Consumer<String> abrirMenu;

    /**
     * abre uma pagina na janela principal
     */
    public static void abrir(Stage stage, String caminho)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                Navegacao.class.getResource("/css/style.css")
                        .toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    /**
     * abre uma janela de dialogo
     */
    public static void abrirDialogo(
            Window owner,
            String caminho,
            String titulo) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                Navegacao.class.getResource("/css/style.css")
                        .toExternalForm());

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
     */
    public static void definirAreaConteudo(StackPane area) {
        areaConteudo = area;
    }

    /**
     * guarda o metodo de navegacao do menu
     */
    public static void definirMenu(Consumer<String> metodo) {
        abrirMenu = metodo;
    }

    /**
     * abre uma pagina atraves do menu
     */
    public static void abrirPaginaMenu(String nome) {

        if (abrirMenu != null) {
            abrirMenu.accept(nome);
        }
    }

    /**
     * carrega uma pagina na area central
     */
    public static <T> T carregarConteudo(String caminho)
            throws IOException {

        if (areaConteudo == null) {
            throw new IOException(
                    "A área de conteúdo não está disponível");
        }

        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Parent pagina = loader.load();

        areaConteudo.getChildren().setAll(pagina);

        return loader.getController();
    }

    /**
     * apresenta uma pagina ja carregada
     */
    public static void mostrarConteudo(Parent pagina)
            throws IOException {

        if (areaConteudo == null) {
            throw new IOException(
                    "A área de conteúdo não está disponível");
        }

        areaConteudo.getChildren().setAll(pagina);
    }
}
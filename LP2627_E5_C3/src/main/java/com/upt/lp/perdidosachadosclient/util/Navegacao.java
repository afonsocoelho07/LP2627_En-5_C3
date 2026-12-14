package com.upt.lp.perdidosachadosclient.util;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * Utilitário de navegação entre cenas e vistas FXML da aplicação JavaFX.
 */
public class Navegacao {

    /**
     * Abre uma vista FXML completa no {@link Stage} indicado aplicando a folha de estilos comum.
     *
     * @param stage janela principal onde a cena será apresentada
     * @param caminho caminho do recurso FXML na classpath
     * @throws IOException caso ocorra falha ao carregar o FXML ou a folha de estilos
     */
    public static void abrir(Stage stage, String caminho)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                Navegacao.class.getResource("/CSS/style.css")
                        .toExternalForm());

        stage.setScene(scene);
        stage.show();
    }

    /**
     * Carrega uma vista FXML no contentor central ({@code #areaConteudo}) da janela atual,
     * ou abre uma nova janela caso o contentor não esteja presente na cena.
     *
     * @param origem nó da cena atual usado para localizar o contentor ou a janela
     * @param caminho caminho do recurso FXML a carregar
     */
    public static void abrirVista(Node origem, String caminho) {
        if (origem == null || origem.getScene() == null) {
            return;
        }
        Object conteudo = origem.getScene().lookup("#areaConteudo");
        if (conteudo instanceof Pane painelConteudo) {
            try {
                FXMLLoader loader = new FXMLLoader(
                        Navegacao.class.getResource(caminho));
                Parent vista = loader.load();
                painelConteudo.getChildren().setAll(vista);
                return;
            } catch (IOException e) {
                mostrarErroNavegacao(caminho, e.getMessage());
                return;
            }
        }
        if (origem.getScene().getWindow() instanceof Stage stage) {
            try {
                abrir(stage, caminho);
            } catch (IOException e) {
                mostrarErroNavegacao(caminho, e.getMessage());
            }
        }
    }

    private static void mostrarErroNavegacao(String caminho, String detalhe) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro de navegação");
        alert.setHeaderText("Não foi possível abrir: " + caminho);
        alert.setContentText(detalhe);
        alert.showAndWait();
    }
}

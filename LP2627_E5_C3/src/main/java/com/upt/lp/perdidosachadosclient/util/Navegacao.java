package com.upt.lp.perdidosachadosclient.util;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * gere a navegacao entre as janelas da aplicacao
 */
public class Navegacao {

    /**
     * abre uma pagina na janela principal
     *
     * @param stage janela principal
     * @param caminho caminho do ficheiro fxml
     * @throws IOException se ocorrer um erro ao carregar o ficheiro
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
     * abre uma janela de dialogo
     *
     * @param owner janela que abre o dialogo
     * @param caminho caminho do ficheiro fxml
     * @param titulo titulo da janela
     * @throws IOException se ocorrer um erro ao carregar o ficheiro
     */
    public static void abrirDialogo(
            Window owner,
            String caminho,
            String titulo) throws IOException {

        FXMLLoader loader = new FXMLLoader(
                Navegacao.class.getResource(caminho));

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                Navegacao.class.getResource("/CSS/style.css")
                        .toExternalForm());

        Stage dialogo = new Stage();

        dialogo.setTitle(titulo);
        dialogo.initOwner(owner);
        dialogo.initModality(Modality.WINDOW_MODAL);
        dialogo.setScene(scene);
        dialogo.setResizable(false);
        dialogo.showAndWait();
    }
}
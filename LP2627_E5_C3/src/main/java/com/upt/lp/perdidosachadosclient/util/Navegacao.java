package com.upt.lp.perdidosachadosclient.util;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Navegacao {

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
}
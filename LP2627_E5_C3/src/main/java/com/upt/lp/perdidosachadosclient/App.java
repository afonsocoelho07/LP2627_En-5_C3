package com.upt.lp.perdidosachadosclient;

import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        stage.setTitle("Perdidos e Achados UPT");
        stage.setMinWidth(950);
        stage.setMinHeight(550);

        Navegacao.abrir(stage, "/views/common/login.fxml");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
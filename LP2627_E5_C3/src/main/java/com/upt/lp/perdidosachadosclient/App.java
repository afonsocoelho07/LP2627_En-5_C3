package com.upt.lp.perdidosachadosclient;

import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * classe principal da aplicacao javafx
 * abre a janela e mostra o ecra de login
 */
public class App extends Application {

    /**
     * metodo chamado pelo javafx quando a aplicacao arranca
     *
     * @param stage janela principal criada pelo javafx
     * @throws Exception quando nao e possivel abrir o ecra de login
     */
    @Override
    public void start(Stage stage) throws Exception {

        // define o titulo e o tamanho minimo da janela
        stage.setTitle("Perdidos e Achados UPT");
        stage.setMinWidth(950);
        stage.setMinHeight(550);

        // abre o ecra de login
        Navegacao.abrir(stage, "/views/common/login.fxml");
    }

    /**
     * ponto de entrada do programa
     *
     * @param args argumentos da linha de comandos
     */
    public static void main(String[] args) {

        // inicia o javafx
        launch(args);
    }
}

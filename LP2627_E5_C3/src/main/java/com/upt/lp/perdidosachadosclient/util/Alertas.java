package com.upt.lp.perdidosachadosclient.util;

import java.net.ConnectException;
import java.net.http.HttpTimeoutException;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * mostra caixas de dialogo comuns
 * erros informacoes e confirmacoes
 */
public class Alertas {

    /**
     * mostra um erro a partir de uma excecao
     *
     * @param titulo titulo do erro
     * @param erro excecao que aconteceu
     */
    public static void erro(String titulo, Throwable erro) {

        // converte a excecao numa mensagem simples
        erro(titulo, mensagem(erro));
    }

    /**
     * mostra um erro com uma mensagem
     *
     * @param titulo titulo do erro
     * @param mensagem texto do erro
     */
    public static void erro(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    /**
     * mostra uma mensagem de informacao
     *
     * @param titulo titulo da mensagem
     * @param mensagem texto da mensagem
     */
    public static void info(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informação");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    /**
     * pede confirmacao ao utilizador
     *
     * @param titulo pergunta feita ao utilizador
     * @param mensagem explicacao da operacao
     * @return verdadeiro apenas se o utilizador carregar em ok
     */
    public static boolean confirmar(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmação");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);

        // fechar a janela ou cancelar conta como cancelar
        return alert.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * converte uma excecao numa mensagem clara
     *
     * @param erro excecao que aconteceu
     * @return mensagem para mostrar ao utilizador
     */
    public static String mensagem(Throwable erro) {

        // a api nao esta ligada
        if (erro instanceof ConnectException) {
            return "Não foi possível contactar a API. "
                    + "Confirme que a Componente 2 está em execução.";
        }

        // a api demorou demasiado a responder
        if (erro instanceof HttpTimeoutException) {
            return "A API demorou demasiado tempo a responder.";
        }

        // excecao sem mensagem mostra o nome da excecao
        if (erro.getMessage() == null || erro.getMessage().isBlank()) {
            return erro.getClass().getSimpleName();
        }

        return erro.getMessage();
    }
}

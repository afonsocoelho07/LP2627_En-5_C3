package com.upt.lp.perdidosachadosclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private ComboBox<String> tipoUtilizador;

    @FXML
    private TextField emailContacto;

    @FXML
    private PasswordField password;

    @FXML
    private Label mensagem;

    @FXML
    private void initialize() {

        tipoUtilizador.getItems().addAll(
                "Administrador",
                "Funcionário",
                "Cliente");
    }

    @FXML
    private void onLogin() {

        if (tipoUtilizador.getValue() == null) {
            mensagem.setText("Selecione o tipo de utilizador");
            return;
        }

        if (emailContacto.getText().isBlank()) {
            mensagem.setText("Introduza o email ou contacto");
            return;
        }

        if (password.getText().isBlank()) {
            mensagem.setText("Introduza a palavra-passe");
            return;
        }

        mensagem.setText("Autenticação ainda não implementada");
    }

    @FXML
    private void onCriarConta() {
        mensagem.setText("Criação de conta ainda não implementada");
    }
}
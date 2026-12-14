package com.upt.lp.perdidosachadosclient.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * controller do ecra de login
 * a autenticacao com a api fica a cargo do david henriques
 */
public class LoginController {

    /** lista com o tipo de utilizador */
    @FXML
    private ComboBox<String> tipoUtilizador;

    /** campo do email ou contacto */
    @FXML
    private TextField emailContacto;

    /** campo da palavra passe */
    @FXML
    private PasswordField password;

    /** texto onde aparecem as mensagens de erro */
    @FXML
    private Label mensagem;

    /**
     * chamado pelo javafx depois de carregar o fxml
     * preenche a lista de tipos de utilizador
     */
    @FXML
    private void initialize() {

        // tipos de utilizador mostrados na lista
        tipoUtilizador.getItems().addAll(
                "Administrador",
                "Funcionário",
                "Cliente");
    }

    /**
     * chamado ao carregar no botao iniciar sessao
     * valida os campos antes de autenticar
     */
    @FXML
    private void onLogin() {

        // o tipo de utilizador e obrigatorio
        if (tipoUtilizador.getValue() == null) {
            mensagem.setText("Selecione o tipo de utilizador");
            return;
        }

        // o email ou contacto e obrigatorio
        if (emailContacto.getText().isBlank()) {
            mensagem.setText("Introduza o email ou contacto");
            return;
        }

        // a palavra passe e obrigatoria
        if (password.getText().isBlank()) {
            mensagem.setText("Introduza a palavra-passe");
            return;
        }

        // a autenticacao ainda nao foi implementada
        mensagem.setText("Autenticação ainda não implementada");
    }

    /**
     * chamado ao carregar no botao criar conta
     */
    @FXML
    private void onCriarConta() {

        // a criacao de conta ainda nao foi implementada
        mensagem.setText("Criação de conta ainda não implementada");
    }
}

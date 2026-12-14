package com.upt.lp.perdidosachadosclient.controller;

import com.upt.lp.perdidosachadosclient.session.Sessao;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML
    private Label saudacao;

    @FXML
    private Label tituloCartao1;

    @FXML
    private Label tituloCartao2;

    @FXML
    private Label tituloCartao3;

    @FXML
    private Label descricao;

    @FXML
    private void initialize() {

        saudacao.setText("Bem-vindo, " + Sessao.getNome());

        switch (Sessao.getPerfil()) {

        case "Administrador":

            tituloCartao1.setText("Utilizadores");
            tituloCartao2.setText("Total de objetos");
            tituloCartao3.setText("Taxa de entrega");

            descricao.setText(
                    "Gestão de utilizadores, locais, cacifos e arquivo");

            break;

        case "Funcionário":

            tituloCartao1.setText("Objetos em armazém");
            tituloCartao2.setText("Reclamações pendentes");
            tituloCartao3.setText("Agendamentos");

            descricao.setText(
                    "Gestão de objetos, correspondências, reclamações e levantamentos");

            break;

        case "Cliente":

            tituloCartao1.setText("Os meus objetos");
            tituloCartao2.setText("Minhas reclamações");
            tituloCartao3.setText("Meus agendamentos");

            descricao.setText(
                    "Consulte os seus objetos, reclamações e agendamentos");

            break;
        }
    }
}
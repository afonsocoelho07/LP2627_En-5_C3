package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import javafx.scene.Parent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MenuController {

    @FXML
    private Label labelPerfil;

    @FXML
    private Label labelUtilizador;

    @FXML
    private Label tituloPagina;

    @FXML
    private VBox menuBotoes;

    @FXML
    private StackPane areaConteudo;

    @FXML
    private void initialize() {

        if (Sessao.estaAtiva()) {
            configurarPerfil(
                    Sessao.getPerfil(),
                    Sessao.getNome());
        }
    }

    public void configurarPerfil(String perfil, String nome) {

        labelPerfil.setText(perfil);
        labelUtilizador.setText(nome);

        menuBotoes.getChildren().clear();

        adicionarBotao("Dashboard");

        switch (perfil) {

        case "Administrador":

            adicionarBotao("Utilizadores");
            adicionarBotao("Locais");
            adicionarBotao("Pontos Locky e cacifos");
            adicionarBotao("Arquivo");

            break;

        case "Funcionário":

            adicionarBotao("Gestão de objetos");
            adicionarBotao("Correspondências");
            adicionarBotao("Reclamações");
            adicionarBotao("Agendamentos");
            adicionarBotao("Preparar cacifos");

            break;

        case "Cliente":

            adicionarBotao("Objetos disponíveis");
            adicionarBotao("Os meus objetos");
            adicionarBotao("Minhas reclamações");
            adicionarBotao("Meus agendamentos");
            adicionarBotao("Minha conta");

            break;
        }

        mostrarPagina("Dashboard");
    }

    private void adicionarBotao(String nome) {

        Button botao = new Button(nome);

        botao.getStyleClass().add("menu-botao");
        botao.setMaxWidth(Double.MAX_VALUE);

        botao.setOnAction(event -> mostrarPagina(nome));

        menuBotoes.getChildren().add(botao);
    }

    private void mostrarPagina(String nome) {

        tituloPagina.setText(nome);

        if (nome.equals("Dashboard")) {

            carregarPagina("/views/common/dashboard.fxml");

        } else if ("Minhas reclamações".equals(nome)) {

            carregarPagina("/views/reclamacao/minhas_reclamacoes.fxml");

        } else if ("Reclamações".equals(nome)) {

            carregarPagina("/views/reclamacao/gestao_reclamacoes_funcionario.fxml");

        } else {

            areaConteudo.getChildren().clear();

            Label texto = new Label(nome);
            texto.getStyleClass().add("titulo");

            areaConteudo.getChildren().add(texto);
        }

        for (var elemento : menuBotoes.getChildren()) {

            Button botao = (Button) elemento;

            botao.getStyleClass().remove("menu-botao-ativo");

            if (botao.getText().equals(nome)) {
                botao.getStyleClass().add("menu-botao-ativo");
            }
        }
    }

    public void carregarPagina(String caminho) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(caminho));

            Parent pagina = loader.load();

            areaConteudo.getChildren().setAll(pagina);

        } catch (IOException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Erro ao carregar a página");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void onTerminarSessao() {

        Sessao.terminar();

        Stage stage = (Stage) tituloPagina.getScene().getWindow();

        try {

            Navegacao.abrir(stage, "/views/common/login.fxml");

        } catch (IOException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Erro ao abrir o login");
            alert.showAndWait();
        }
    }
}
package com.upt.lp.perdidosachadosclient.controller;

import java.io.IOException;

import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Navegacao;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
  controla a navegação entre as páginas disponíveis para cada perfil
 */
public class MenuController {

    @FXML private Label labelPerfil;
    @FXML private Label labelUtilizador;
    @FXML private Label tituloPagina;
    @FXML private VBox menuBotoes;
    @FXML private StackPane areaConteudo;

    @FXML
    /**
      inicializa os componentes e os dados da página
     */
    private void initialize() {
        if (Sessao.estaAtiva()) {
            configurarPerfil(Sessao.getPerfil(), Sessao.getNome());
        }
    }

    /**
      configura as opções do menu de acordo com o perfil
     */
    public void configurarPerfil(String perfil, String nome) {
        labelPerfil.setText(perfil == null ? "" : perfil.toUpperCase());
        labelUtilizador.setText(nome == null ? "" : nome);
        menuBotoes.getChildren().clear();
        adicionarBotao("Dashboard");

        switch (perfil) {
            case "Administrador" -> {
                adicionarBotao("Utilizadores");
                adicionarBotao("Locais");
                adicionarBotao("Pontos Locky e cacifos");
                adicionarBotao("Arquivo");
            }
            case "Funcionário" -> {
                adicionarBotao("Gestão de objetos");
                adicionarBotao("Correspondências");
                adicionarBotao("Reclamações");
                adicionarBotao("Agendamentos");
                adicionarBotao("Preparar cacifos");
            }
            case "Cliente" -> {
                adicionarBotao("Objetos disponíveis");
                adicionarBotao("Os meus objetos");
                adicionarBotao("Minhas reclamações");
                adicionarBotao("Meus agendamentos");
                adicionarBotao("Minha conta");
            }
            default -> {
                mostrarErro("Perfil sem menu associado.");
                return;
            }
        }
        mostrarPagina("Dashboard");
    }

    /**
      adiciona uma opção de navegação ao menu
     */
    private void adicionarBotao(String nome) {
        Button botao = new Button(nome);
        botao.getStyleClass().add("menu-botao");
        botao.setMaxWidth(Double.MAX_VALUE);
        botao.setOnAction(event -> mostrarPagina(nome));
        menuBotoes.getChildren().add(botao);
    }

    /**
      apresenta a página selecionada no menu
     */
    private void mostrarPagina(String nome) {
        tituloPagina.setText(nome);
        String caminho = switch (nome) {
            case "Dashboard" -> "/views/common/dashboard.fxml";
            case "Utilizadores" -> "/views/admin/utilizadores.fxml";
            case "Meus agendamentos" -> "/views/cliente/agendamentos.fxml";
            case "Minha conta" -> "/views/cliente/minha-conta.fxml";
            case "Agendamentos" -> "/views/funcionario/agendamentos.fxml";
            default -> null; // As restantes páginas pertencem aos outros elementos da equipa.
        };

        if (caminho != null) {
            carregarPagina(caminho);
        } else {
            areaConteudo.getChildren().clear();
            Label texto = new Label(nome);
            texto.getStyleClass().add("titulo");
            areaConteudo.getChildren().add(texto);
        }

        for (var elemento : menuBotoes.getChildren()) {
            if (elemento instanceof Button botao) {
                botao.getStyleClass().remove("menu-botao-ativo");
                if (botao.getText().equals(nome)) botao.getStyleClass().add("menu-botao-ativo");
            }
        }
    }

    /**
      carrega um ficheiro fxml na área de conteúdo
     */
    public void carregarPagina(String caminho) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(caminho));
            Parent pagina = loader.load();
            areaConteudo.getChildren().setAll(pagina);
        } catch (IOException | RuntimeException e) {
            mostrarErro("Erro ao carregar a página: " + e.getMessage());
        }
    }

    @FXML
    /**
      trata a ação solicitada pelo utilizador
     */
    private void onTerminarSessao() {
        Sessao.terminar();
        Stage stage = (Stage) tituloPagina.getScene().getWindow();
        try {
            Navegacao.abrir(stage, "/views/common/login.fxml");
        } catch (IOException e) {
            mostrarErro("Erro ao abrir o login: " + e.getMessage());
        }
    }

    /**
      apresenta uma mensagem de erro ao utilizador
     */
    private void mostrarErro(String detalhe) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Navegação");
        alert.setContentText(detalhe);
        alert.showAndWait();
    }
}

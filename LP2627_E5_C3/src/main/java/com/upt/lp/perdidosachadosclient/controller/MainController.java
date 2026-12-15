package com.upt.lp.perdidosachadosclient.controller;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * controller da pagina de teste inicial main view
 * serviu para testar a ligacao a api e a tabela de objetos
 */
public class MainController {

    /** tabela de objetos */
    @FXML
    private TableView<ObjetoDTO> tabelaObjetos;

    /** coluna do id */
    @FXML
    private TableColumn<ObjetoDTO, Long> colunaId;

    /** coluna da marca */
    @FXML
    private TableColumn<ObjetoDTO, String> colunaMarca;

    /** coluna do tipo */
    @FXML
    private TableColumn<ObjetoDTO, String> colunaTipo;

    /** coluna da cor */
    @FXML
    private TableColumn<ObjetoDTO, String> colunaCor;

    /** coluna do estado */
    @FXML
    private TableColumn<ObjetoDTO, String> colunaEstado;

    /** texto com o resultado da consulta */
    @FXML
    private Label mensagem;

    /** botao que consulta os objetos */
    @FXML
    private Button botaoConsultar;

    /** servico que envia os pedidos a api */
    private final ApiService apiService = new ApiService();

    /** converte o json em objetos java */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * chamado pelo javafx depois de carregar o fxml
     * indica o valor mostrado em cada coluna
     */
    @FXML
    private void initialize() {

        // cada coluna mostra um campo do objeto
        colunaId.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(c.getValue().id()));

        colunaMarca.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().marca()));

        colunaTipo.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().tipo()));

        colunaCor.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().cor()));

        colunaEstado.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().estado()));
    }

    /**
     * chamado ao carregar no botao consultar objetos
     * pede os objetos a api numa task
     */
    @FXML
    private void onConsultar() {

        // desativa o botao enquanto espera
        botaoConsultar.setDisable(true);
        mensagem.setText("A consultar objetos...");

        // task que faz o pedido em segundo plano
        Task<List<ObjetoDTO>> task = new Task<>() {

            /**
             * faz o pedido e converte o json
             *
             * @return lista de objetos
             * @throws Exception quando o pedido falha
             */
            @Override
            protected List<ObjetoDTO> call() throws Exception {

                String json = apiService.get("/api/objetos");

                return objectMapper.readValue(
                        json,
                        new TypeReference<List<ObjetoDTO>>() {});
            }
        };

        // pedido com sucesso mostra os objetos na tabela
        task.setOnSucceeded(event -> {

            tabelaObjetos.getItems().setAll(task.getValue());

            mensagem.setText(
                    "Total de objetos: " + task.getValue().size());

            botaoConsultar.setDisable(false);
        });

        // pedido falhado mostra o erro
        task.setOnFailed(event -> {

            mensagem.setText("Erro ao consultar objetos");
            botaoConsultar.setDisable(false);

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Não foi possível consultar os objetos");
            alert.setContentText(task.getException().getMessage());
            alert.showAndWait();
        });

        // inicia a thread da task
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}

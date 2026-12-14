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

public class MainController {

    @FXML
    private TableView<ObjetoDTO> tabelaObjetos;

    @FXML
    private TableColumn<ObjetoDTO, Long> colunaId;

    @FXML
    private TableColumn<ObjetoDTO, String> colunaMarca;

    @FXML
    private TableColumn<ObjetoDTO, String> colunaTipo;

    @FXML
    private TableColumn<ObjetoDTO, String> colunaCor;

    @FXML
    private TableColumn<ObjetoDTO, String> colunaEstado;

    @FXML
    private Label mensagem;

    @FXML
    private Button botaoConsultar;

    private final ApiService apiService = new ApiService();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @FXML
    private void initialize() {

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

    @FXML
    private void onConsultar() {

        botaoConsultar.setDisable(true);
        mensagem.setText("A consultar objetos...");

        Task<List<ObjetoDTO>> task = new Task<>() {

            @Override
            protected List<ObjetoDTO> call() throws Exception {

                String json = apiService.get("/api/objetos");

                return objectMapper.readValue(
                        json,
                        new TypeReference<List<ObjetoDTO>>() {});
            }
        };

        task.setOnSucceeded(event -> {

            tabelaObjetos.getItems().setAll(task.getValue());

            mensagem.setText(
                    "Total de objetos: " + task.getValue().size());

            botaoConsultar.setDisable(false);
        });

        task.setOnFailed(event -> {

            mensagem.setText("Erro ao consultar objetos");
            botaoConsultar.setDisable(false);

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Não foi possível consultar os objetos");
            alert.setContentText(task.getException().getMessage());
            alert.showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}
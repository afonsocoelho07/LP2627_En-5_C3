package com.upt.lp.perdidosachadosclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Stage;

/**
 * classe apenas para testes locais
 * fica em src test e nao faz parte da aplicacao entregue
 * enquanto o login nao estiver integrado abre o menu com um utilizador real
 * permite testar os perfis admin funcionario e cliente
 * tipos desconhecidos nao sao aceites
 * executar com run as java application
 */
public class TesteSessaoLauncher {

    /**
     * ponto de entrada do teste
     *
     * @param args argumentos da linha de comandos
     */
    public static void main(String[] args) {

        // inicia a aplicacao de teste
        Application.launch(TesteSessaoApp.class, args);
    }

    /**
     * aplicacao javafx de teste
     * mostra os utilizadores da api e inicia a sessao com o escolhido
     */
    public static class TesteSessaoApp extends Application {

        /**
         * dados de um utilizador mostrados na lista
         *
         * @param id identificador do utilizador
         * @param nome nome do utilizador
         * @param tipo tipo de utilizador na api
         */
        private record UtilizadorTeste(Long id, String nome, String tipo) {

            /**
             * texto mostrado na lista de escolha
             *
             * @return id nome e tipo do utilizador
             */
            @Override
            public String toString() {
                return id + " — " + nome + " (" + tipo + ")";
            }
        }

        /**
         * le os utilizadores da api e abre o menu com o escolhido
         *
         * @param stage janela principal
         * @throws Exception quando a janela nao pode ser aberta
         */
        @Override
        public void start(Stage stage) throws Exception {

            try {
                // le todos os utilizadores reais da api
                String json = new ApiService().get("/api/utilizadores");
                JsonNode lista = new ObjectMapper().readTree(json);

                List<UtilizadorTeste> utilizadores = new ArrayList<>();

                for (JsonNode u : lista) {
                    utilizadores.add(new UtilizadorTeste(
                            u.get("id").asLong(),
                            u.get("nomeUtilizador").asText(),
                            u.get("tipoUtilizador").asText()));
                }

                // sem utilizadores nao ha nada para testar
                if (utilizadores.isEmpty()) {
                    mostrarErro("A API não devolveu utilizadores.");
                    return;
                }

                // pede ao utilizador para escolher a conta de teste
                ChoiceDialog<UtilizadorTeste> dialogo =
                        new ChoiceDialog<>(utilizadores.get(0), utilizadores);
                dialogo.setTitle("Teste local");
                dialogo.setHeaderText("Escolha o utilizador para testar "
                        + "(administrador, funcionário ou cliente)");
                dialogo.setContentText("Utilizador:");

                Optional<UtilizadorTeste> escolha = dialogo.showAndWait();

                // cancelar termina o teste
                if (escolha.isEmpty()) {
                    return;
                }

                UtilizadorTeste u = escolha.get();

                // so aceita os tipos admin funcionario e cliente
                if (Perfis.normalizar(u.tipo()) == null) {
                    mostrarErro("Tipo de utilizador desconhecido: " + u.tipo()
                            + ". Só são aceites Admin, Funcionario e Cliente.");
                    return;
                }

                // inicia a sessao com o tipo real da api
                Sessao.iniciar(u.id(), u.nome(), u.tipo());

                // abre o menu principal
                stage.setTitle("Perdidos e Achados UPT (teste local)");
                stage.setMinWidth(950);
                stage.setMinHeight(550);
                Navegacao.abrir(stage, "/views/common/menu.fxml");

            } catch (Exception e) {
                mostrarErro(e.getMessage());
            }
        }

        /**
         * mostra uma mensagem de erro
         *
         * @param texto mensagem a mostrar
         */
        private void mostrarErro(String texto) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Não foi possível iniciar a sessão de teste");
            alert.setContentText(texto);
            alert.showAndWait();
        }

    }
}

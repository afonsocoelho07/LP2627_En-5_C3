package com.upt.lp.perdidosachadosclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;

import com.upt.lp.perdidosachadosclient.dto.UtilizadorDTO;
import com.upt.lp.perdidosachadosclient.service.ApiService;
import com.upt.lp.perdidosachadosclient.session.Sessao;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;
import com.upt.lp.perdidosachadosclient.util.Navegacao;
import com.upt.lp.perdidosachadosclient.util.Perfis;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Stage;

/**
 * classe apenas para testes locais
 * fica em src test e nao faz parte da aplicacao entregue
 * abre o menu com um utilizador real sem passar pelo login
 * guarda tambem o local de trabalho do funcionario devolvido pela api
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
         * utilizador mostrado na lista de escolha
         *
         * @param dados dados completos devolvidos pela api
         */
        private record UtilizadorTeste(UtilizadorDTO dados) {

            /**
             * texto mostrado na lista de escolha
             *
             * @return id nome tipo e local do utilizador
             */
            @Override
            public String toString() {

                // o local so aparece quando existe
                String local = dados.nomeLocalTrabalho() == null
                        ? "" : " - " + dados.nomeLocalTrabalho();

                return dados.id() + " — " + dados.nomeUtilizador()
                        + " (" + dados.tipoUtilizador() + ")" + local;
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
                List<UtilizadorDTO> lista = JsonUtil.MAPPER.readValue(
                        json, new TypeReference<List<UtilizadorDTO>>() { });

                List<UtilizadorTeste> utilizadores = new ArrayList<>();

                for (UtilizadorDTO u : lista) {
                    utilizadores.add(new UtilizadorTeste(u));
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

                UtilizadorDTO u = escolha.get().dados();

                // so aceita os tipos admin funcionario e cliente
                if (Perfis.normalizar(u.tipoUtilizador()) == null) {
                    mostrarErro("Tipo de utilizador desconhecido: "
                            + u.tipoUtilizador()
                            + ". Só são aceites Admin, Funcionario e Cliente.");
                    return;
                }

                // inicia a sessao como no login
                // guarda o tipo real e o local de trabalho da api
                Sessao.iniciar(u);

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

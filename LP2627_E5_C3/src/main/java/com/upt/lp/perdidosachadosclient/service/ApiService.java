package com.upt.lp.perdidosachadosclient.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * trata da comunicacao http com a api rest
 * envia pedidos get post put patch e delete
 * devolve a resposta em texto json
 */
public class ApiService {

    /** endereco base da api */
    private static final String BASE_URL = "http://localhost:8080";

    /** cliente http do java que envia os pedidos */
    private final HttpClient client = HttpClient.newHttpClient();

    /** usado para ler a mensagem de erro da api */
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * envia um pedido get
     *
     * @param path caminho do pedido na api
     * @return corpo da resposta em json
     * @throws IOException quando a api devolve erro ou nao responde
     * @throws InterruptedException quando o pedido e interrompido
     */
    public String get(String path)
            throws IOException, InterruptedException {
        return enviar("GET", path, null);
    }

    /**
     * envia um pedido post
     *
     * @param path caminho do pedido na api
     * @param json corpo do pedido ou null quando nao tem corpo
     * @return corpo da resposta em json
     * @throws IOException quando a api devolve erro ou nao responde
     * @throws InterruptedException quando o pedido e interrompido
     */
    public String post(String path, String json)
            throws IOException, InterruptedException {
        return enviar("POST", path, json);
    }

    /**
     * envia um pedido put
     *
     * @param path caminho do pedido na api
     * @param json corpo do pedido ou null quando nao tem corpo
     * @return corpo da resposta em json
     * @throws IOException quando a api devolve erro ou nao responde
     * @throws InterruptedException quando o pedido e interrompido
     */
    public String put(String path, String json)
            throws IOException, InterruptedException {
        return enviar("PUT", path, json);
    }

    /**
     * envia um pedido patch
     *
     * @param path caminho do pedido na api
     * @param json corpo do pedido ou null quando nao tem corpo
     * @return corpo da resposta em json
     * @throws IOException quando a api devolve erro ou nao responde
     * @throws InterruptedException quando o pedido e interrompido
     */
    public String patch(String path, String json)
            throws IOException, InterruptedException {
        return enviar("PATCH", path, json);
    }

    /**
     * envia um pedido delete
     *
     * @param path caminho do pedido na api
     * @return corpo da resposta em json
     * @throws IOException quando a api devolve erro ou nao responde
     * @throws InterruptedException quando o pedido e interrompido
     */
    public String delete(String path)
            throws IOException, InterruptedException {
        return enviar("DELETE", path, null);
    }

    /**
     * monta e envia o pedido http e verifica o codigo da resposta
     *
     * @param metodo metodo http
     * @param path caminho do pedido na api
     * @param json corpo do pedido ou null
     * @return corpo da resposta em json
     * @throws IOException quando a resposta nao e de sucesso
     * @throws InterruptedException quando o pedido e interrompido
     */
    private String enviar(String metodo, String path, String json)
            throws IOException, InterruptedException {

        // monta o pedido com o endereco o tempo limite e o tipo aceite
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json");

        // com corpo indica que o conteudo e json
        if (json != null) {
            builder.header("Content-Type", "application/json");
            builder.method(metodo,
                    HttpRequest.BodyPublishers.ofString(json));
        } else {
            builder.method(metodo,
                    HttpRequest.BodyPublishers.noBody());
        }

        // envia o pedido e espera pela resposta
        HttpResponse<String> response = client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString());

        // codigos fora da gama 200 sao erros
        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new IOException(
                    "Erro HTTP " + response.statusCode()
                    + mensagemDaApi(response.body()));
        }

        return response.body();
    }

    /**
     * le a mensagem do corpo de erro devolvido pela api
     * os erros gerais da api usam o campo message
     * os erros dos agendamentos usam o campo erro
     *
     * @param corpo corpo da resposta de erro
     * @return mensagem da api ou texto vazio
     */
    private String mensagemDaApi(String corpo) {

        // sem corpo nao ha mensagem
        if (corpo == null || corpo.isBlank()) {
            return "";
        }

        try {
            JsonNode resposta = objectMapper.readTree(corpo);

            // procura primeiro o campo message e depois o campo erro
            for (String campo : new String[] {"message", "erro"}) {

                JsonNode mensagem = resposta.get(campo);

                if (mensagem != null && !mensagem.asText().isBlank()) {
                    return ": " + mensagem.asText();
                }
            }

        } catch (IOException e) {
            // o corpo nao e json e fica apenas o codigo http
        }

        return "";
    }
}

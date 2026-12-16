package com.upt.lp.perdidosachadosclient.service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.upt.lp.perdidosachadosclient.dto.CorrespondenciaRequest;
import com.upt.lp.perdidosachadosclient.dto.EstatisticaEntregas;
import com.upt.lp.perdidosachadosclient.dto.LocalTrabalhoDTO;
import com.upt.lp.perdidosachadosclient.dto.ObjetoDTO;
import com.upt.lp.perdidosachadosclient.dto.ObjetoRequest;

/**
 * reune os pedidos a api sobre objetos correspondencias e arquivo
 * usa o apiservice para enviar os pedidos
 * usa o jackson para converter o json em objetos java
 * os controllers so tratam da interface
 */
public class ObjetoService {

    /** servico comum que envia os pedidos http */
    private final ApiService apiService = new ApiService();

    /** converte json em objetos java e objetos java em json */
    private final ObjectMapper objectMapper = new ObjectMapper();

    // consultas com get

    /**
     * lista todos os objetos
     * pedido get api objetos
     *
     * @return lista de objetos
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ObjetoDTO> listarTodos()
            throws IOException, InterruptedException {
        return lerLista(apiService.get("/api/objetos"));
    }

    /**
     * consulta um objeto pelo id
     * pedido get api objetos id
     *
     * @param id identificador do objeto
     * @return objeto encontrado
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO obter(Long id)
            throws IOException, InterruptedException {
        return objectMapper.readValue(
                apiService.get("/api/objetos/" + id), ObjetoDTO.class);
    }

    /**
     * pesquisa objetos pelo criterio escolhido
     * usa os pedidos de pesquisa por marca tipo cor estado ou palavra
     *
     * @param criterio marca tipo cor estado ou palavra chave
     * @param valor valor a procurar
     * @return lista de objetos encontrados
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ObjetoDTO> pesquisar(String criterio, String valor)
            throws IOException, InterruptedException {

        // um valor com barra como doado eliminado nao vai no caminho do url
        // o servidor pode rejeitar a barra codificada com erro 400
        // por isso usa a lista de todos os objetos e compara o campo
        // sem distinguir maiusculas tal como as pesquisas da api
        // a palavra chave vai como parametro e aceita a barra
        if (valor.contains("/")) {
            switch (criterio) {
                case "Marca":
                    return filtrarTodos(ObjetoDTO::marca, valor);
                case "Tipo":
                    return filtrarTodos(ObjetoDTO::tipo, valor);
                case "Cor":
                    return filtrarTodos(ObjetoDTO::cor, valor);
                case "Estado":
                    return listarPorEstado(valor);
                default:
                    break;
            }
        }

        // escolhe o caminho da api conforme o criterio
        String caminho = switch (criterio) {
            case "Marca" -> "/api/objetos/marca/" + codificarCaminho(valor);
            case "Tipo" -> "/api/objetos/tipo/" + codificarCaminho(valor);
            case "Cor" -> "/api/objetos/cor/" + codificarCaminho(valor);
            case "Estado" -> "/api/objetos/estado/" + codificarCaminho(valor);
            case "Palavra-chave" -> "/api/objetos/pesquisa?palavra="
                    + URLEncoder.encode(valor, StandardCharsets.UTF_8);
            default -> throw new IllegalArgumentException(
                    "Critério de pesquisa inválido: " + criterio);
        };

        return lerLista(apiService.get(caminho));
    }

    /**
     * lista os objetos num estado
     * pedido get api objetos estado
     * um estado com barra como doado eliminado nao vai no caminho do url
     * nesse caso compara o estado de todos os objetos sem distinguir maiusculas
     *
     * @param estado estado a procurar
     * @return lista de objetos nesse estado
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ObjetoDTO> listarPorEstado(String estado)
            throws IOException, InterruptedException {

        // o servidor pode rejeitar a barra codificada com erro 400
        if (estado.contains("/")) {
            return filtrarTodos(ObjetoDTO::estado, estado);
        }

        return lerLista(apiService.get(
                "/api/objetos/estado/" + codificarCaminho(estado)));
    }

    /**
     * lista os objetos disponiveis para o cliente
     * pedido get api objetos disponiveis
     *
     * @return lista de objetos disponiveis
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ObjetoDTO> listarDisponiveis()
            throws IOException, InterruptedException {
        return lerLista(apiService.get("/api/objetos/disponiveis"));
    }

    /**
     * lista os objetos de um utilizador
     * relacao um para muitos entre utilizador e objetos
     *
     * @param utilizadorId identificador do utilizador
     * @return lista de objetos do utilizador
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ObjetoDTO> listarDoUtilizador(Long utilizadorId)
            throws IOException, InterruptedException {
        return lerLista(apiService.get(
                "/api/objetos/utilizador/" + utilizadorId));
    }

    /**
     * consulta os objetos arquivados
     * a api so permite ao administrador
     *
     * @param administradorId identificador do administrador
     * @return lista de objetos arquivados
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ObjetoDTO> consultarArquivo(Long administradorId)
            throws IOException, InterruptedException {
        return lerLista(apiService.get(
                "/api/arquivo?utilizadorId=" + administradorId));
    }

    /**
     * obtem a percentagem de entregas calculada pela api
     *
     * @return percentagem de entregas
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public double obterTaxaEntregas()
            throws IOException, InterruptedException {
        return objectMapper.readValue(
                apiService.get("/api/objetos/estatisticas/entregas"),
                Double.class);
    }

    /**
     * obtem a estatistica de entregas
     * usa o total de get api objetos e a taxa do pedido de estatistica
     *
     * @return total de objetos e percentagem de entregas
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public EstatisticaEntregas obterEstatisticaEntregas()
            throws IOException, InterruptedException {
        int total = listarTodos().size();
        double taxa = obterTaxaEntregas();
        return new EstatisticaEntregas(total, taxa);
    }

    /**
     * obtem o local de trabalho do funcionario
     * pedido get api utilizadores id
     *
     * @param funcionarioId identificador do funcionario
     * @return dados do local de trabalho
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public LocalTrabalhoDTO obterLocalTrabalho(Long funcionarioId)
            throws IOException, InterruptedException {
        return objectMapper.readValue(
                apiService.get("/api/utilizadores/" + funcionarioId),
                LocalTrabalhoDTO.class);
    }

    /**
     * obtem o nome de cada edificio
     * usado para mostrar o local de recolha ao cliente
     *
     * @return mapa com o id e o nome de cada edificio
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public Map<Long, String> obterNomesLocais()
            throws IOException, InterruptedException {

        // le a lista de locais como arvore json
        JsonNode locais = objectMapper.readTree(apiService.get("/api/locais"));

        Map<Long, String> nomes = new HashMap<>();

        // guarda o id e o nome de cada edificio
        for (JsonNode local : locais) {
            nomes.put(local.get("id").asLong(),
                    local.get("nomeEdificio").asText());
        }

        return nomes;
    }

    // registo e edicao com post e put

    /**
     * regista um objeto perdido pelo cliente
     * pedido post api objetos
     *
     * @param pedido dados do objeto
     * @return objeto criado pela api
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO registarPerdido(ObjetoRequest pedido)
            throws IOException, InterruptedException {
        return lerObjeto(apiService.post("/api/objetos",
                objectMapper.writeValueAsString(pedido)));
    }

    /**
     * regista um objeto encontrado pelo funcionario
     * a api escolhe a prateleira do local de trabalho
     *
     * @param pedido dados do objeto
     * @return objeto criado pela api
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO registarEncontrado(ObjetoRequest pedido)
            throws IOException, InterruptedException {
        return lerObjeto(apiService.post("/api/objetos/encontrados",
                objectMapper.writeValueAsString(pedido)));
    }

    /**
     * atualiza a data marca tipo e cor de um objeto
     * pedido put api objetos id
     *
     * @param id identificador do objeto
     * @param pedido novos dados
     * @return objeto atualizado
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO atualizar(Long id, ObjetoRequest pedido)
            throws IOException, InterruptedException {
        return lerObjeto(apiService.put("/api/objetos/" + id,
                objectMapper.writeValueAsString(pedido)));
    }

    // operacoes do funcionario

    /**
     * associa um objeto perdido a um objeto encontrado
     * pedido post api objetos associacoes
     *
     * @param perdidoId identificador do objeto perdido
     * @param encontradoId identificador do objeto encontrado
     * @param funcionarioId identificador do funcionario
     * @return objeto perdido atualizado
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO associar(Long perdidoId, Long encontradoId,
            Long funcionarioId)
            throws IOException, InterruptedException {
        return lerObjeto(apiService.post(
                "/api/objetos/" + perdidoId + "/associacoes/" + encontradoId
                + "?funcionarioId=" + funcionarioId, null));
    }

    /**
     * remove a associacao de um objeto perdido
     * pedido delete api objetos associacoes
     *
     * @param perdidoId identificador do objeto perdido
     * @param funcionarioId identificador do funcionario
     * @return objeto perdido atualizado
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO desassociar(Long perdidoId, Long funcionarioId)
            throws IOException, InterruptedException {
        return lerObjeto(apiService.delete(
                "/api/objetos/" + perdidoId + "/associacoes"
                + "?funcionarioId=" + funcionarioId));
    }

    /**
     * arquiva um objeto com o estado concluido
     * pedido put api objetos arquivo
     *
     * @param objetoId identificador do objeto
     * @param funcionarioId identificador do funcionario
     * @return objeto arquivado
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO arquivar(Long objetoId, Long funcionarioId)
            throws IOException, InterruptedException {
        return lerObjeto(apiService.put(
                "/api/objetos/" + objetoId + "/arquivo"
                + "?funcionarioId=" + funcionarioId, null));
    }

    /**
     * define o destino final do objeto
     * operacao conjunta em que o estado passa a doado eliminado
     *
     * @param objetoId identificador do objeto
     * @param funcionarioId identificador do funcionario
     * @return objeto atualizado
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ObjetoDTO definirDestinoFinal(Long objetoId, Long funcionarioId)
            throws IOException, InterruptedException {
        return lerObjeto(apiService.put(
                "/api/objetos/" + objetoId + "/destino-final"
                + "?funcionarioId=" + funcionarioId, null));
    }

    /**
     * pede a api para verificar os objetos expirados
     * a operacao e global e afeta todos os locais
     *
     * @return numero de objetos expirados
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public int verificarExpiracoes()
            throws IOException, InterruptedException {
        return objectMapper.readValue(
                apiService.post("/api/objetos/expiracoes", null),
                Integer.class);
    }

    /**
     * pesquisa objetos em armazem iguais ao objeto procurado
     * pedido post api correspondencias
     *
     * @param pedido marca cor tipo e local
     * @return lista de objetos correspondentes
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ObjetoDTO> pesquisarCorrespondencias(
            CorrespondenciaRequest pedido)
            throws IOException, InterruptedException {
        return lerLista(apiService.post("/api/correspondencias",
                objectMapper.writeValueAsString(pedido)));
    }

    // metodos auxiliares

    /**
     * le todos os objetos e mantem os que tem o campo igual ao valor
     * a comparacao ignora maiusculas como nas pesquisas da api
     *
     * @param campo campo do objeto a comparar
     * @param valor valor procurado
     * @return lista de objetos com o campo igual ao valor
     * @throws IOException quando a api devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    private List<ObjetoDTO> filtrarTodos(Function<ObjetoDTO, String> campo,
            String valor) throws IOException, InterruptedException {
        return listarTodos().stream()
                .filter(o -> valor.equalsIgnoreCase(campo.apply(o)))
                .toList();
    }

    /**
     * converte um json com uma lista de objetos
     *
     * @param json texto json
     * @return lista de objetos
     * @throws IOException quando o json e invalido
     */
    private List<ObjetoDTO> lerLista(String json) throws IOException {
        return objectMapper.readValue(json,
                new TypeReference<List<ObjetoDTO>>() {});
    }

    /**
     * converte um json com um objeto
     *
     * @param json texto json
     * @return objeto lido
     * @throws IOException quando o json e invalido
     */
    private ObjetoDTO lerObjeto(String json) throws IOException {
        return objectMapper.readValue(json, ObjetoDTO.class);
    }

    /**
     * codifica um valor colocado no caminho do url
     * por exemplo espacos e acentos passam a codigos validos
     *
     * @param valor texto a codificar
     * @return texto codificado
     */
    private String codificarCaminho(String valor) {

        // o urlencoder troca espacos por mais e no caminho tem de ser 20
        return URLEncoder.encode(valor, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}

package com.upt.lp.perdidosachadosclient.service;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.upt.lp.perdidosachadosclient.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

/**
 * comunica com os pedidos de reclamacoes da componente anterior
 */
public class ReclamacaoService {

    /** servico que comunica com a api */
    private final ApiService api = new ApiService();

    /**
     * consulta as reclamacoes do cliente
     *
     * @param id identificador do cliente
     * @return reclamacoes do cliente
     * @throws Exception quando o pedido falha
     */
    public List<ReclamacaoDTO> listarDoCliente(Long id) throws Exception {
        List<ReclamacaoDTO> lista = JsonUtil.MAPPER.readValue(
                api.get("/api/reclamacoes"), new TypeReference<List<ReclamacaoDTO>>() {});
        return lista.stream().filter(r -> id.equals(r.utilizadorId())).toList();
    }

    /**
     * consulta os pontos com cacifos livres no local de recolha
     *
     * @param localId identificador do local
     * @return pontos disponiveis
     * @throws Exception quando o pedido falha
     */
    public List<Ponto> listarPontos(Long localId) throws Exception {
        List<Ponto> pontos = JsonUtil.MAPPER.readValue(api.get("/api/locais/pontos-locky"),
                new TypeReference<List<Ponto>>() {});
        return pontos.stream()
                .filter(p -> localId.equals(p.localId()) && p.cacifosLivres() > 0)
                .toList();
    }

    /**
     * dados de um ponto locky devolvidos pela api
     *
     * @param id identificador do registo
     * @param nome nome do ponto
     * @param descricao descricao da operacao ou do ponto
     * @param localId identificador do local
     * @param nomeLocal nome do local
     * @param totalCacifos numero total de cacifos
     * @param cacifosLivres numero de cacifos livres
     */
    public record Ponto(Long id, String nome, String descricao, Long localId,
            String nomeLocal, int totalCacifos, long cacifosLivres) {
        /**
         * apresenta o nome do ponto e o numero de cacifos livres
         *
         * @return descricao do ponto locky
         */
        @Override
        public String toString() {
            return nome + " (" + nomeLocal + ") — " + cacifosLivres + " livres";
        }
    }

    /**
     * escolhe o levantamento presencial ou locky
     *
     * @param id identificador da reclamacao
     * @param clienteId identificador do cliente
     * @param presencial indica se o levantamento e presencial
     * @param destinoId identificador do local ou ponto locky
     * @return resumo do levantamento
     * @throws Exception quando o pedido falha
     */
    public JsonNode escolher(Long id, Long clienteId, boolean presencial, Long destinoId)
            throws Exception {
        String modalidade = presencial ? "presencial" : "locky";
        String parametro = presencial ? "localId" : "pontoId";
        return JsonUtil.MAPPER.readTree(api.post("/api/reclamacoes/" + id
                + "/levantamento/" + modalidade + "?utilizadorId=" + clienteId
                + "&" + parametro + "=" + destinoId, null));
    }

    /**
     * consulta o levantamento de uma reclamacao
     *
     * @param id identificador da reclamacao
     * @param clienteId identificador do cliente
     * @return estado atual do levantamento
     * @throws Exception quando o pedido falha
     */
    public JsonNode consultarLevantamento(Long id, Long clienteId) throws Exception {
        return JsonUtil.MAPPER.readTree(api.get("/api/reclamacoes/" + id
                + "/levantamento?utilizadorId=" + clienteId));
    }
}

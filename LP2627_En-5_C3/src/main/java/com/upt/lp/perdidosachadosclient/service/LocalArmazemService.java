package com.upt.lp.perdidosachadosclient.service;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.upt.lp.perdidosachadosclient.dto.ArmazemDTO;
import com.upt.lp.perdidosachadosclient.dto.LocalDetalheDTO;
import com.upt.lp.perdidosachadosclient.dto.LocalResumoDTO;
import com.upt.lp.perdidosachadosclient.dto.PrateleiraDTO;
import com.upt.lp.perdidosachadosclient.util.JsonUtil;

/**
 * Reune os pedidos HTTP relativos a edificios, armazens e prateleiras.
 * Reutiliza o ApiService comum e o ObjectMapper partilhado em JsonUtil.
 */
public class LocalArmazemService {

    /** Servico comum de comunicacao HTTP com a API. */
    private final ApiService apiService = new ApiService();

    /**
     * Conjunto dos dados reais devolvidos pela API para montar a arvore.
     *
     * @param edificios lista de edificios
     * @param armazens lista de armazens
     * @param prateleiras lista de prateleiras
     */
    public record EstruturaLocais(
            List<LocalResumoDTO> edificios,
            List<ArmazemDTO> armazens,
            List<PrateleiraDTO> prateleiras) {
    }

    /**
     * Carrega edificios, armazens e prateleiras a partir dos endpoints da API.
     *
     * @return estrutura completa com dados reais da API
     * @throws IOException quando a API devolve erro ou nao responde
     * @throws InterruptedException quando o pedido e interrompido
     */
    public EstruturaLocais carregarEstrutura()
            throws IOException, InterruptedException {
        List<LocalResumoDTO> edificios = listarEdificios();
        List<ArmazemDTO> armazens = listarArmazens();
        List<PrateleiraDTO> prateleiras = listarPrateleiras();
        return new EstruturaLocais(edificios, armazens, prateleiras);
    }

    /**
     * Lista todos os edificios existentes (GET /api/locais).
     *
     * @return lista de edificios
     * @throws IOException quando a API devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<LocalResumoDTO> listarEdificios()
            throws IOException, InterruptedException {
        String json = apiService.get("/api/locais");
        return JsonUtil.MAPPER.readValue(
                json, new TypeReference<List<LocalResumoDTO>>() {});
    }

    /**
     * Lista todos os armazens existentes (GET /api/armazens).
     *
     * @return lista de armazens
     * @throws IOException quando a API devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<ArmazemDTO> listarArmazens()
            throws IOException, InterruptedException {
        String json = apiService.get("/api/armazens");
        return JsonUtil.MAPPER.readValue(
                json, new TypeReference<List<ArmazemDTO>>() {});
    }

    /**
     * Cria um novo armazem associado a um edificio (POST /api/armazens).
     *
     * @param nomeArmazem nome do armazem
     * @param localId id do edificio associado
     * @return armazem criado devolvido pela API
     * @throws IOException quando a API devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ArmazemDTO criarArmazem(String nomeArmazem, Long localId)
            throws IOException, InterruptedException {
        ArmazemDTO pedido = new ArmazemDTO(null, nomeArmazem, localId);
        String json = JsonUtil.MAPPER.writeValueAsString(pedido);
        String resposta = apiService.post("/api/armazens", json);
        return JsonUtil.MAPPER.readValue(resposta, ArmazemDTO.class);
    }

    /**
     * Atualiza o nome e o edificio de um armazem (PUT /api/armazens/{id}).
     *
     * @param id identificador do armazem
     * @param nomeArmazem novo nome
     * @param localId novo edificio associado
     * @return armazem atualizado devolvido pela API
     * @throws IOException quando a API devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public ArmazemDTO atualizarArmazem(Long id, String nomeArmazem, Long localId)
            throws IOException, InterruptedException {
        ArmazemDTO pedido = new ArmazemDTO(id, nomeArmazem, localId);
        String json = JsonUtil.MAPPER.writeValueAsString(pedido);
        String resposta = apiService.put("/api/armazens/" + id, json);
        return JsonUtil.MAPPER.readValue(resposta, ArmazemDTO.class);
    }

    /**
     * Elimina um armazem e as suas prateleiras vazias (DELETE /api/armazens/{id}).
     *
     * @param id identificador do armazem
     * @throws IOException quando a API devolve erro (ex.: 409 Conflict)
     * @throws InterruptedException quando o pedido e interrompido
     */
    public void eliminarArmazem(Long id)
            throws IOException, InterruptedException {
        apiService.delete("/api/armazens/" + id);
    }

    /**
     * Lista todas as prateleiras existentes (GET /api/prateleiras).
     *
     * @return lista de prateleiras
     * @throws IOException quando a API devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public List<PrateleiraDTO> listarPrateleiras()
            throws IOException, InterruptedException {
        String json = apiService.get("/api/prateleiras");
        return JsonUtil.MAPPER.readValue(
                json, new TypeReference<List<PrateleiraDTO>>() {});
    }

    /**
     * Cria uma nova prateleira associada a um armazem (POST /api/prateleiras).
     *
     * @param codigoPrateleira codigo da prateleira
     * @param lotacaoPrateleira capacidade maxima (> 0)
     * @param armazemId id do armazem associado
     * @return prateleira criada devolvida pela API
     * @throws IOException quando a API devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public PrateleiraDTO criarPrateleira(
            String codigoPrateleira,
            int lotacaoPrateleira,
            Long armazemId)
            throws IOException, InterruptedException {
        PrateleiraDTO pedido = new PrateleiraDTO(
                null, codigoPrateleira, lotacaoPrateleira, armazemId);
        String json = JsonUtil.MAPPER.writeValueAsString(pedido);
        String resposta = apiService.post("/api/prateleiras", json);
        return JsonUtil.MAPPER.readValue(resposta, PrateleiraDTO.class);
    }

    /**
     * Verifica atraves de GET /api/locais/detalhes se alguma prateleira
     * do armazem indicado contem objetos armazenados.
     *
     * @param armazemId identificador do armazem
     * @return verdadeiro se existir pelo menos um objeto numa prateleira
     * @throws IOException quando a API devolve erro
     * @throws InterruptedException quando o pedido e interrompido
     */
    public boolean armazemContemObjetos(Long armazemId)
            throws IOException, InterruptedException {
        String json = apiService.get("/api/locais/detalhes");
        List<LocalDetalheDTO> detalhes = JsonUtil.MAPPER.readValue(
                json, new TypeReference<List<LocalDetalheDTO>>() {});

        for (LocalDetalheDTO local : detalhes) {
            if (local.armazens() == null) {
                continue;
            }
            for (LocalDetalheDTO.ArmazemDetalheDTO armazem : local.armazens()) {
                if (armazemId.equals(armazem.id()) && armazem.prateleiras() != null) {
                    for (LocalDetalheDTO.PrateleiraDetalheDTO p : armazem.prateleiras()) {
                        if (p.ocupacao() > 0) {
                            return true;
                        }
                    }
                    return false;
                }
            }
        }
        return false;
    }
}

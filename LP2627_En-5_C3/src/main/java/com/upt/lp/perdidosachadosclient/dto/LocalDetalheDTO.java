package com.upt.lp.perdidosachadosclient.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Estrutura devolvida por GET /api/locais/detalhes.
 * Usada para verificar a ocupacao das prateleiras antes de eliminar um armazem.
 *
 * @param id identificador do edificio
 * @param nomeEdificio nome do edificio
 * @param armazens lista de armazens do edificio
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LocalDetalheDTO(
        Long id,
        String nomeEdificio,
        List<ArmazemDetalheDTO> armazens) {

    /**
     * Armazem com as suas prateleiras e ocupacao.
     *
     * @param id identificador do armazem
     * @param nomeArmazem nome do armazem
     * @param prateleiras prateleiras do armazem
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ArmazemDetalheDTO(
            Long id,
            String nomeArmazem,
            List<PrateleiraDetalheDTO> prateleiras) {
    }

    /**
     * Prateleira com a lotacao e o numero de objetos armazenados.
     *
     * @param id identificador da prateleira
     * @param codigoPrateleira codigo da prateleira
     * @param lotacao capacidade maxima
     * @param ocupacao numero atual de objetos na prateleira
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PrateleiraDetalheDTO(
            Long id,
            String codigoPrateleira,
            int lotacao,
            long ocupacao) {
    }
}

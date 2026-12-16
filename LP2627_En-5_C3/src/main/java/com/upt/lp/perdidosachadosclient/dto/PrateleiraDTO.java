package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Dados de uma prateleira trocados com a API.
 *
 * @param id identificador da prateleira
 * @param codigoPrateleira codigo identificador da prateleira
 * @param lotacaoPrateleira capacidade maxima de objetos
 * @param armazemId identificador do armazem associado
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PrateleiraDTO(
        Long id,
        String codigoPrateleira,
        Integer lotacaoPrateleira,
        Long armazemId) {
}

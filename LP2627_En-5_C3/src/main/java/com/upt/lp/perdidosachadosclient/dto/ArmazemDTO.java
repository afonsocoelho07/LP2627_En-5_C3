package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Dados de um armazem trocados com a API.
 *
 * @param id identificador do armazem
 * @param nomeArmazem nome do armazem
 * @param localId identificador do edificio associado
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ArmazemDTO(
        Long id,
        String nomeArmazem,
        Long localId) {

    /**
     * Texto apresentado nas ComboBox de armazens.
     *
     * @return id e nome do armazem
     */
    @Override
    public String toString() {
        return id + " — " + nomeArmazem;
    }
}

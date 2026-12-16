package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * dados essenciais de um edificio devolvidos pela api
 *
 * @param id identificador do local
 * @param nomeEdificio nome do edificio
 * @param descricaoLocal descricao do local
 * @param horaInicio hora de abertura
 * @param horaFim hora de fecho
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LocalResumoDTO(
        Long id,
        String nomeEdificio,
        String descricaoLocal,
        String horaInicio,
        String horaFim) {

    /**
     * texto mostrado nas listas de edificios
     *
     * @return id e nome do edificio
     */
    @Override
    public String toString() {
        return id + " — " + nomeEdificio;
    }
}

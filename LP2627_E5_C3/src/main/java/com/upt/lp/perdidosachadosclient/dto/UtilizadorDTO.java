package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * dados de um utilizador devolvidos pela api
 *
 * @param id identificador do utilizador
 * @param tipoUtilizador tipo da api admin funcionario ou cliente
 * @param password palavra passe do utilizador
 * @param nomeUtilizador nome do utilizador
 * @param email email do utilizador
 * @param contacto contacto do utilizador
 * @param localTrabalhoId local de trabalho do funcionario ou null
 * @param nomeLocalTrabalho nome do local de trabalho ou null
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilizadorDTO(
        Long id,
        String tipoUtilizador,
        String password,
        String nomeUtilizador,
        String email,
        Integer contacto,
        Long localTrabalhoId,
        String nomeLocalTrabalho) {
}

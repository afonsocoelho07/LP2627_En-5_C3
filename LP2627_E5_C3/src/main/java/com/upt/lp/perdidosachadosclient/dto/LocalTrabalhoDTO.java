package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * le apenas os dados do local de trabalho de um utilizador
 * vem da resposta do pedido de consulta de utilizador
 * os restantes campos sao ignorados
 *
 * @param id identificador do utilizador
 * @param nomeUtilizador nome do utilizador
 * @param localTrabalhoId identificador do local de trabalho
 * @param nomeLocalTrabalho nome do edificio de trabalho
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LocalTrabalhoDTO(
        Long id,
        String nomeUtilizador,
        Long localTrabalhoId,
        String nomeLocalTrabalho) {
}

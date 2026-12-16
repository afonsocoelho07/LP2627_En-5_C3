package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * dados enviados para criar ou atualizar uma reclamacao
 *
 * @param utilizadorId identificador do cliente
 * @param objetoId identificador do objeto
 * @param detalhes detalhes da reclamacao
 * @param estado estado da reclamacao
 * @param motivoRejeicao motivo da rejeicao
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReclamacaoRequestDTO(
        Long utilizadorId,
        Long objetoId,
        String detalhes,
        String estado,
        String motivoRejeicao) {
}

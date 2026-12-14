package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Representa os dados enviados à API REST para criar ou atualizar uma reclamação
 * (incluindo alteração de estado ou escolha da modalidade de levantamento).
 *
 * @param utilizadorId identificador do utilizador (cliente) associado à reclamação
 * @param objetoId identificador do objeto reclamado
 * @param descricao descrição ou justificação da reclamação
 * @param estado novo estado da reclamação, quando aplicável
 * @param tipoLevantamento modalidade de levantamento escolhida, quando aplicável
 * @author Diogo Cardoso
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReclamacaoRequestDTO(
        Long utilizadorId,
        Long objetoId,
        String descricao,
        String estado,
        String tipoLevantamento) {
}

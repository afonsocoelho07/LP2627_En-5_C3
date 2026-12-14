package com.upt.lp.perdidosachadosclient.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representa os dados de uma reclamação devolvidos pela API REST na Componente 3.
 * Ignora propriedades adicionais desconhecidas durante a desserialização JSON.
 *
 * @param id identificador único da reclamação
 * @param utilizadorId identificador do utilizador (cliente) associado à reclamação
 * @param objetoId identificador do objeto reclamado
 * @param descricao descrição ou justificação associada à reclamação
 * @param estado estado atual da reclamação conforme a API
 * @param tipoLevantamento modalidade de levantamento escolhida
 * @param agendamentoId identificador do agendamento associado, quando aplicável
 * @param lockyId identificador do registo Locky associado, quando aplicável
 * @author Diogo Cardoso
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ReclamacaoDTO(
        Long id,
        Long utilizadorId,
        Long objetoId,
        String descricao,
        String estado,
        String tipoLevantamento,
        Long agendamentoId,
        Long lockyId) {
}
